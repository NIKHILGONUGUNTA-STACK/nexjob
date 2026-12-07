package com.nexjob.source.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nexjob.source.entity.Company;
import com.nexjob.source.entity.JobSource;
import com.nexjob.source.repository.CompanyRepository;
import com.nexjob.source.repository.JobSourceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Component
public class CompanyRegistrySeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(CompanyRegistrySeeder.class);

    private final CompanyRepository companyRepository;
    private final JobSourceRepository jobSourceRepository;
    private final ObjectMapper objectMapper;

    public CompanyRegistrySeeder(
            CompanyRepository companyRepository,
            JobSourceRepository jobSourceRepository,
            ObjectMapper objectMapper) {
        this.companyRepository = companyRepository;
        this.jobSourceRepository = jobSourceRepository;
        this.objectMapper = objectMapper;
    }

    private record SeedCompany(
        String name,
        String slug,
        String domain,
        String category,
        String companyType,
        String companyStage,
        String priority,
        String headquarters,
        String hiringCities,
        String atsType,
        String atsSlug
    ) {}

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        ClassPathResource resource = new ClassPathResource("seed/companies.json");
        List<SeedCompany> seeds;
        try (InputStream is = resource.getInputStream()) {
            seeds = objectMapper.readValue(is, new TypeReference<>() {});
        }

        Map<String, Company> existingBySlug = new HashMap<>();
        for (Company c : companyRepository.findAll()) {
            existingBySlug.put(c.getSlug(), c);
        }

        Set<String> existingSourceKeys = new HashSet<>();
        for (JobSource js : jobSourceRepository.findAll()) {
            if (js.getSourceType() != null && js.getAtsCompanySlug() != null) {
                existingSourceKeys.add(js.getSourceType() + ":" + js.getAtsCompanySlug().toLowerCase());
            }
        }

        List<Company> newCompanies = new ArrayList<>();
        List<SeedCompany> seedsNeedingSource = new ArrayList<>();

        for (SeedCompany s : seeds) {
            if (!existingBySlug.containsKey(s.slug())) {
                Company company = new Company();
                company.setName(s.name());
                company.setSlug(s.slug());
                company.setWebsiteUrl("https://" + s.domain());
                company.setCareersUrl("https://" + s.domain() + "/careers");
                company.setLogoUrl("https://www.google.com/s2/favicons?domain=" + s.domain() + "&sz=128");
                company.setIndustry(s.companyType());
                company.setCategory(s.category());
                company.setCompanyType(s.companyType());
                company.setCompanyStage(s.companyStage());
                company.setPriority(s.priority());
                company.setHeadquarters(s.headquarters());
                company.setHiringCities(s.hiringCities());
                company.setHiringCountries("India,Global");
                newCompanies.add(company);
                existingBySlug.put(s.slug(), company);
            }

            if (s.atsType() != null && s.atsSlug() != null) {
                String key = s.atsType() + ":" + s.atsSlug().toLowerCase();
                if (!existingSourceKeys.contains(key)) {
                    seedsNeedingSource.add(s);
                    existingSourceKeys.add(key);
                }
            }
        }

        if (!newCompanies.isEmpty()) {
            List<Company> saved = companyRepository.saveAll(newCompanies);
            for (Company c : saved) {
                existingBySlug.put(c.getSlug(), c);
            }
        }

        List<JobSource> newSources = new ArrayList<>();
        for (SeedCompany s : seedsNeedingSource) {
            Company company = existingBySlug.get(s.slug());
            if (company == null) continue;
            JobSource source = new JobSource();
            source.setCompany(company);
            source.setName(s.name() + " Career Board");
            source.setSourceType(s.atsType());
            source.setAtsProvider(s.atsType().replace("ATS_", ""));
            source.setAtsCompanySlug(s.atsSlug());
            source.setSyncIntervalMinutes(60);
            source.setEnabled(true);
            newSources.add(source);
        }

        if (!newSources.isEmpty()) {
            jobSourceRepository.saveAll(newSources);
        }

        if (!newCompanies.isEmpty() || !newSources.isEmpty()) {
            log.info("Registry sync complete: added {} companies and {} ATS job sources (catalog size: {}).",
                    newCompanies.size(), newSources.size(), seeds.size());
        }
    }
}
