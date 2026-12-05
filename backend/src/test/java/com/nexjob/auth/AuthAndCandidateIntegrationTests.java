package com.nexjob.auth;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:phase2test;DB_CLOSE_DELAY=-1;MODE=PostgreSQL",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.flyway.enabled=false"
})
@AutoConfigureMockMvc
class AuthAndCandidateIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void registerLoginRefreshRotationAndProfileIsolationWork() throws Exception {
        // 1. Register User A
        String registerPayloadA = """
            {
              "email": "alice@nexjob.test",
              "password": "StrongPassword123!",
              "firstName": "Alice",
              "lastName": "Dev"
            }
            """;

        MvcResult regResultA = mockMvc.perform(post("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(registerPayloadA))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.accessToken").isNotEmpty())
            .andExpect(jsonPath("$.refreshToken").isNotEmpty())
            .andExpect(jsonPath("$.user.email").value("alice@nexjob.test"))
            .andReturn();

        JsonNode regJsonA = objectMapper.readTree(regResultA.getResponse().getContentAsString());
        String accessTokenA = regJsonA.get("accessToken").asText();
        String refreshTokenA = regJsonA.get("refreshToken").asText();

        // 2. Duplicate registration returns 409 Conflict (RFC 7807 ProblemDetail)
        mockMvc.perform(post("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(registerPayloadA))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.title").value("Resource Conflict"));

        // 3. Unauthenticated request to candidate profile is rejected
        mockMvc.perform(get("/api/v1/candidate/profile"))
            .andExpect(status().isForbidden());

        // 4. Refresh token rotation works and invalidates old token
        String refreshBody = "{\"refreshToken\": \"" + refreshTokenA + "\"}";
        MvcResult refreshResult = mockMvc.perform(post("/api/v1/auth/refresh")
                .contentType(MediaType.APPLICATION_JSON)
                .content(refreshBody))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.accessToken").isNotEmpty())
            .andExpect(jsonPath("$.refreshToken").isNotEmpty())
            .andReturn();

        JsonNode refreshedJson = objectMapper.readTree(refreshResult.getResponse().getContentAsString());
        String rotatedRefreshToken = refreshedJson.get("refreshToken").asText();
        assertThat(rotatedRefreshToken).isNotEqualTo(refreshTokenA);

        // Reusing the old refresh token must fail with 401
        mockMvc.perform(post("/api/v1/auth/refresh")
                .contentType(MediaType.APPLICATION_JSON)
                .content(refreshBody))
            .andExpect(status().isUnauthorized());

        // 5. User A updates profile and adds a skill
        mockMvc.perform(put("/api/v1/candidate/profile")
                .header("Authorization", "Bearer " + accessTokenA)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "headline": "Backend Java Engineer",
                      "currentLocation": "Bengaluru, India",
                      "countryCode": "IN",
                      "careerStage": "EXPERIENCED"
                    }
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.headline").value("Backend Java Engineer"))
            .andExpect(jsonPath("$.profileCompletenessPercentage").value(45));

        MvcResult skillResult = mockMvc.perform(post("/api/v1/candidate/skills")
                .header("Authorization", "Bearer " + accessTokenA)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "skillName": "Java 21",
                      "proficiencyLevel": "EXPERT",
                      "yearsOfExperience": 4.0
                    }
                    """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.skillName").value("Java 21"))
            .andReturn();

        String skillIdA = objectMapper.readTree(skillResult.getResponse().getContentAsString()).get("id").asText();

        // 6. Register User B and verify User B cannot delete User A's skill (Tenant Isolation)
        MvcResult regResultB = mockMvc.perform(post("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "email": "bob@nexjob.test",
                      "password": "StrongPassword123!",
                      "firstName": "Bob",
                      "lastName": "Tester"
                    }
                    """))
            .andExpect(status().isCreated())
            .andReturn();

        String accessTokenB = objectMapper.readTree(regResultB.getResponse().getContentAsString())
                .get("accessToken").asText();

        mockMvc.perform(delete("/api/v1/candidate/skills/" + skillIdA)
                .header("Authorization", "Bearer " + accessTokenB))
            .andExpect(status().isNotFound());
    }
}
