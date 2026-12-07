package com.nexjob.source.service;

import com.nexjob.source.entity.Company;
import com.nexjob.source.entity.JobSource;
import com.nexjob.source.repository.CompanyRepository;
import com.nexjob.source.repository.JobSourceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Component
public class CompanyRegistrySeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(CompanyRegistrySeeder.class);

    private final CompanyRepository companyRepository;
    private final JobSourceRepository jobSourceRepository;

    public CompanyRegistrySeeder(CompanyRepository companyRepository, JobSourceRepository jobSourceRepository) {
        this.companyRepository = companyRepository;
        this.jobSourceRepository = jobSourceRepository;
    }

    private record SeedCompany(
        String name,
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
    public void run(String... args) {
        if (companyRepository.count() > 0) {
            return;
        }

        List<SeedCompany> seeds = List.of(
            // A. Global MNCs & Tech Giants
            c("Google", "google.com", "GLOBAL_MNC", "BIG_TECH", "PUBLIC", "P0", "Mountain View, US", "Bengaluru,Hyderabad,Pune,Remote", null, null),
            c("Microsoft", "microsoft.com", "GLOBAL_MNC", "BIG_TECH", "PUBLIC", "P0", "Redmond, US", "Hyderabad,Bengaluru,Noida,Remote", null, null),
            c("Amazon", "amazon.com", "GLOBAL_MNC", "BIG_TECH", "PUBLIC", "P0", "Seattle, US", "Bengaluru,Hyderabad,Chennai,Gurugram", null, null),
            c("Apple", "apple.com", "GLOBAL_MNC", "BIG_TECH", "PUBLIC", "P0", "Cupertino, US", "Hyderabad,Bengaluru", null, null),
            c("Meta", "meta.com", "GLOBAL_MNC", "BIG_TECH", "PUBLIC", "P0", "Menlo Park, US", "Remote,London,US", null, null),
            c("Netflix", "netflix.com", "GLOBAL_MNC", "BIG_TECH", "PUBLIC", "P1", "Los Gatos, US", "Remote,US", null, null),
            c("Adobe", "adobe.com", "GLOBAL_MNC", "PRODUCT", "PUBLIC", "P1", "San Jose, US", "Noida,Bengaluru", null, null),
            c("Oracle", "oracle.com", "GLOBAL_MNC", "ENTERPRISE", "PUBLIC", "P1", "Austin, US", "Bengaluru,Hyderabad,Pune", null, null),
            c("IBM", "ibm.com", "GLOBAL_MNC", "ENTERPRISE", "PUBLIC", "P1", "Armonk, US", "Bengaluru,Hyderabad,Pune,Chennai", null, null),
            c("Cisco", "cisco.com", "GLOBAL_MNC", "NETWORKING", "PUBLIC", "P1", "San Jose, US", "Bengaluru,Chennai", null, null),
            c("Intel", "intel.com", "GLOBAL_MNC", "SEMICONDUCTOR", "PUBLIC", "P1", "Santa Clara, US", "Bengaluru", null, null),
            c("NVIDIA", "nvidia.com", "GLOBAL_MNC", "AI_SEMICONDUCTOR", "PUBLIC", "P0", "Santa Clara, US", "Bengaluru,Pune,Hyderabad", null, null),
            c("Qualcomm", "qualcomm.com", "GLOBAL_MNC", "SEMICONDUCTOR", "PUBLIC", "P1", "San Diego, US", "Hyderabad,Bengaluru,Chennai", null, null),
            c("Salesforce", "salesforce.com", "GLOBAL_MNC", "SAAS", "PUBLIC", "P1", "San Francisco, US", "Hyderabad,Bengaluru", null, null),
            c("ServiceNow", "servicenow.com", "GLOBAL_MNC", "SAAS", "PUBLIC", "P1", "Santa Clara, US", "Hyderabad,Bengaluru", null, null),
            c("SAP", "sap.com", "GLOBAL_MNC", "ENTERPRISE", "PUBLIC", "P1", "Walldorf, DE", "Bengaluru,Pune,Gurugram", null, null),
            c("Atlassian", "atlassian.com", "GLOBAL_MNC", "SAAS", "PUBLIC", "P1", "Sydney, AU", "Bengaluru,Remote", null, null),
            c("Uber", "uber.com", "GLOBAL_MNC", "PRODUCT", "PUBLIC", "P1", "San Francisco, US", "Bengaluru,Hyderabad", null, null),
            c("Airbnb", "airbnb.com", "GLOBAL_MNC", "PRODUCT", "PUBLIC", "P1", "San Francisco, US", "Bengaluru,Remote", "ATS_GREENHOUSE", "airbnb"),
            c("Stripe", "stripe.com", "GLOBAL_MNC", "FINTECH", "LATE_STAGE", "P0", "San Francisco, US", "Bengaluru,Remote,Dublin", "ATS_GREENHOUSE", "stripe"),
            c("PayPal", "paypal.com", "GLOBAL_MNC", "FINTECH", "PUBLIC", "P1", "San Jose, US", "Bengaluru,Chennai", null, null),
            c("Visa", "visa.com", "GLOBAL_MNC", "FINTECH", "PUBLIC", "P1", "Foster City, US", "Bengaluru", null, null),
            c("Mastercard", "mastercard.com", "GLOBAL_MNC", "FINTECH", "PUBLIC", "P1", "Purchase, US", "Pune,Vadodara,Gurugram", null, null),
            c("Bloomberg", "bloomberg.com", "GLOBAL_MNC", "FINTECH", "PUBLIC", "P1", "New York, US", "Mumbai,London,New York", null, null),
            c("Goldman Sachs", "goldmansachs.com", "GLOBAL_MNC", "FINANCE", "PUBLIC", "P1", "New York, US", "Bengaluru,Hyderabad", null, null),
            c("JPMorgan Chase", "jpmorganchase.com", "GLOBAL_MNC", "FINANCE", "PUBLIC", "P1", "New York, US", "Bengaluru,Hyderabad,Mumbai", null, null),
            c("Morgan Stanley", "morganstanley.com", "GLOBAL_MNC", "FINANCE", "PUBLIC", "P1", "New York, US", "Bengaluru,Mumbai", null, null),
            c("Walmart Global Tech", "walmart.com", "GLOBAL_MNC", "RETAIL_TECH", "PUBLIC", "P1", "Bentonville, US", "Bengaluru,Chennai", null, null),

            // B. Indian IT Services & Consulting MNCs
            c("TCS", "tcs.com", "INDIAN_IT_SERVICES", "IT_SERVICES", "PUBLIC", "P0", "Mumbai, IN", "Bengaluru,Hyderabad,Chennai,Pune,NCR", null, null),
            c("Infosys", "infosys.com", "INDIAN_IT_SERVICES", "IT_SERVICES", "PUBLIC", "P0", "Bengaluru, IN", "Bengaluru,Hyderabad,Pune,Chennai,Mysuru", null, null),
            c("Wipro", "wipro.com", "INDIAN_IT_SERVICES", "IT_SERVICES", "PUBLIC", "P0", "Bengaluru, IN", "Bengaluru,Hyderabad,Chennai,Pune", null, null),
            c("HCLTech", "hcltech.com", "INDIAN_IT_SERVICES", "IT_SERVICES", "PUBLIC", "P0", "Noida, IN", "Noida,Chennai,Bengaluru,Hyderabad", null, null),
            c("Tech Mahindra", "techmahindra.com", "INDIAN_IT_SERVICES", "IT_SERVICES", "PUBLIC", "P1", "Pune, IN", "Pune,Hyderabad,Bengaluru,Noida", null, null),
            c("LTIMindtree", "ltimindtree.com", "INDIAN_IT_SERVICES", "IT_SERVICES", "PUBLIC", "P1", "Mumbai, IN", "Mumbai,Pune,Bengaluru,Chennai,Hyderabad", null, null),
            c("Accenture", "accenture.com", "INDIAN_IT_SERVICES", "CONSULTING", "PUBLIC", "P0", "Dublin, IE", "Bengaluru,Hyderabad,Pune,Chennai,Gurugram", null, null),
            c("Cognizant", "cognizant.com", "INDIAN_IT_SERVICES", "IT_SERVICES", "PUBLIC", "P0", "Teaneck, US", "Chennai,Bengaluru,Hyderabad,Pune,Kolkata", null, null),
            c("Capgemini", "capgemini.com", "INDIAN_IT_SERVICES", "CONSULTING", "PUBLIC", "P1", "Paris, FR", "Bengaluru,Pune,Mumbai,Hyderabad,Chennai", null, null),
            c("Deloitte", "deloitte.com", "INDIAN_IT_SERVICES", "CONSULTING", "GLOBAL_MNC", "P1", "London, UK", "Hyderabad,Bengaluru,Mumbai,Gurugram", null, null),
            c("Persistent Systems", "persistent.com", "INDIAN_IT_SERVICES", "PRODUCT_ENG", "PUBLIC", "P1", "Pune, IN", "Pune,Nagpur,Hyderabad,Bengaluru", null, null),
            c("KPIT Technologies", "kpit.com", "INDIAN_IT_SERVICES", "ENGINEERING", "PUBLIC", "P1", "Pune, IN", "Pune,Bengaluru", null, null),
            c("EPAM Systems", "epam.com", "INDIAN_IT_SERVICES", "PRODUCT_ENG", "PUBLIC", "P1", "Newtown, US", "Hyderabad,Bengaluru,Pune,Chennai", null, null),
            c("Globant", "globant.com", "INDIAN_IT_SERVICES", "PRODUCT_ENG", "PUBLIC", "P1", "Luxembourg", "Pune,Bengaluru", null, null),
            c("Nagarro", "nagarro.com", "INDIAN_IT_SERVICES", "PRODUCT_ENG", "PUBLIC", "P2", "Munich, DE", "Gurugram,Jaipur,Bengaluru", null, null),
            c("Happiest Minds", "happiestminds.com", "INDIAN_IT_SERVICES", "IT_SERVICES", "PUBLIC", "P2", "Bengaluru, IN", "Bengaluru,Pune,Noida", null, null),

            // C. Indian Product-Based Companies
            c("Zoho", "zoho.com", "INDIAN_PRODUCT", "SAAS", "PUBLIC", "P1", "Chennai, IN", "Chennai,Tenkasi,Bengaluru", null, null),
            c("Freshworks", "freshworks.com", "INDIAN_PRODUCT", "SAAS", "PUBLIC", "P1", "San Mateo / Chennai", "Chennai,Bengaluru,Hyderabad", null, null),
            c("Postman", "postman.com", "INDIAN_PRODUCT", "DEV_TOOLS", "LATE_STAGE", "P1", "San Francisco / Bengaluru", "Bengaluru,Remote", "ATS_GREENHOUSE", "postman"),
            c("BrowserStack", "browserstack.com", "INDIAN_PRODUCT", "DEV_TOOLS", "LATE_STAGE", "P1", "Mumbai, IN", "Mumbai,Bengaluru,Remote", null, null),
            c("Chargebee", "chargebee.com", "INDIAN_PRODUCT", "SAAS", "LATE_STAGE", "P1", "Chennai, IN", "Chennai,Bengaluru,Remote", null, null),
            c("Druva", "druva.com", "INDIAN_PRODUCT", "CLOUD", "LATE_STAGE", "P1", "Santa Clara / Pune", "Pune,Bengaluru", null, null),
            c("Hasura", "hasura.io", "INDIAN_PRODUCT", "DEV_TOOLS", "GROWTH", "P1", "San Francisco / Bengaluru", "Bengaluru,Remote", null, null),
            c("Razorpay", "razorpay.com", "INDIAN_PRODUCT", "FINTECH", "LATE_STAGE", "P1", "Bengaluru, IN", "Bengaluru", null, null),
            c("PhonePe", "phonepe.com", "INDIAN_PRODUCT", "FINTECH", "LATE_STAGE", "P1", "Bengaluru, IN", "Bengaluru,Pune", null, null),
            c("CRED", "cred.club", "INDIAN_PRODUCT", "FINTECH", "LATE_STAGE", "P1", "Bengaluru, IN", "Bengaluru", null, null),
            c("Groww", "groww.in", "INDIAN_PRODUCT", "FINTECH", "LATE_STAGE", "P1", "Bengaluru, IN", "Bengaluru", null, null),
            c("Zerodha", "zerodha.com", "INDIAN_PRODUCT", "FINTECH", "LATE_STAGE", "P1", "Bengaluru, IN", "Bengaluru", null, null),
            c("Juspay", "juspay.in", "INDIAN_PRODUCT", "PAYMENTS", "GROWTH", "P1", "Bengaluru, IN", "Bengaluru", null, null),
            c("Flipkart", "flipkart.com", "INDIAN_PRODUCT", "ECOMMERCE", "LATE_STAGE", "P1", "Bengaluru, IN", "Bengaluru", null, null),
            c("Swiggy", "swiggy.com", "INDIAN_PRODUCT", "CONSUMER_TECH", "PUBLIC", "P1", "Bengaluru, IN", "Bengaluru", null, null),
            c("Zomato", "zomato.com", "INDIAN_PRODUCT", "CONSUMER_TECH", "PUBLIC", "P1", "Gurugram, IN", "Gurugram", null, null),
            c("Meesho", "meesho.com", "INDIAN_PRODUCT", "ECOMMERCE", "LATE_STAGE", "P1", "Bengaluru, IN", "Bengaluru", null, null),
            c("Delhivery", "delhivery.com", "INDIAN_PRODUCT", "LOGISTICS", "PUBLIC", "P2", "Gurugram, IN", "Gurugram,Bengaluru", null, null),

            // D. Indian Startups & High-Growth
            c("Zepto", "zeptonow.com", "INDIAN_STARTUP", "QUICK_COMMERCE", "GROWTH", "P2", "Mumbai / Bengaluru", "Bengaluru,Mumbai", null, null),
            c("Urban Company", "urbancompany.com", "INDIAN_STARTUP", "CONSUMER_TECH", "LATE_STAGE", "P2", "Gurugram, IN", "Gurugram,Bengaluru", null, null),
            c("Darwinbox", "darwinbox.com", "INDIAN_STARTUP", "HR_SAAS", "GROWTH", "P2", "Hyderabad, IN", "Hyderabad,Bengaluru", null, null),
            c("Whatfix", "whatfix.com", "INDIAN_STARTUP", "SAAS", "GROWTH", "P2", "Bengaluru, IN", "Bengaluru", null, null),
            c("Atlan", "atlan.com", "INDIAN_STARTUP", "DATA_INFRA", "GROWTH", "P2", "Singapore / Delhi", "Remote,Bengaluru,NCR", "ATS_ASHBY", "atlan"),
            c("Fractal Analytics", "fractal.ai", "INDIAN_STARTUP", "AI_ANALYTICS", "LATE_STAGE", "P2", "Mumbai, IN", "Mumbai,Bengaluru,Gurugram", null, null),
            c("Cashfree Payments", "cashfree.com", "INDIAN_STARTUP", "FINTECH", "GROWTH", "P2", "Bengaluru, IN", "Bengaluru", null, null),
            c("Keka", "keka.com", "INDIAN_STARTUP", "HR_SAAS", "GROWTH", "P2", "Hyderabad, IN", "Hyderabad", null, null),

            // E. AI, ML & AI Infrastructure
            c("OpenAI", "openai.com", "AI_ML", "AI_NATIVE", "LATE_STAGE", "P1", "San Francisco, US", "San Francisco,London,Remote", "ATS_ASHBY", "openai"),
            c("Anthropic", "anthropic.com", "AI_ML", "AI_NATIVE", "LATE_STAGE", "P1", "San Francisco, US", "San Francisco,New York,London", "ATS_GREENHOUSE", "anthropic"),
            c("Databricks", "databricks.com", "AI_ML", "DATA_AI", "LATE_STAGE", "P1", "San Francisco, US", "Bengaluru,Amsterdam,San Francisco", "ATS_GREENHOUSE", "databricks"),
            c("Hugging Face", "huggingface.co", "AI_ML", "OPEN_SOURCE_AI", "GROWTH", "P1", "New York, US", "Remote,Paris,New York", null, null),
            c("Cohere", "cohere.com", "AI_ML", "ENTERPRISE_AI", "GROWTH", "P2", "Toronto, CA", "Toronto,London,Remote", "ATS_ASHBY", "cohere"),
            c("Scale AI", "scale.com", "AI_ML", "AI_INFRA", "LATE_STAGE", "P2", "San Francisco, US", "San Francisco,Remote", null, null),
            c("Perplexity", "perplexity.ai", "AI_ML", "AI_SEARCH", "GROWTH", "P2", "San Francisco, US", "San Francisco", "ATS_ASHBY", "perplexity"),
            c("Pinecone", "pinecone.io", "AI_ML", "VECTOR_DB", "GROWTH", "P2", "New York, US", "Remote,New York", null, null),
            c("LangChain", "langchain.com", "AI_ML", "LLM_INFRA", "GROWTH", "P2", "San Francisco, US", "San Francisco,Remote", "ATS_ASHBY", "langchain"),
            c("Sarvam AI", "sarvam.ai", "AI_ML", "INDIAN_AI", "SEED_SERIES_A", "P2", "Bengaluru, IN", "Bengaluru", null, null),
            c("Krutrim", "olakrutrim.com", "AI_ML", "INDIAN_AI", "GROWTH", "P2", "Bengaluru, IN", "Bengaluru", null, null),

            // F. Cloud, DevOps, Cybersecurity & DevTools
            c("Cloudflare", "cloudflare.com", "CLOUD_DEVOPS", "CLOUD_SECURITY", "PUBLIC", "P1", "San Francisco, US", "Austin,London,Singapore,Remote", "ATS_GREENHOUSE", "cloudflare"),
            c("Datadog", "datadoghq.com", "CLOUD_DEVOPS", "OBSERVABILITY", "PUBLIC", "P1", "New York, US", "New York,Paris,Remote", "ATS_GREENHOUSE", "datadog"),
            c("MongoDB", "mongodb.com", "CLOUD_DEVOPS", "DATABASE", "PUBLIC", "P1", "New York, US", "Bengaluru,Gurugram,Dublin,Remote", "ATS_GREENHOUSE", "mongodb"),
            c("GitLab", "gitlab.com", "CLOUD_DEVOPS", "DEVOPS", "PUBLIC", "P1", "Remote", "Remote,Global", "ATS_GREENHOUSE", "gitlab"),
            c("Grafana Labs", "grafana.com", "CLOUD_DEVOPS", "OBSERVABILITY", "LATE_STAGE", "P1", "Remote", "Remote,Global", "ATS_GREENHOUSE", "grafanalabs"),
            c("Figma", "figma.com", "CLOUD_DEVOPS", "DESIGN_DEVTOOLS", "LATE_STAGE", "P1", "San Francisco, US", "San Francisco,New York,London", "ATS_GREENHOUSE", "figma"),
            c("Linear", "linear.app", "CLOUD_DEVOPS", "DEV_TOOLS", "GROWTH", "P2", "San Francisco, US", "Remote,Global", "ATS_ASHBY", "linear"),
            c("Vercel", "vercel.com", "CLOUD_DEVOPS", "DEV_INFRA", "LATE_STAGE", "P1", "San Francisco, US", "Remote,Global", "ATS_GREENHOUSE", "vercel"),
            c("Supabase", "supabase.com", "CLOUD_DEVOPS", "BACKEND_INFRA", "GROWTH", "P2", "Remote", "Remote,Global", "ATS_ASHBY", "supabase"),
            c("Snyk", "snyk.io", "CLOUD_DEVOPS", "CYBERSECURITY", "LATE_STAGE", "P2", "Boston, US", "London,Boston,Remote", null, null),

            // G. Other Sectors & Indian GCCs
            c("Bosch", "bosch.com", "OTHER_GCC", "AUTOMOTIVE", "GLOBAL_MNC", "P1", "Stuttgart, DE", "Bengaluru,Coimbatore,Pune", null, null),
            c("Mercedes-Benz R&D India", "mercedes-benz.com", "OTHER_GCC", "AUTOMOTIVE", "GCC", "P1", "Bengaluru, IN", "Bengaluru,Pune", null, null),
            c("AMD", "amd.com", "OTHER_GCC", "SEMICONDUCTOR", "PUBLIC", "P1", "Santa Clara, US", "Bengaluru,Hyderabad", null, null),
            c("Texas Instruments", "ti.com", "OTHER_GCC", "SEMICONDUCTOR", "PUBLIC", "P1", "Dallas, US", "Bengaluru", null, null),
            c("Barclays", "barclays.com", "OTHER_GCC", "BANKING_GCC", "PUBLIC", "P1", "London, UK", "Pune,Chennai,Mumbai", null, null),
            c("Wells Fargo", "wellsfargo.com", "OTHER_GCC", "BANKING_GCC", "PUBLIC", "P1", "San Francisco, US", "Bengaluru,Hyderabad,Chennai", null, null),
            c("American Express", "americanexpress.com", "OTHER_GCC", "FINANCE_GCC", "PUBLIC", "P1", "New York, US", "Gurugram,Bengaluru", null, null),
            c("Target India", "target.com", "OTHER_GCC", "RETAIL_GCC", "GCC", "P2", "Bengaluru, IN", "Bengaluru", null, null),
            c("Optum", "optum.com", "OTHER_GCC", "HEALTHCARE_GCC", "PUBLIC", "P1", "Eden Prairie, US", "Hyderabad,Gurugram,Noida", null, null)
        );

        int sourcesCreated = 0;
        for (SeedCompany s : seeds) {
            String slug = toSlug(s.name());
            Company company = new Company();
            company.setName(s.name());
            company.setSlug(slug);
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
            Company savedCompany = companyRepository.save(company);

            if (s.atsType() != null && s.atsSlug() != null) {
                JobSource source = new JobSource();
                source.setCompany(savedCompany);
                source.setName(s.name() + " Career Board");
                source.setSourceType(s.atsType());
                source.setAtsProvider(s.atsType().replace("ATS_", ""));
                source.setAtsCompanySlug(s.atsSlug());
                source.setSyncIntervalMinutes(60);
                source.setEnabled(true);
                jobSourceRepository.save(source);
                sourcesCreated++;
            }
        }

        log.info("Seeded {} prioritized companies and {} live ATS job sources.", seeds.size(), sourcesCreated);
    }

    private static SeedCompany c(
            String name, String domain, String category, String type, String stage,
            String priority, String hq, String cities, String atsType, String atsSlug) {
        return new SeedCompany(name, domain, category, type, stage, priority, hq, cities, atsType, atsSlug);
    }

    private static String toSlug(String name) {
        return name.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", "");
    }
}
