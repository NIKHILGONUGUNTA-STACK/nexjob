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
import java.util.Locale;
import java.util.UUID;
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

        registerExtraIndiaSources(existingBySlug, existingSourceKeys, newSources);
        provisionCareerSourcesForRemainingCompanies(existingBySlug, existingSourceKeys, newSources);

        if (!newSources.isEmpty()) {
            jobSourceRepository.saveAll(newSources);
        }

        if (!newCompanies.isEmpty() || !newSources.isEmpty()) {
            log.info("Registry sync complete: added {} companies and {} ATS/career job sources (catalog size: {}).",
                    newCompanies.size(), newSources.size(), seeds.size());
        }
    }

    /**
     * Ensure every registered company across all sectors (IT, Product, Startups, Automotive,
     * Semiconductors, Banking, Healthcare, Hardware, etc.) has at least one active JobSource
     * so background agents rotate through their career pages.
     */
    private void provisionCareerSourcesForRemainingCompanies(
            Map<String, Company> existingBySlug,
            Set<String> existingSourceKeys,
            List<JobSource> newSources) {
        Set<UUID> companyIdsWithSource = new HashSet<>();
        for (JobSource js : jobSourceRepository.findAll()) {
            if (js.getCompany() != null) {
                companyIdsWithSource.add(js.getCompany().getId());
            }
        }
        for (JobSource js : newSources) {
            if (js.getCompany() != null) {
                companyIdsWithSource.add(js.getCompany().getId());
            }
        }

        for (Company co : existingBySlug.values()) {
            if (companyIdsWithSource.contains(co.getId())) {
                continue;
            }
            String careerUrl = (co.getCareersUrl() != null && !co.getCareersUrl().isBlank())
                    ? co.getCareersUrl().trim()
                    : (co.getWebsiteUrl() != null ? co.getWebsiteUrl().trim() : null);
            if (careerUrl == null || careerUrl.isBlank()) {
                continue;
            }
            String slug = co.getSlug() != null ? co.getSlug()
                    : co.getName().toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-");
            String key = "AGENT_CAREER_PAGE:" + slug.toLowerCase(Locale.ROOT);
            if (existingSourceKeys.contains(key)) {
                continue;
            }

            JobSource source = new JobSource();
            source.setCompany(co);
            source.setName(co.getName() + " Careers");
            source.setSourceType("AGENT_CAREER_PAGE");
            source.setAtsProvider("CAREER_AGENT");
            source.setAtsCompanySlug(slug);
            source.setBoardUrl(careerUrl);
            source.setApiEndpoint(careerUrl);
            source.setSyncIntervalMinutes(60);
            source.setEnabled(true);
            newSources.add(source);
            existingSourceKeys.add(key);
            companyIdsWithSource.add(co.getId());
        }
    }

    private void registerExtraIndiaSources(
            Map<String, Company> existingBySlug,
            Set<String> existingSourceKeys,
            List<JobSource> newSources) {
        record ExtraEndpointSource(
                String companyName,
                String companySlug,
                String domain,
                String category,
                String sourceType,
                String atsSlug,
                String boardUrl,
                String apiEndpoint
        ) {}

        List<ExtraEndpointSource> extras = List.of(
                // Verified Workday CXS JSON boards with India roles
                new ExtraEndpointSource("Salesforce", "salesforce", "salesforce.com", "GLOBAL_MNC", "ATS_WORKDAY", "External_Career_Site",
                        "https://salesforce.wd12.myworkdayjobs.com/en-US/External_Career_Site",
                        "https://salesforce.wd12.myworkdayjobs.com/wday/cxs/salesforce/External_Career_Site/jobs"),
                new ExtraEndpointSource("Adobe", "adobe", "adobe.com", "GLOBAL_MNC", "ATS_WORKDAY", "external_experienced",
                        "https://adobe.wd5.myworkdayjobs.com/en-US/external_experienced",
                        "https://adobe.wd5.myworkdayjobs.com/wday/cxs/adobe/external_experienced/jobs"),
                new ExtraEndpointSource("Target India", "target-india", "target.com", "OTHER_GCC", "ATS_WORKDAY", "targetcareers",
                        "https://target.wd5.myworkdayjobs.com/en-US/targetcareers",
                        "https://target.wd5.myworkdayjobs.com/wday/cxs/target/targetcareers/jobs"),
                new ExtraEndpointSource("Mastercard", "mastercard", "mastercard.com", "GLOBAL_MNC", "ATS_WORKDAY", "CorporateCareers",
                        "https://mastercard.wd1.myworkdayjobs.com/en-US/CorporateCareers",
                        "https://mastercard.wd1.myworkdayjobs.com/wday/cxs/mastercard/CorporateCareers/jobs"),

                // LinkedIn India Public Guest Job Board Feeds
                new ExtraEndpointSource("LinkedIn India", "linkedin-india", "linkedin.com", "PRODUCT_BASED", "BOARD_LINKEDIN_GUEST", "Software Engineer",
                        "https://www.linkedin.com/jobs/search?keywords=Software+Engineer&location=India", null),
                new ExtraEndpointSource("LinkedIn India", "linkedin-india", "linkedin.com", "PRODUCT_BASED", "BOARD_LINKEDIN_GUEST", "Software Engineer Intern",
                        "https://www.linkedin.com/jobs/search?keywords=Software+Engineer+Intern&location=India", null),
                new ExtraEndpointSource("LinkedIn India", "linkedin-india", "linkedin.com", "PRODUCT_BASED", "BOARD_LINKEDIN_GUEST", "Java Spring Boot",
                        "https://www.linkedin.com/jobs/search?keywords=Java+Spring+Boot&location=India", null),
                new ExtraEndpointSource("LinkedIn India", "linkedin-india", "linkedin.com", "AI_ML", "BOARD_LINKEDIN_GUEST", "AI Engineer",
                        "https://www.linkedin.com/jobs/search?keywords=AI+Engineer&location=India", null),
                new ExtraEndpointSource("LinkedIn India", "linkedin-india", "linkedin.com", "PRODUCT_BASED", "BOARD_LINKEDIN_GUEST", "Software Engineer Fresher",
                        "https://www.linkedin.com/jobs/search?keywords=Software+Engineer+Fresher&location=India", null),
                new ExtraEndpointSource("LinkedIn India", "linkedin-india", "linkedin.com", "IT_SERVICES", "BOARD_LINKEDIN_GUEST", "Graduate Engineer Trainee",
                        "https://www.linkedin.com/jobs/search?keywords=Graduate+Engineer+Trainee&location=India", null),

                // Gemini Career-Page Agent for Indian Product Companies
                new ExtraEndpointSource("Zerodha", "zerodha", "zerodha.com", "PRODUCT_BASED", "AGENT_CAREER_PAGE", "zerodha-careers",
                        "https://zerodha.com/careers/", "https://zerodha.com/careers/"),
                new ExtraEndpointSource("Razorpay", "razorpay", "razorpay.com", "PRODUCT_BASED", "AGENT_CAREER_PAGE", "razorpay-jobs",
                        "https://razorpay.com/jobs/", "https://razorpay.com/jobs/"),

                // Verified India Internships & Early-Career Boards (Direct Company Apply Links)
                new ExtraEndpointSource("CareersAt.Tech India", "careersat-tech", "careersat.tech", "PRODUCT_BASED", "BOARD_CAREERSAT_TECH", "internships",
                        "https://careersat.tech/jobs/type/internship", "https://careersat.tech/jobs/type/internship"),
                new ExtraEndpointSource("CareersAt.Tech India", "careersat-tech", "careersat.tech", "PRODUCT_BASED", "BOARD_CAREERSAT_TECH", "batch-2027",
                        "https://careersat.tech/jobs/batch/2027", "https://careersat.tech/jobs/batch/2027"),
                new ExtraEndpointSource("CareersAt.Tech India", "careersat-tech", "careersat.tech", "PRODUCT_BASED", "BOARD_CAREERSAT_TECH", "latest-roles",
                        "https://careersat.tech/jobs", "https://careersat.tech/jobs"),

                // Unstop Live Tech Internships
                new ExtraEndpointSource("Unstop Internships", "unstop", "unstop.com", "STARTUP", "BOARD_UNSTOP", "software",
                        "https://unstop.com/internships", null),
                new ExtraEndpointSource("Unstop Internships", "unstop", "unstop.com", "STARTUP", "BOARD_UNSTOP", "developer",
                        "https://unstop.com/internships", null),
                new ExtraEndpointSource("Unstop Internships", "unstop", "unstop.com", "AI_ML", "BOARD_UNSTOP", "ai",
                        "https://unstop.com/internships", null),
                new ExtraEndpointSource("Unstop Internships", "unstop", "unstop.com", "AI_ML", "BOARD_UNSTOP", "data",
                        "https://unstop.com/internships", null),

                // Hyderabad Startups Map (240+ live roles across Hyderabad startups)
                new ExtraEndpointSource("Hyderabad Startups Map", "hyderabad-startups-map", "hyderabadstartupsmap.lol", "STARTUP", "BOARD_HYDERABAD_STARTUPS", "hyderabad-startups",
                        "https://hyderabadstartupsmap.lol/jobs", "https://hyderabadstartupsmap.lol/api/jobs"),

                // Jobiruka India Job Board (Direct Company Career Apply Links)
                new ExtraEndpointSource("Jobiruka India", "jobiruka-india", "jobiruka.com", "PRODUCT_BASED", "BOARD_JOBIRUKA", "jobiruka-latest",
                        "https://jobiruka.com/jobs", "https://jobiruka.com/jobs"),
                new ExtraEndpointSource("Jobiruka India", "jobiruka-india", "jobiruka.com", "PRODUCT_BASED", "BOARD_JOBIRUKA", "jobiruka-software",
                        "https://jobiruka.com/jobs?q=software", "https://jobiruka.com/jobs?q=software"),
                new ExtraEndpointSource("Jobiruka India", "jobiruka-india", "jobiruka.com", "PRODUCT_BASED", "BOARD_JOBIRUKA", "jobiruka-intern",
                        "https://jobiruka.com/jobs?q=intern", "https://jobiruka.com/jobs?q=intern"),
                new ExtraEndpointSource("Jobiruka India", "jobiruka-india", "jobiruka.com", "PRODUCT_BASED", "BOARD_JOBIRUKA", "jobiruka-fresher",
                        "https://jobiruka.com/jobs?q=fresher", "https://jobiruka.com/jobs?q=fresher"),

                // Bengaluru & Chennai Startups (Verified ATS + Gemini Career-Page Agent)
                new ExtraEndpointSource("CRED", "cred", "cred.club", "STARTUP", "ATS_LEVER", "cred",
                        "https://jobs.lever.co/cred", "https://api.lever.co/v0/postings/cred?mode=json"),
                new ExtraEndpointSource("Atlan", "atlan", "atlan.com", "STARTUP", "ATS_ASHBY", "atlan",
                        "https://jobs.ashbyhq.com/atlan", "https://api.ashbyhq.com/posting-api/job-board/atlan"),
                new ExtraEndpointSource("Freshworks", "freshworks", "freshworks.com", "PRODUCT_BASED", "ATS_SMARTRECRUITERS", "Freshworks",
                        "https://careers.smartrecruiters.com/Freshworks", "https://api.smartrecruiters.com/v1/companies/Freshworks/postings?limit=100"),
                new ExtraEndpointSource("Postman", "postman", "postman.com", "PRODUCT_BASED", "AGENT_CAREER_PAGE", "postman-careers",
                        "https://www.postman.com/company/careers/open-positions/", "https://www.postman.com/company/careers/open-positions/"),
                new ExtraEndpointSource("Chargebee", "chargebee", "chargebee.com", "PRODUCT_BASED", "AGENT_CAREER_PAGE", "chargebee-careers",
                        "https://www.chargebee.com/company/careers/", "https://www.chargebee.com/company/careers/"),
                new ExtraEndpointSource("Zoho", "zoho", "zoho.com", "PRODUCT_BASED", "AGENT_CAREER_PAGE", "zoho-careers",
                        "https://www.zoho.com/careers/", "https://www.zoho.com/careers/"),

                // Verified Core-Engineering Workday Boards (Semiconductor, EDA, Aerospace, Power)
                new ExtraEndpointSource("Marvell", "marvell", "marvell.com", "OTHER_GCC", "ATS_WORKDAY", "MarvellCareers",
                        "https://marvell.wd1.myworkdayjobs.com/en-US/MarvellCareers",
                        "https://marvell.wd1.myworkdayjobs.com/wday/cxs/marvell/MarvellCareers/jobs"),
                new ExtraEndpointSource("Broadcom", "broadcom", "broadcom.com", "OTHER_GCC", "ATS_WORKDAY", "External_Career",
                        "https://broadcom.wd1.myworkdayjobs.com/en-US/External_Career",
                        "https://broadcom.wd1.myworkdayjobs.com/wday/cxs/broadcom/External_Career/jobs"),
                new ExtraEndpointSource("GE Vernova", "ge-vernova", "gevernova.com", "OTHER_GCC", "ATS_WORKDAY", "Vernova_ExternalSite",
                        "https://gevernova.wd5.myworkdayjobs.com/en-US/Vernova_ExternalSite",
                        "https://gevernova.wd5.myworkdayjobs.com/wday/cxs/gevernova/Vernova_ExternalSite/jobs"),
                new ExtraEndpointSource("Airbus", "airbus", "airbus.com", "OTHER_GCC", "ATS_WORKDAY", "Airbus",
                        "https://ag.wd3.myworkdayjobs.com/en-US/Airbus",
                        "https://ag.wd3.myworkdayjobs.com/wday/cxs/ag/Airbus/jobs"),
                new ExtraEndpointSource("Boeing", "boeing", "boeing.com", "OTHER_GCC", "ATS_WORKDAY", "EXTERNAL_CAREERS",
                        "https://boeing.wd1.myworkdayjobs.com/en-US/EXTERNAL_CAREERS",
                        "https://boeing.wd1.myworkdayjobs.com/wday/cxs/boeing/EXTERNAL_CAREERS/jobs"),
                new ExtraEndpointSource("Cadence Design Systems", "cadence-design-systems", "cadence.com", "OTHER_GCC", "ATS_WORKDAY", "External_Careers",
                        "https://cadence.wd1.myworkdayjobs.com/en-US/External_Careers",
                        "https://cadence.wd1.myworkdayjobs.com/wday/cxs/cadence/External_Careers/jobs")
        );

        for (ExtraEndpointSource item : extras) {
            Company co = existingBySlug.get(item.companySlug());
            if (co == null) {
                co = new Company();
                co.setName(item.companyName());
                co.setSlug(item.companySlug());
                co.setWebsiteUrl("https://" + item.domain());
                co.setCareersUrl(item.boardUrl());
                co.setLogoUrl("https://www.google.com/s2/favicons?domain=" + item.domain() + "&sz=128");
                co.setIndustry(item.category());
                co.setCategory(item.category());
                co.setCompanyType("PRODUCT");
                co.setCompanyStage("PUBLIC");
                co.setPriority("P0");
                co.setHeadquarters("India / Global");
                co.setHiringCities("Bengaluru,Hyderabad,Pune,Chennai,Gurugram,Mumbai");
                co.setHiringCountries("India");
                co = companyRepository.save(co);
                existingBySlug.put(item.companySlug(), co);
            }
            String key = item.sourceType() + ":" + item.atsSlug().toLowerCase();
            if (!existingSourceKeys.contains(key)) {
                JobSource source = new JobSource();
                source.setCompany(co);
                source.setName(item.companyName() + " (" + item.atsSlug() + ")");
                source.setSourceType(item.sourceType());
                source.setAtsProvider(item.sourceType().replace("ATS_", "").replace("BOARD_", "").replace("AGENT_", ""));
                source.setAtsCompanySlug(item.atsSlug());
                source.setBoardUrl(item.boardUrl());
                source.setApiEndpoint(item.apiEndpoint());
                source.setSyncIntervalMinutes(60);
                source.setEnabled(true);
                newSources.add(source);
                existingSourceKeys.add(key);
            }
        }
    }
}
