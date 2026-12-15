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

        // Register open public job boards & additional verified ATS feeds
        List<SeedCompany> extraBoards = List.of(
                new SeedCompany("Remotive Remote Board", "remotive-board", "remotive.com", "CLOUD_DEVOPS", "JOB_BOARD", "PUBLIC", "P1", "Global", "Remote", "BOARD_REMOTIVE", "remotive"),
                new SeedCompany("Arbeitnow Tech Board", "arbeitnow-board", "arbeitnow.com", "CLOUD_DEVOPS", "JOB_BOARD", "PUBLIC", "P1", "Europe / Global", "Remote,Berlin,Global", "BOARD_ARBEITNOW", "arbeitnow"),
                new SeedCompany("Himalayas Remote Board", "himalayas-board", "himalayas.app", "CLOUD_DEVOPS", "JOB_BOARD", "PUBLIC", "P1", "Global", "Remote", "BOARD_HIMALAYAS", "himalayas"),
                new SeedCompany("Visa", "visa", "visa.com", "GLOBAL_MNC", "FINTECH", "PUBLIC", "P1", "Foster City, US", "Bengaluru,Remote", "ATS_SMARTRECRUITERS", "Visa"),
                new SeedCompany("Bosch", "bosch", "bosch.com", "OTHER_GCC", "AUTOMOTIVE", "GLOBAL_MNC", "P1", "Stuttgart, DE", "Bengaluru,Coimbatore,Pune", "ATS_SMARTRECRUITERS", "BoschGroup"),
                new SeedCompany("Discord", "discord", "discord.com", "GLOBAL_MNC", "PRODUCT", "LATE_STAGE", "P1", "San Francisco, US", "San Francisco,Remote", "ATS_GREENHOUSE", "discord"),
                new SeedCompany("Reddit", "reddit", "reddit.com", "GLOBAL_MNC", "PRODUCT", "PUBLIC", "P1", "San Francisco, US", "San Francisco,Remote", "ATS_GREENHOUSE", "reddit"),
                new SeedCompany("Roblox", "roblox", "roblox.com", "GLOBAL_MNC", "GAMING", "PUBLIC", "P1", "San Mateo, US", "San Mateo,Remote", "ATS_GREENHOUSE", "roblox"),
                new SeedCompany("Scale AI", "scale-ai", "scale.com", "AI_ML", "AI_INFRA", "LATE_STAGE", "P1", "San Francisco, US", "San Francisco,Remote", "ATS_GREENHOUSE", "scaleai"),
                new SeedCompany("Waymo", "waymo", "waymo.com", "OTHER_GCC", "AUTOMOTIVE", "LATE_STAGE", "P1", "Mountain View, US", "Mountain View,Remote", "ATS_GREENHOUSE", "waymo"),
                new SeedCompany("Rivian", "rivian", "rivian.com", "OTHER_GCC", "AUTOMOTIVE", "PUBLIC", "P1", "Irvine, US", "Palo Alto,Irvine,Remote", "ATS_GREENHOUSE", "rivian"),
                new SeedCompany("Brex", "brex", "brex.com", "GLOBAL_MNC", "FINTECH", "LATE_STAGE", "P1", "San Francisco, US", "Remote,New York", "ATS_GREENHOUSE", "brex"),
                new SeedCompany("Ramp", "ramp", "ramp.com", "GLOBAL_MNC", "FINTECH", "LATE_STAGE", "P1", "New York, US", "New York,Remote", "ATS_ASHBY", "ramp"),
                new SeedCompany("Plaid", "plaid", "plaid.com", "GLOBAL_MNC", "FINTECH", "LATE_STAGE", "P1", "San Francisco, US", "San Francisco,New York,London", "ATS_ASHBY", "plaid"),
                new SeedCompany("Coinbase", "coinbase", "coinbase.com", "GLOBAL_MNC", "FINTECH", "PUBLIC", "P1", "San Francisco, US", "Remote,Global", "ATS_GREENHOUSE", "coinbase"),
                new SeedCompany("Robinhood", "robinhood", "robinhood.com", "GLOBAL_MNC", "FINTECH", "PUBLIC", "P1", "Menlo Park, US", "Menlo Park,New York", "ATS_GREENHOUSE", "robinhood"),
                new SeedCompany("Affirm", "affirm", "affirm.com", "GLOBAL_MNC", "FINTECH", "PUBLIC", "P1", "San Francisco, US", "Remote,US", "ATS_GREENHOUSE", "affirm"),
                new SeedCompany("Duolingo", "duolingo", "duolingo.com", "GLOBAL_MNC", "PRODUCT", "PUBLIC", "P1", "Pittsburgh, US", "Pittsburgh,New York", "ATS_GREENHOUSE", "duolingo"),
                new SeedCompany("Airtable", "airtable", "airtable.com", "CLOUD_DEVOPS", "SAAS", "LATE_STAGE", "P1", "San Francisco, US", "San Francisco,Remote", "ATS_GREENHOUSE", "airtable"),
                new SeedCompany("Asana", "asana", "asana.com", "CLOUD_DEVOPS", "SAAS", "PUBLIC", "P1", "San Francisco, US", "San Francisco,New York", "ATS_GREENHOUSE", "asana"),
                new SeedCompany("Miro", "miro", "miro.com", "CLOUD_DEVOPS", "SAAS", "LATE_STAGE", "P1", "Amsterdam / SF", "Amsterdam,Remote", "ATS_GREENHOUSE", "miro"),
                new SeedCompany("PostHog", "posthog", "posthog.com", "CLOUD_DEVOPS", "DEV_TOOLS", "GROWTH", "P2", "Remote", "Remote,Global", "ATS_ASHBY", "posthog"),
                new SeedCompany("Temporal", "temporal", "temporal.io", "CLOUD_DEVOPS", "DEV_INFRA", "GROWTH", "P2", "Seattle, US", "Remote,Seattle", "ATS_GREENHOUSE", "temporaltechnologies"),
                new SeedCompany("ClickHouse", "clickhouse", "clickhouse.com", "CLOUD_DEVOPS", "DATABASE", "GROWTH", "P2", "Amsterdam / SF", "Remote,Global", "ATS_GREENHOUSE", "clickhouse"),
                new SeedCompany("Cockroach Labs", "cockroach-labs", "cockroachlabs.com", "CLOUD_DEVOPS", "DATABASE", "LATE_STAGE", "P1", "New York, US", "New York,Remote", "ATS_GREENHOUSE", "cockroachlabs"),
                new SeedCompany("Samsara", "samsara", "samsara.com", "OTHER_GCC", "EMBEDDED_IOT", "PUBLIC", "P1", "San Francisco, US", "San Francisco,Remote,Bengaluru", "ATS_GREENHOUSE", "samsara"),
                new SeedCompany("Applied Intuition", "applied-intuition", "appliedintuition.com", "OTHER_GCC", "AUTOMOTIVE", "LATE_STAGE", "P1", "Mountain View, US", "Mountain View,Remote", "ATS_GREENHOUSE", "appliedintuition"),
                new SeedCompany("Anduril", "anduril", "anduril.com", "OTHER_GCC", "AEROSPACE_DEFENSE", "LATE_STAGE", "P1", "Costa Mesa, US", "Costa Mesa,US", "ATS_GREENHOUSE", "andurilindustries"),
                new SeedCompany("Zscaler", "zscaler", "zscaler.com", "CLOUD_DEVOPS", "CYBERSECURITY", "PUBLIC", "P1", "San Jose, US", "Bengaluru,Hyderabad,Mohali", "ATS_GREENHOUSE", "zscaler")
        );

        for (SeedCompany eb : extraBoards) {
            Company co = existingBySlug.get(eb.slug());
            if (co == null) {
                co = new Company();
                co.setName(eb.name());
                co.setSlug(eb.slug());
                co.setWebsiteUrl("https://" + eb.domain());
                co.setCareersUrl("https://" + eb.domain());
                co.setLogoUrl("https://www.google.com/s2/favicons?domain=" + eb.domain() + "&sz=128");
                co.setIndustry(eb.companyType());
                co.setCategory(eb.category());
                co.setCompanyType(eb.companyType());
                co.setCompanyStage(eb.companyStage());
                co.setPriority(eb.priority());
                co.setHeadquarters(eb.headquarters());
                co.setHiringCities(eb.hiringCities());
                co.setHiringCountries("India,Global");
                co = companyRepository.save(co);
                existingBySlug.put(eb.slug(), co);
            }
            String key = eb.atsType() + ":" + eb.atsSlug().toLowerCase();
            if (!existingSourceKeys.contains(key)) {
                JobSource source = new JobSource();
                source.setCompany(co);
                source.setName(eb.name());
                source.setSourceType(eb.atsType());
                source.setAtsProvider(eb.atsType().replace("ATS_", "").replace("BOARD_", ""));
                source.setAtsCompanySlug(eb.atsSlug());
                source.setSyncIntervalMinutes(30);
                source.setEnabled(true);
                newSources.add(source);
                existingSourceKeys.add(key);
            }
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
