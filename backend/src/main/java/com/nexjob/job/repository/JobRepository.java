package com.nexjob.job.repository;

import com.nexjob.job.entity.Job;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JobRepository extends JpaRepository<Job, UUID> {
    String INDIA_REGEX = "(india|pan-india|bengaluru|bangalore|hyderabad|pune|chennai|mumbai|gurugram|gurgaon|noida|delhi|ncr|kolkata|ahmedabad|kochi|thiruvananthapuram|coimbatore|jaipur|mysuru|chandigarh|indore|nagpur|vadodara|hosur|tenkasi|madurai|visakhapatnam|bhubaneswar)";

    Optional<Job> findByCanonicalKey(String canonicalKey);
    List<Job> findTop200ByListingStatusOrderByLastSeenAtDesc(String listingStatus);
    List<Job> findByHiringTrackInAndListingStatus(List<String> hiringTracks, String listingStatus);
    long countByListingStatus(String listingStatus);

    @Query(value = "SELECT count(*) FROM jobs WHERE listing_status = 'ACTIVE' AND (hiring_track IS NULL OR hiring_track NOT IN ('OFF_CAMPUS', 'HACKATHON')) AND location ~* '" + INDIA_REGEX + "'", nativeQuery = true)
    long countActiveIndia();

    @Query(value = "SELECT count(*) FROM jobs WHERE listing_status = 'ACTIVE' AND (hiring_track IS NULL OR hiring_track NOT IN ('OFF_CAMPUS', 'HACKATHON')) AND employment_type = :employmentType AND location ~* '" + INDIA_REGEX + "'", nativeQuery = true)
    long countActiveIndiaByEmploymentType(@Param("employmentType") String employmentType);

    @Query(value = "SELECT count(*) FROM jobs WHERE listing_status = 'ACTIVE' AND hiring_track IN ('OFF_CAMPUS', 'HACKATHON')", nativeQuery = true)
    long countActiveOffCampus();

    @Query(value = "SELECT * FROM jobs WHERE listing_status = 'ACTIVE' AND (hiring_track IS NULL OR hiring_track NOT IN ('OFF_CAMPUS', 'HACKATHON')) AND location ~* '" + INDIA_REGEX + "' ORDER BY last_seen_at ASC", nativeQuery = true)
    List<Job> findOldestActiveIndiaJobsForVerification(Pageable pageable);

    @Query(
        value = """
            SELECT * FROM (
                SELECT j.*,
                       row_number() OVER (PARTITION BY j.company_name ORDER BY j.last_seen_at DESC) AS company_rank,
                       CASE
                           WHEN :q IS NULL THEN 0
                           WHEN j.company_name ILIKE '%' || :q || '%' THEN 0
                           WHEN j.title ILIKE '%' || :q || '%' THEN 1
                           WHEN EXISTS (SELECT 1 FROM job_skills js WHERE js.job_id = j.id AND js.skill_name ILIKE '%' || :q || '%') THEN 2
                           WHEN j.location ILIKE '%' || :q || '%' THEN 3
                           WHEN :semanticPattern IS NOT NULL AND (j.title ~* :semanticPattern OR j.company_name ~* :semanticPattern) THEN 4
                           ELSE 5
                       END AS relevance_score,
                       CASE
                           WHEN :employmentType = 'FULL_TIME' AND :q IS NULL THEN
                               CASE
                                   WHEN j.title ~* '(senior|sr|staff|principal|lead|manager|director|vp|architect|head of|iii|iv)'
                                        OR j.experience_label ~* '^([3-9]|[1-9][0-9])' THEN 1
                                   ELSE 0
                               END
                           ELSE 0
                       END AS fresher_rank
                FROM jobs j
                WHERE j.listing_status = 'ACTIVE'
                  AND (:workArrangement = 'REMOTE' OR j.location ~* '(india|pan-india|bengaluru|bangalore|hyderabad|pune|chennai|mumbai|gurugram|gurgaon|noida|delhi|ncr|kolkata|ahmedabad|kochi|thiruvananthapuram|coimbatore|jaipur|mysuru|chandigarh|indore|nagpur|vadodara|hosur|tenkasi|madurai|visakhapatnam|bhubaneswar)')
                  AND (:employmentType IS NULL OR j.employment_type = :employmentType)
                  AND (:workArrangement IS NULL OR j.work_arrangement = :workArrangement)
                  AND ((:hiringTrack IS NULL AND (j.hiring_track IS NULL OR j.hiring_track NOT IN ('OFF_CAMPUS', 'HACKATHON')))
                       OR (:hiringTrack = 'OFF_CAMPUS' AND j.hiring_track IN ('OFF_CAMPUS', 'HACKATHON'))
                       OR j.hiring_track = :hiringTrack)
                  AND (:companyName IS NULL OR j.company_name = :companyName)
                  AND (:location IS NULL OR j.location ILIKE '%' || :location || '%')
                  AND (:q IS NULL OR j.search_tsv @@ plainto_tsquery('english', :q)
                       OR j.title ILIKE '%' || :q || '%'
                       OR j.company_name ILIKE '%' || :q || '%'
                       OR j.location ILIKE '%' || :q || '%'
                       OR j.description_clean ILIKE '%' || :q || '%'
                       OR EXISTS (SELECT 1 FROM job_skills js WHERE js.job_id = j.id AND (js.skill_name ILIKE '%' || :q || '%' OR (:semanticPattern IS NOT NULL AND js.skill_name ~* :semanticPattern)))
                       OR (:semanticPattern IS NOT NULL AND (j.title ~* :semanticPattern OR j.company_name ~* :semanticPattern OR j.location ~* :semanticPattern OR j.description_clean ~* :semanticPattern)))
            ) ranked
            ORDER BY ranked.relevance_score ASC, ranked.fresher_rank ASC, ranked.company_rank ASC, md5(ranked.id::text) ASC
            """,
        countQuery = """
            SELECT count(*) FROM jobs j
            WHERE j.listing_status = 'ACTIVE'
              AND (:workArrangement = 'REMOTE' OR j.location ~* '(india|pan-india|bengaluru|bangalore|hyderabad|pune|chennai|mumbai|gurugram|gurgaon|noida|delhi|ncr|kolkata|ahmedabad|kochi|thiruvananthapuram|coimbatore|jaipur|mysuru|chandigarh|indore|nagpur|vadodara|hosur|tenkasi|madurai|visakhapatnam|bhubaneswar)')
              AND (:employmentType IS NULL OR j.employment_type = :employmentType)
              AND (:workArrangement IS NULL OR j.work_arrangement = :workArrangement)
              AND ((:hiringTrack IS NULL AND (j.hiring_track IS NULL OR j.hiring_track NOT IN ('OFF_CAMPUS', 'HACKATHON')))
                   OR (:hiringTrack = 'OFF_CAMPUS' AND j.hiring_track IN ('OFF_CAMPUS', 'HACKATHON'))
                   OR j.hiring_track = :hiringTrack)
              AND (:companyName IS NULL OR j.company_name = :companyName)
              AND (:location IS NULL OR j.location ILIKE '%' || :location || '%')
              AND (:q IS NULL OR j.search_tsv @@ plainto_tsquery('english', :q)
                   OR j.title ILIKE '%' || :q || '%'
                   OR j.company_name ILIKE '%' || :q || '%'
                   OR j.location ILIKE '%' || :q || '%'
                   OR j.description_clean ILIKE '%' || :q || '%'
                   OR EXISTS (SELECT 1 FROM job_skills js WHERE js.job_id = j.id AND (js.skill_name ILIKE '%' || :q || '%' OR (:semanticPattern IS NOT NULL AND js.skill_name ~* :semanticPattern)))
                   OR (:semanticPattern IS NOT NULL AND (j.title ~* :semanticPattern OR j.company_name ~* :semanticPattern OR j.location ~* :semanticPattern OR j.description_clean ~* :semanticPattern)))
            """,
        nativeQuery = true
    )
    Page<Job> searchActiveJobsDiverse(
        @Param("q") String q,
        @Param("semanticPattern") String semanticPattern,
        @Param("employmentType") String employmentType,
        @Param("workArrangement") String workArrangement,
        @Param("hiringTrack") String hiringTrack,
        @Param("companyName") String companyName,
        @Param("location") String location,
        Pageable pageable
    );

    @Query(
        value = """
            SELECT * FROM jobs j
            WHERE j.listing_status = 'ACTIVE'
              AND (:workArrangement = 'REMOTE' OR j.location ~* '(india|pan-india|bengaluru|bangalore|hyderabad|pune|chennai|mumbai|gurugram|gurgaon|noida|delhi|ncr|kolkata|ahmedabad|kochi|thiruvananthapuram|coimbatore|jaipur|mysuru|chandigarh|indore|nagpur|vadodara|hosur|tenkasi|madurai|visakhapatnam|bhubaneswar)')
              AND (:employmentType IS NULL OR j.employment_type = :employmentType)
              AND (:workArrangement IS NULL OR j.work_arrangement = :workArrangement)
              AND ((:hiringTrack IS NULL AND (j.hiring_track IS NULL OR j.hiring_track NOT IN ('OFF_CAMPUS', 'HACKATHON')))
                   OR (:hiringTrack = 'OFF_CAMPUS' AND j.hiring_track IN ('OFF_CAMPUS', 'HACKATHON'))
                   OR j.hiring_track = :hiringTrack)
              AND (:companyName IS NULL OR j.company_name = :companyName)
              AND (:location IS NULL OR j.location ILIKE '%' || :location || '%')
              AND (:q IS NULL OR j.search_tsv @@ plainto_tsquery('english', :q)
                   OR j.title ILIKE '%' || :q || '%'
                   OR j.company_name ILIKE '%' || :q || '%'
                   OR j.location ILIKE '%' || :q || '%'
                   OR j.description_clean ILIKE '%' || :q || '%'
                   OR EXISTS (SELECT 1 FROM job_skills js WHERE js.job_id = j.id AND (js.skill_name ILIKE '%' || :q || '%' OR (:semanticPattern IS NOT NULL AND js.skill_name ~* :semanticPattern)))
                   OR (:semanticPattern IS NOT NULL AND (j.title ~* :semanticPattern OR j.company_name ~* :semanticPattern OR j.location ~* :semanticPattern OR j.description_clean ~* :semanticPattern)))
            """,
        countQuery = """
            SELECT count(*) FROM jobs j
            WHERE j.listing_status = 'ACTIVE'
              AND (:workArrangement = 'REMOTE' OR j.location ~* '(india|pan-india|bengaluru|bangalore|hyderabad|pune|chennai|mumbai|gurugram|gurgaon|noida|delhi|ncr|kolkata|ahmedabad|kochi|thiruvananthapuram|coimbatore|jaipur|mysuru|chandigarh|indore|nagpur|vadodara|hosur|tenkasi|madurai|visakhapatnam|bhubaneswar)')
              AND (:employmentType IS NULL OR j.employment_type = :employmentType)
              AND (:workArrangement IS NULL OR j.work_arrangement = :workArrangement)
              AND ((:hiringTrack IS NULL AND (j.hiring_track IS NULL OR j.hiring_track NOT IN ('OFF_CAMPUS', 'HACKATHON')))
                   OR (:hiringTrack = 'OFF_CAMPUS' AND j.hiring_track IN ('OFF_CAMPUS', 'HACKATHON'))
                   OR j.hiring_track = :hiringTrack)
              AND (:companyName IS NULL OR j.company_name = :companyName)
              AND (:location IS NULL OR j.location ILIKE '%' || :location || '%')
              AND (:q IS NULL OR j.search_tsv @@ plainto_tsquery('english', :q)
                   OR j.title ILIKE '%' || :q || '%'
                   OR j.company_name ILIKE '%' || :q || '%'
                   OR j.location ILIKE '%' || :q || '%'
                   OR j.description_clean ILIKE '%' || :q || '%'
                   OR EXISTS (SELECT 1 FROM job_skills js WHERE js.job_id = j.id AND (js.skill_name ILIKE '%' || :q || '%' OR (:semanticPattern IS NOT NULL AND js.skill_name ~* :semanticPattern)))
                   OR (:semanticPattern IS NOT NULL AND (j.title ~* :semanticPattern OR j.company_name ~* :semanticPattern OR j.location ~* :semanticPattern OR j.description_clean ~* :semanticPattern)))
            """,
        nativeQuery = true
    )
    Page<Job> searchActiveJobs(
        @Param("q") String q,
        @Param("semanticPattern") String semanticPattern,
        @Param("employmentType") String employmentType,
        @Param("workArrangement") String workArrangement,
        @Param("hiringTrack") String hiringTrack,
        @Param("companyName") String companyName,
        @Param("location") String location,
        Pageable pageable
    );

    @Query(value = "SELECT DISTINCT company_name FROM jobs WHERE listing_status = 'ACTIVE' AND location ~* '" + INDIA_REGEX + "' ORDER BY company_name ASC", nativeQuery = true)
    List<String> findDistinctActiveIndiaCompanyNames();

    @Query(value = "SELECT DISTINCT location FROM jobs WHERE listing_status = 'ACTIVE' AND location IS NOT NULL AND location <> '' AND location ~* '" + INDIA_REGEX + "' ORDER BY location ASC LIMIT 150", nativeQuery = true)
    List<String> findDistinctActiveIndiaLocations();
}
