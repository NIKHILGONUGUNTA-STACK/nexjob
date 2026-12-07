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

import java.util.ArrayList;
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
        List<SeedCompany> seeds = new ArrayList<>();
        seeds.addAll(globalMncs());
        seeds.addAll(indianItServices());
        seeds.addAll(indianProductCompanies());
        seeds.addAll(indianStartups());
        seeds.addAll(aiMlCompanies());
        seeds.addAll(cloudDevOpsCompanies());
        seeds.addAll(otherSectorCompanies());

        int companiesAdded = 0;
        int sourcesAdded = 0;

        for (SeedCompany s : seeds) {
            String slug = toSlug(s.name());
            Company company = companyRepository.findBySlug(slug).orElse(null);
            if (company == null) {
                company = new Company();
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
                company = companyRepository.save(company);
                companiesAdded++;
            }

            if (s.atsType() != null && s.atsSlug() != null
                    && jobSourceRepository.findBySourceTypeAndAtsCompanySlug(s.atsType(), s.atsSlug()).isEmpty()) {
                JobSource source = new JobSource();
                source.setCompany(company);
                source.setName(s.name() + " Career Board");
                source.setSourceType(s.atsType());
                source.setAtsProvider(s.atsType().replace("ATS_", ""));
                source.setAtsCompanySlug(s.atsSlug());
                source.setSyncIntervalMinutes(60);
                source.setEnabled(true);
                jobSourceRepository.save(source);
                sourcesAdded++;
            }
        }

        if (companiesAdded > 0 || sourcesAdded > 0) {
            log.info("Registry sync complete: added {} companies and {} ATS job sources (total catalog size: {}).",
                    companiesAdded, sourcesAdded, seeds.size());
        }
    }

    private static List<SeedCompany> globalMncs() {
        return List.of(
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
            c("Dell Technologies", "dell.com", "GLOBAL_MNC", "ENTERPRISE", "PUBLIC", "P1", "Round Rock, US", "Bengaluru,Hyderabad", null, null),
            c("HP", "hp.com", "GLOBAL_MNC", "ENTERPRISE", "PUBLIC", "P1", "Palo Alto, US", "Bengaluru,Chennai", null, null),
            c("Salesforce", "salesforce.com", "GLOBAL_MNC", "SAAS", "PUBLIC", "P1", "San Francisco, US", "Hyderabad,Bengaluru", null, null),
            c("ServiceNow", "servicenow.com", "GLOBAL_MNC", "SAAS", "PUBLIC", "P1", "Santa Clara, US", "Hyderabad,Bengaluru", null, null),
            c("SAP", "sap.com", "GLOBAL_MNC", "ENTERPRISE", "PUBLIC", "P1", "Walldorf, DE", "Bengaluru,Pune,Gurugram", null, null),
            c("VMware", "vmware.com", "GLOBAL_MNC", "CLOUD", "GLOBAL_MNC", "P1", "Palo Alto, US", "Bengaluru,Pune", null, null),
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
            c("Walmart Global Tech", "walmart.com", "GLOBAL_MNC", "RETAIL_TECH", "PUBLIC", "P1", "Bentonville, US", "Bengaluru,Chennai", null, null)
        );
    }

    private static List<SeedCompany> indianItServices() {
        return List.of(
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
            c("EY", "ey.com", "INDIAN_IT_SERVICES", "CONSULTING", "GLOBAL_MNC", "P1", "London, UK", "Bengaluru,Hyderabad,Gurugram,Mumbai", null, null),
            c("KPMG", "kpmg.com", "INDIAN_IT_SERVICES", "CONSULTING", "GLOBAL_MNC", "P1", "Amstelveen, NL", "Bengaluru,Gurugram,Mumbai,Pune", null, null),
            c("PwC", "pwc.com", "INDIAN_IT_SERVICES", "CONSULTING", "GLOBAL_MNC", "P1", "London, UK", "Bengaluru,Hyderabad,Kolkata,Mumbai", null, null),
            c("DXC Technology", "dxc.com", "INDIAN_IT_SERVICES", "IT_SERVICES", "PUBLIC", "P1", "Ashburn, US", "Bengaluru,Chennai,Noida,Hyderabad", null, null),
            c("CGI", "cgi.com", "INDIAN_IT_SERVICES", "IT_SERVICES", "PUBLIC", "P1", "Montreal, CA", "Bengaluru,Hyderabad,Chennai,Mumbai", null, null),
            c("NTT DATA", "nttdata.com", "INDIAN_IT_SERVICES", "IT_SERVICES", "PUBLIC", "P1", "Tokyo, JP", "Bengaluru,Hyderabad,Chennai,Noida", null, null),
            c("Fujitsu", "fujitsu.com", "INDIAN_IT_SERVICES", "IT_SERVICES", "PUBLIC", "P1", "Tokyo, JP", "Pune,Bengaluru,Noida,Chennai", null, null),
            c("UST", "ust.com", "INDIAN_IT_SERVICES", "IT_SERVICES", "LATE_STAGE", "P1", "Aliso Viejo, US", "Thiruvananthapuram,Bengaluru,Kochi,Hyderabad", null, null),
            c("Mphasis", "mphasis.com", "INDIAN_IT_SERVICES", "IT_SERVICES", "PUBLIC", "P1", "Bengaluru, IN", "Bengaluru,Pune,Chennai,Mumbai", null, null),
            c("Persistent Systems", "persistent.com", "INDIAN_IT_SERVICES", "PRODUCT_ENG", "PUBLIC", "P1", "Pune, IN", "Pune,Nagpur,Hyderabad,Bengaluru", null, null),
            c("Hexaware", "hexaware.com", "INDIAN_IT_SERVICES", "IT_SERVICES", "PUBLIC", "P1", "Navi Mumbai, IN", "Mumbai,Chennai,Pune,Noida", null, null),
            c("Coforge", "coforge.com", "INDIAN_IT_SERVICES", "IT_SERVICES", "PUBLIC", "P1", "Noida, IN", "Noida,Greater Noida,Bengaluru,Hyderabad", null, null),
            c("Birlasoft", "birlasoft.com", "INDIAN_IT_SERVICES", "IT_SERVICES", "PUBLIC", "P1", "Pune, IN", "Pune,Noida,Bengaluru,Hyderabad", null, null),
            c("Zensar Technologies", "zensar.com", "INDIAN_IT_SERVICES", "IT_SERVICES", "PUBLIC", "P1", "Pune, IN", "Pune,Hyderabad,Bengaluru", null, null),
            c("KPIT Technologies", "kpit.com", "INDIAN_IT_SERVICES", "ENGINEERING", "PUBLIC", "P1", "Pune, IN", "Pune,Bengaluru", null, null),
            c("Virtusa", "virtusa.com", "INDIAN_IT_SERVICES", "IT_SERVICES", "GLOBAL_MNC", "P1", "Southborough, US", "Hyderabad,Chennai,Pune,Bengaluru", null, null),
            c("Mastek", "mastek.com", "INDIAN_IT_SERVICES", "IT_SERVICES", "PUBLIC", "P1", "Mumbai, IN", "Mumbai,Pune,Ahmedabad,Chennai", null, null),
            c("Sopra Steria", "soprasteria.com", "INDIAN_IT_SERVICES", "IT_SERVICES", "PUBLIC", "P1", "Paris, FR", "Noida,Bengaluru,Pune,Chennai", null, null),
            c("EPAM Systems", "epam.com", "INDIAN_IT_SERVICES", "PRODUCT_ENG", "PUBLIC", "P1", "Newtown, US", "Hyderabad,Bengaluru,Pune,Chennai", null, null),
            c("Globant", "globant.com", "INDIAN_IT_SERVICES", "PRODUCT_ENG", "PUBLIC", "P1", "Luxembourg", "Pune,Bengaluru", null, null),
            c("Nagarro", "nagarro.com", "INDIAN_IT_SERVICES", "PRODUCT_ENG", "PUBLIC", "P2", "Munich, DE", "Gurugram,Jaipur,Bengaluru", null, null),
            c("Happiest Minds", "happiestminds.com", "INDIAN_IT_SERVICES", "IT_SERVICES", "PUBLIC", "P2", "Bengaluru, IN", "Bengaluru,Pune,Noida", null, null)
        );
    }

    private static List<SeedCompany> indianProductCompanies() {
        return List.of(
            c("Zoho", "zoho.com", "INDIAN_PRODUCT", "SAAS", "PUBLIC", "P1", "Chennai, IN", "Chennai,Tenkasi,Bengaluru", null, null),
            c("Freshworks", "freshworks.com", "INDIAN_PRODUCT", "SAAS", "PUBLIC", "P1", "San Mateo / Chennai", "Chennai,Bengaluru,Hyderabad", null, null),
            c("Postman", "postman.com", "INDIAN_PRODUCT", "DEV_TOOLS", "LATE_STAGE", "P1", "San Francisco / Bengaluru", "Bengaluru,Remote", "ATS_GREENHOUSE", "postman"),
            c("BrowserStack", "browserstack.com", "INDIAN_PRODUCT", "DEV_TOOLS", "LATE_STAGE", "P1", "Mumbai, IN", "Mumbai,Bengaluru,Remote", null, null),
            c("Chargebee", "chargebee.com", "INDIAN_PRODUCT", "SAAS", "LATE_STAGE", "P1", "Chennai, IN", "Chennai,Bengaluru,Remote", null, null),
            c("Druva", "druva.com", "INDIAN_PRODUCT", "CLOUD", "LATE_STAGE", "P1", "Santa Clara / Pune", "Pune,Bengaluru", null, null),
            c("Hasura", "hasura.io", "INDIAN_PRODUCT", "DEV_TOOLS", "GROWTH", "P1", "San Francisco / Bengaluru", "Bengaluru,Remote", null, null),
            c("Razorpay", "razorpay.com", "INDIAN_PRODUCT", "FINTECH", "LATE_STAGE", "P1", "Bengaluru, IN", "Bengaluru", null, null),
            c("Pine Labs", "pinelabs.com", "INDIAN_PRODUCT", "FINTECH", "LATE_STAGE", "P1", "Noida, IN", "Noida,Bengaluru,Mumbai", null, null),
            c("PhonePe", "phonepe.com", "INDIAN_PRODUCT", "FINTECH", "LATE_STAGE", "P1", "Bengaluru, IN", "Bengaluru,Pune", null, null),
            c("CRED", "cred.club", "INDIAN_PRODUCT", "FINTECH", "LATE_STAGE", "P1", "Bengaluru, IN", "Bengaluru", null, null),
            c("Groww", "groww.in", "INDIAN_PRODUCT", "FINTECH", "LATE_STAGE", "P1", "Bengaluru, IN", "Bengaluru", null, null),
            c("Zerodha", "zerodha.com", "INDIAN_PRODUCT", "FINTECH", "LATE_STAGE", "P1", "Bengaluru, IN", "Bengaluru", null, null),
            c("Navi", "navi.com", "INDIAN_PRODUCT", "FINTECH", "LATE_STAGE", "P1", "Bengaluru, IN", "Bengaluru", null, null),
            c("Juspay", "juspay.in", "INDIAN_PRODUCT", "PAYMENTS", "GROWTH", "P1", "Bengaluru, IN", "Bengaluru", null, null),
            c("Dream11", "dream11.com", "INDIAN_PRODUCT", "GAMING", "LATE_STAGE", "P1", "Mumbai, IN", "Mumbai,Bengaluru", null, null),
            c("Games24x7", "games24x7.com", "INDIAN_PRODUCT", "GAMING", "LATE_STAGE", "P1", "Mumbai, IN", "Mumbai,Bengaluru", null, null),
            c("Meesho", "meesho.com", "INDIAN_PRODUCT", "ECOMMERCE", "LATE_STAGE", "P1", "Bengaluru, IN", "Bengaluru", null, null),
            c("Flipkart", "flipkart.com", "INDIAN_PRODUCT", "ECOMMERCE", "LATE_STAGE", "P1", "Bengaluru, IN", "Bengaluru", null, null),
            c("Myntra", "myntra.com", "INDIAN_PRODUCT", "ECOMMERCE", "LATE_STAGE", "P1", "Bengaluru, IN", "Bengaluru", null, null),
            c("Swiggy", "swiggy.com", "INDIAN_PRODUCT", "CONSUMER_TECH", "PUBLIC", "P1", "Bengaluru, IN", "Bengaluru", null, null),
            c("Zomato", "zomato.com", "INDIAN_PRODUCT", "CONSUMER_TECH", "PUBLIC", "P1", "Gurugram, IN", "Gurugram", null, null),
            c("Ola", "olacabs.com", "INDIAN_PRODUCT", "MOBILITY", "LATE_STAGE", "P1", "Bengaluru, IN", "Bengaluru", null, null),
            c("Ather Energy", "atherenergy.com", "INDIAN_PRODUCT", "MOBILITY", "PUBLIC", "P1", "Bengaluru, IN", "Bengaluru,Hosur", null, null),
            c("InMobi", "inmobi.com", "INDIAN_PRODUCT", "ADTECH", "LATE_STAGE", "P1", "Bengaluru, IN", "Bengaluru", null, null),
            c("ShareChat", "sharechat.com", "INDIAN_PRODUCT", "SOCIAL_TECH", "LATE_STAGE", "P1", "Bengaluru, IN", "Bengaluru", null, null),
            c("Jio Platforms", "jio.com", "INDIAN_PRODUCT", "TECHNOLOGY", "PUBLIC", "P1", "Mumbai, IN", "Mumbai,Bengaluru,Hyderabad", null, null),
            c("Acko", "acko.com", "INDIAN_PRODUCT", "INSURTECH", "LATE_STAGE", "P1", "Bengaluru, IN", "Bengaluru", null, null),
            c("Policybazaar", "policybazaar.com", "INDIAN_PRODUCT", "INSURTECH", "PUBLIC", "P1", "Gurugram, IN", "Gurugram", null, null),
            c("Delhivery", "delhivery.com", "INDIAN_PRODUCT", "LOGISTICS", "PUBLIC", "P2", "Gurugram, IN", "Gurugram,Bengaluru", null, null)
        );
    }

    private static List<SeedCompany> indianStartups() {
        return List.of(
            c("Zepto", "zeptonow.com", "INDIAN_STARTUP", "QUICK_COMMERCE", "GROWTH", "P2", "Mumbai / Bengaluru", "Bengaluru,Mumbai", null, null),
            c("Blinkit", "blinkit.com", "INDIAN_STARTUP", "QUICK_COMMERCE", "GROWTH", "P2", "Gurugram, IN", "Gurugram,Bengaluru", null, null),
            c("Urban Company", "urbancompany.com", "INDIAN_STARTUP", "CONSUMER_TECH", "LATE_STAGE", "P2", "Gurugram, IN", "Gurugram,Bengaluru", null, null),
            c("NoBroker", "nobroker.in", "INDIAN_STARTUP", "PROPTECH", "GROWTH", "P2", "Bengaluru, IN", "Bengaluru,Mumbai,Pune", null, null),
            c("CarDekho", "cardekho.com", "INDIAN_STARTUP", "AUTO_TECH", "LATE_STAGE", "P2", "Jaipur, IN", "Jaipur,Gurugram,Bengaluru", null, null),
            c("Cars24", "cars24.com", "INDIAN_STARTUP", "AUTO_TECH", "LATE_STAGE", "P2", "Gurugram, IN", "Gurugram,Bengaluru", null, null),
            c("Porter", "porter.in", "INDIAN_STARTUP", "LOGISTICS", "GROWTH", "P2", "Bengaluru, IN", "Bengaluru,Mumbai", null, null),
            c("OfBusiness", "ofbusiness.com", "INDIAN_STARTUP", "B2B_COMMERCE", "LATE_STAGE", "P2", "Gurugram, IN", "Gurugram,Bengaluru", null, null),
            c("Moglix", "moglix.com", "INDIAN_STARTUP", "B2B_COMMERCE", "LATE_STAGE", "P2", "Noida, IN", "Noida,Bengaluru", null, null),
            c("Darwinbox", "darwinbox.com", "INDIAN_STARTUP", "HR_SAAS", "GROWTH", "P2", "Hyderabad, IN", "Hyderabad,Bengaluru", null, null),
            c("Whatfix", "whatfix.com", "INDIAN_STARTUP", "SAAS", "GROWTH", "P2", "Bengaluru, IN", "Bengaluru", null, null),
            c("CleverTap", "clevertap.com", "INDIAN_STARTUP", "SAAS", "GROWTH", "P2", "Mumbai, IN", "Mumbai,Bengaluru", null, null),
            c("Dukaan", "mydukaan.io", "INDIAN_STARTUP", "SAAS", "GROWTH", "P2", "Bengaluru, IN", "Bengaluru", null, null),
            c("LeadSquared", "leadsquared.com", "INDIAN_STARTUP", "SAAS", "GROWTH", "P2", "Bengaluru, IN", "Bengaluru", null, null),
            c("Wingify", "wingify.com", "INDIAN_STARTUP", "SAAS", "GROWTH", "P2", "New Delhi, IN", "New Delhi,Remote", null, null),
            c("Indium Software", "indiumsoftware.com", "INDIAN_STARTUP", "SOFTWARE_ENG", "GROWTH", "P2", "Chennai, IN", "Chennai,Bengaluru,Hyderabad", null, null),
            c("Yellow.ai", "yellow.ai", "INDIAN_STARTUP", "CONVERSATIONAL_AI", "GROWTH", "P2", "Bengaluru, IN", "Bengaluru", null, null),
            c("Fractal Analytics", "fractal.ai", "INDIAN_STARTUP", "AI_ANALYTICS", "LATE_STAGE", "P2", "Mumbai, IN", "Mumbai,Bengaluru,Gurugram", null, null),
            c("Tiger Analytics", "tigeranalytics.com", "INDIAN_STARTUP", "AI_ANALYTICS", "GROWTH", "P2", "Chennai, IN", "Chennai,Bengaluru,Hyderabad", null, null),
            c("LatentView Analytics", "latentview.com", "INDIAN_STARTUP", "DATA_ANALYTICS", "PUBLIC", "P2", "Chennai, IN", "Chennai,Bengaluru", null, null),
            c("Tredence", "tredence.com", "INDIAN_STARTUP", "DATA_AI", "GROWTH", "P2", "San Jose / Bengaluru", "Bengaluru,Chennai,Gurugram", null, null),
            c("Yubi", "go-yubi.com", "INDIAN_STARTUP", "FINTECH", "GROWTH", "P2", "Chennai, IN", "Chennai,Bengaluru", null, null),
            c("Zeta", "zeta.tech", "INDIAN_STARTUP", "BANKING_TECH", "GROWTH", "P2", "Bengaluru, IN", "Bengaluru,Hyderabad", null, null),
            c("Setu", "setu.co", "INDIAN_STARTUP", "FINTECH", "GROWTH", "P2", "Bengaluru, IN", "Bengaluru", null, null),
            c("Jupiter", "jupiter.money", "INDIAN_STARTUP", "FINTECH", "GROWTH", "P2", "Bengaluru, IN", "Bengaluru,Mumbai", null, null),
            c("Athera", "athera.in", "INDIAN_STARTUP", "TECHNOLOGY", "SEED_SERIES_A", "P3", "Bengaluru, IN", "Bengaluru", null, null),
            c("Unacademy", "unacademy.com", "INDIAN_STARTUP", "EDTECH", "LATE_STAGE", "P2", "Bengaluru, IN", "Bengaluru", null, null),
            c("Physics Wallah", "pw.live", "INDIAN_STARTUP", "EDTECH", "LATE_STAGE", "P2", "Noida, IN", "Noida,Bengaluru", null, null),
            c("upGrad", "upgrad.com", "INDIAN_STARTUP", "EDTECH", "LATE_STAGE", "P2", "Mumbai, IN", "Mumbai,Bengaluru", null, null),
            c("Tata 1mg", "1mg.com", "INDIAN_STARTUP", "HEALTHTECH", "LATE_STAGE", "P2", "Gurugram, IN", "Gurugram,Bengaluru", null, null),
            c("Practo", "practo.com", "INDIAN_STARTUP", "HEALTHTECH", "GROWTH", "P2", "Bengaluru, IN", "Bengaluru", null, null),
            c("Innovaccer", "innovaccer.com", "INDIAN_STARTUP", "HEALTHTECH", "LATE_STAGE", "P2", "Noida / San Francisco", "Noida,Bengaluru", null, null),
            c("Rebel Foods", "rebelfoods.com", "INDIAN_STARTUP", "FOODTECH", "LATE_STAGE", "P2", "Mumbai, IN", "Mumbai,Pune,Bengaluru", null, null),
            c("apna", "apna.co", "INDIAN_STARTUP", "HRTECH", "GROWTH", "P2", "Bengaluru, IN", "Bengaluru", null, null),
            c("Mindtickle", "mindtickle.com", "INDIAN_STARTUP", "SAAS", "LATE_STAGE", "P2", "Pune / San Francisco", "Pune,Bengaluru", null, null),
            c("Atlan", "atlan.com", "INDIAN_STARTUP", "DATA_INFRA", "GROWTH", "P2", "Singapore / Delhi", "Remote,Bengaluru,NCR", "ATS_ASHBY", "atlan"),
            c("Acceldata", "acceldata.io", "INDIAN_STARTUP", "DATA_INFRA", "GROWTH", "P2", "Campbell / Bengaluru", "Bengaluru,Pune", null, null),
            c("Cashfree Payments", "cashfree.com", "INDIAN_STARTUP", "FINTECH", "GROWTH", "P2", "Bengaluru, IN", "Bengaluru", null, null),
            c("Keka", "keka.com", "INDIAN_STARTUP", "HR_SAAS", "GROWTH", "P2", "Hyderabad, IN", "Hyderabad", null, null)
        );
    }

    private static List<SeedCompany> aiMlCompanies() {
        return List.of(
            c("OpenAI", "openai.com", "AI_ML", "AI_NATIVE", "LATE_STAGE", "P1", "San Francisco, US", "San Francisco,London,Remote", "ATS_ASHBY", "openai"),
            c("Anthropic", "anthropic.com", "AI_ML", "AI_NATIVE", "LATE_STAGE", "P1", "San Francisco, US", "San Francisco,New York,London", "ATS_GREENHOUSE", "anthropic"),
            c("Databricks", "databricks.com", "AI_ML", "DATA_AI", "LATE_STAGE", "P1", "San Francisco, US", "Bengaluru,Amsterdam,San Francisco", "ATS_GREENHOUSE", "databricks"),
            c("Hugging Face", "huggingface.co", "AI_ML", "OPEN_SOURCE_AI", "GROWTH", "P1", "New York, US", "Remote,Paris,New York", null, null),
            c("Cohere", "cohere.com", "AI_ML", "ENTERPRISE_AI", "GROWTH", "P2", "Toronto, CA", "Toronto,London,Remote", "ATS_ASHBY", "cohere"),
            c("Scale AI", "scale.com", "AI_ML", "AI_INFRA", "LATE_STAGE", "P2", "San Francisco, US", "San Francisco,Remote", null, null),
            c("Mistral AI", "mistral.ai", "AI_ML", "AI_NATIVE", "GROWTH", "P2", "Paris, FR", "Paris,London,Palo Alto", null, null),
            c("Perplexity", "perplexity.ai", "AI_ML", "AI_SEARCH", "GROWTH", "P2", "San Francisco, US", "San Francisco", "ATS_ASHBY", "perplexity"),
            c("Glean", "glean.com", "AI_ML", "ENTERPRISE_AI", "LATE_STAGE", "P2", "Palo Alto, US", "Bengaluru,Palo Alto,Remote", null, null),
            c("Together AI", "together.ai", "AI_ML", "AI_INFRA", "GROWTH", "P2", "San Francisco, US", "San Francisco,Remote", null, null),
            c("Groq", "groq.com", "AI_ML", "AI_HARDWARE", "GROWTH", "P2", "Mountain View, US", "Mountain View,Remote", null, null),
            c("CoreWeave", "coreweave.com", "AI_ML", "GPU_CLOUD", "LATE_STAGE", "P2", "Roseland, US", "New York,Remote", null, null),
            c("Anyscale", "anyscale.com", "AI_ML", "DISTRIBUTED_AI", "GROWTH", "P2", "San Francisco, US", "San Francisco,Remote", null, null),
            c("Weights & Biases", "wandb.ai", "AI_ML", "ML_TOOLING", "GROWTH", "P2", "San Francisco, US", "San Francisco,Remote", null, null),
            c("Pinecone", "pinecone.io", "AI_ML", "VECTOR_DB", "GROWTH", "P2", "New York, US", "Remote,New York", null, null),
            c("LangChain", "langchain.com", "AI_ML", "LLM_INFRA", "GROWTH", "P2", "San Francisco, US", "San Francisco,Remote", "ATS_ASHBY", "langchain"),
            c("Fireworks AI", "fireworks.ai", "AI_ML", "AI_INFERENCE", "GROWTH", "P2", "Redwood City, US", "Redwood City,Remote", null, null),
            c("Replicate", "replicate.com", "AI_ML", "AI_DEPLOYMENT", "GROWTH", "P2", "San Francisco, US", "San Francisco,Remote", null, null),
            c("SambaNova", "sambanova.ai", "AI_ML", "AI_INFRA", "LATE_STAGE", "P2", "Palo Alto, US", "Palo Alto,Bengaluru", null, null),
            c("Nscale", "nscale.com", "AI_ML", "AI_CLOUD", "GROWTH", "P3", "London, UK", "London,Remote", null, null),
            c("Sarvam AI", "sarvam.ai", "AI_ML", "INDIAN_AI", "SEED_SERIES_A", "P2", "Bengaluru, IN", "Bengaluru", null, null),
            c("Krutrim", "olakrutrim.com", "AI_ML", "INDIAN_AI", "GROWTH", "P2", "Bengaluru, IN", "Bengaluru", null, null),
            c("Neysa", "neysa.ai", "AI_ML", "AI_INFRA", "SEED_SERIES_A", "P3", "Mumbai, IN", "Mumbai,Bengaluru", null, null),
            c("Observe.AI", "observe.ai", "AI_ML", "CONVERSATIONAL_AI", "GROWTH", "P2", "San Francisco / Bengaluru", "Bengaluru,San Francisco", null, null),
            c("Haptik", "haptik.ai", "AI_ML", "CONVERSATIONAL_AI", "GROWTH", "P2", "Mumbai, IN", "Mumbai,Bengaluru", null, null)
        );
    }

    private static List<SeedCompany> cloudDevOpsCompanies() {
        return List.of(
            c("Cloudflare", "cloudflare.com", "CLOUD_DEVOPS", "CLOUD_SECURITY", "PUBLIC", "P1", "San Francisco, US", "Austin,London,Singapore,Remote", "ATS_GREENHOUSE", "cloudflare"),
            c("Datadog", "datadoghq.com", "CLOUD_DEVOPS", "OBSERVABILITY", "PUBLIC", "P1", "New York, US", "New York,Paris,Remote", "ATS_GREENHOUSE", "datadog"),
            c("Elastic", "elastic.co", "CLOUD_DEVOPS", "SEARCH_OBSERVABILITY", "PUBLIC", "P1", "Mountain View, US", "Bengaluru,Remote", null, null),
            c("MongoDB", "mongodb.com", "CLOUD_DEVOPS", "DATABASE", "PUBLIC", "P1", "New York, US", "Bengaluru,Gurugram,Dublin,Remote", "ATS_GREENHOUSE", "mongodb"),
            c("Redis", "redis.io", "CLOUD_DEVOPS", "DATABASE", "LATE_STAGE", "P1", "Mountain View, US", "Bengaluru,Remote", null, null),
            c("Confluent", "confluent.io", "CLOUD_DEVOPS", "STREAMING", "PUBLIC", "P1", "Mountain View, US", "Bengaluru,Remote", null, null),
            c("HashiCorp", "hashicorp.com", "CLOUD_DEVOPS", "INFRASTRUCTURE", "PUBLIC", "P1", "San Francisco, US", "Bengaluru,Remote", null, null),
            c("GitLab", "gitlab.com", "CLOUD_DEVOPS", "DEVOPS", "PUBLIC", "P1", "Remote", "Remote,Global", "ATS_GREENHOUSE", "gitlab"),
            c("GitHub", "github.com", "CLOUD_DEVOPS", "DEV_TOOLS", "GLOBAL_MNC", "P1", "San Francisco, US", "Hyderabad,Bengaluru,Remote", null, null),
            c("Docker", "docker.com", "CLOUD_DEVOPS", "CONTAINERS", "LATE_STAGE", "P1", "Palo Alto, US", "Remote,US,Europe", null, null),
            c("Canonical", "canonical.com", "CLOUD_DEVOPS", "LINUX_CLOUD", "GROWTH", "P2", "London, UK", "Remote,Global", null, null),
            c("Red Hat", "redhat.com", "CLOUD_DEVOPS", "ENTERPRISE_LINUX", "GLOBAL_MNC", "P1", "Raleigh, US", "Bengaluru,Pune,Remote", null, null),
            c("Grafana Labs", "grafana.com", "CLOUD_DEVOPS", "OBSERVABILITY", "LATE_STAGE", "P1", "Remote", "Remote,Global", "ATS_GREENHOUSE", "grafanalabs"),
            c("Figma", "figma.com", "CLOUD_DEVOPS", "DESIGN_DEVTOOLS", "LATE_STAGE", "P1", "San Francisco, US", "San Francisco,New York,London", "ATS_GREENHOUSE", "figma"),
            c("Linear", "linear.app", "CLOUD_DEVOPS", "DEV_TOOLS", "GROWTH", "P2", "San Francisco, US", "Remote,Global", "ATS_ASHBY", "linear"),
            c("Snyk", "snyk.io", "CLOUD_DEVOPS", "CYBERSECURITY", "LATE_STAGE", "P2", "Boston, US", "London,Boston,Remote", null, null),
            c("Palo Alto Networks", "paloaltonetworks.com", "CLOUD_DEVOPS", "CYBERSECURITY", "PUBLIC", "P1", "Santa Clara, US", "Bengaluru,Remote", null, null),
            c("Zscaler", "zscaler.com", "CLOUD_DEVOPS", "CYBERSECURITY", "PUBLIC", "P1", "San Jose, US", "Bengaluru,Hyderabad,Mohali", null, null),
            c("CrowdStrike", "crowdstrike.com", "CLOUD_DEVOPS", "CYBERSECURITY", "PUBLIC", "P1", "Austin, US", "Pune,Bengaluru,Remote", null, null),
            c("Okta", "okta.com", "CLOUD_DEVOPS", "IDENTITY_SECURITY", "PUBLIC", "P1", "San Francisco, US", "Bengaluru,Remote", null, null),
            c("Rubrik", "rubrik.com", "CLOUD_DEVOPS", "DATA_SECURITY", "PUBLIC", "P1", "Palo Alto, US", "Bengaluru,Pune", null, null),
            c("Akamai", "akamai.com", "CLOUD_DEVOPS", "CLOUD_SECURITY", "PUBLIC", "P1", "Cambridge, US", "Bengaluru,Chennai", null, null),
            c("F5", "f5.com", "CLOUD_DEVOPS", "APP_DELIVERY", "PUBLIC", "P1", "Seattle, US", "Hyderabad,Bengaluru", null, null),
            c("Vercel", "vercel.com", "CLOUD_DEVOPS", "DEV_INFRA", "LATE_STAGE", "P1", "San Francisco, US", "Remote,Global", "ATS_GREENHOUSE", "vercel"),
            c("Supabase", "supabase.com", "CLOUD_DEVOPS", "BACKEND_INFRA", "GROWTH", "P2", "Remote", "Remote,Global", "ATS_ASHBY", "supabase"),
            c("Sentry", "sentry.io", "CLOUD_DEVOPS", "APP_MONITORING", "LATE_STAGE", "P2", "San Francisco, US", "San Francisco,Toronto,Remote", null, null),
            c("JFrog", "jfrog.com", "CLOUD_DEVOPS", "DEVOPS", "PUBLIC", "P1", "Sunnyvale, US", "Bengaluru,Pune", null, null),
            c("Nutanix", "nutanix.com", "CLOUD_DEVOPS", "CLOUD_INFRA", "PUBLIC", "P1", "San Jose, US", "Bengaluru,Pune", null, null)
        );
    }

    private static List<SeedCompany> otherSectorCompanies() {
        return List.of(
            // Automotive
            c("Bosch", "bosch.com", "OTHER_GCC", "AUTOMOTIVE", "GLOBAL_MNC", "P1", "Stuttgart, DE", "Bengaluru,Coimbatore,Pune", null, null),
            c("Mercedes-Benz R&D India", "mercedes-benz.com", "OTHER_GCC", "AUTOMOTIVE", "GCC", "P1", "Bengaluru, IN", "Bengaluru,Pune", null, null),
            c("BMW", "bmw.com", "OTHER_GCC", "AUTOMOTIVE", "GLOBAL_MNC", "P1", "Munich, DE", "Chennai,Bengaluru", null, null),
            c("Continental", "continental.com", "OTHER_GCC", "AUTOMOTIVE", "GLOBAL_MNC", "P1", "Hanover, DE", "Bengaluru,Gurugram", null, null),
            c("Aptiv", "aptiv.com", "OTHER_GCC", "AUTOMOTIVE", "PUBLIC", "P1", "Dublin, IE", "Bengaluru,Pune", null, null),
            c("Ford", "ford.com", "OTHER_GCC", "AUTOMOTIVE", "PUBLIC", "P1", "Dearborn, US", "Chennai,Bengaluru", null, null),
            c("Toyota", "toyota.com", "OTHER_GCC", "AUTOMOTIVE", "PUBLIC", "P1", "Toyota City, JP", "Bengaluru", null, null),
            c("Renault", "renaultgroup.com", "OTHER_GCC", "AUTOMOTIVE", "PUBLIC", "P2", "Boulogne-Billancourt, FR", "Chennai", null, null),
            c("Hyundai", "hyundai.com", "OTHER_GCC", "AUTOMOTIVE", "PUBLIC", "P2", "Seoul, KR", "Hyderabad,Chennai", null, null),

            // Banking
            c("Citi", "citigroup.com", "OTHER_GCC", "BANKING_GCC", "PUBLIC", "P1", "New York, US", "Pune,Chennai,Mumbai,Bengaluru", null, null),
            c("HSBC", "hsbc.com", "OTHER_GCC", "BANKING_GCC", "PUBLIC", "P1", "London, UK", "Pune,Hyderabad,Bengaluru,Kolkata", null, null),
            c("Barclays", "barclays.com", "OTHER_GCC", "BANKING_GCC", "PUBLIC", "P1", "London, UK", "Pune,Chennai,Mumbai", null, null),
            c("Deutsche Bank", "db.com", "OTHER_GCC", "BANKING_GCC", "PUBLIC", "P1", "Frankfurt, DE", "Pune,Bengaluru,Mumbai", null, null),
            c("UBS", "ubs.com", "OTHER_GCC", "BANKING_GCC", "PUBLIC", "P1", "Zurich, CH", "Pune,Hyderabad,Mumbai", null, null),
            c("Wells Fargo", "wellsfargo.com", "OTHER_GCC", "BANKING_GCC", "PUBLIC", "P1", "San Francisco, US", "Bengaluru,Hyderabad,Chennai", null, null),
            c("BNP Paribas", "bnpparibas.com", "OTHER_GCC", "BANKING_GCC", "PUBLIC", "P1", "Paris, FR", "Mumbai,Chennai,Bengaluru", null, null),
            c("American Express", "americanexpress.com", "OTHER_GCC", "FINANCE_GCC", "PUBLIC", "P1", "New York, US", "Gurugram,Bengaluru", null, null),

            // Healthcare
            c("Optum", "optum.com", "OTHER_GCC", "HEALTHCARE_GCC", "PUBLIC", "P1", "Eden Prairie, US", "Hyderabad,Gurugram,Noida", null, null),
            c("UnitedHealth Group", "unitedhealthgroup.com", "OTHER_GCC", "HEALTHCARE_GCC", "PUBLIC", "P1", "Minnetonka, US", "Hyderabad,Gurugram,Bengaluru", null, null),
            c("Philips", "philips.com", "OTHER_GCC", "HEALTHCARE_GCC", "PUBLIC", "P1", "Amsterdam, NL", "Bengaluru,Pune,Chennai", null, null),
            c("Siemens Healthineers", "siemens-healthineers.com", "OTHER_GCC", "HEALTHCARE_GCC", "PUBLIC", "P1", "Erlangen, DE", "Bengaluru", null, null),
            c("GE HealthCare", "gehealthcare.com", "OTHER_GCC", "HEALTHCARE_GCC", "PUBLIC", "P1", "Chicago, US", "Bengaluru", null, null),
            c("Roche", "roche.com", "OTHER_GCC", "HEALTHCARE_GCC", "PUBLIC", "P1", "Basel, CH", "Pune,Hyderabad,Mumbai", null, null),

            // Semiconductors
            c("AMD", "amd.com", "OTHER_GCC", "SEMICONDUCTOR", "PUBLIC", "P1", "Santa Clara, US", "Bengaluru,Hyderabad", null, null),
            c("ARM", "arm.com", "OTHER_GCC", "SEMICONDUCTOR", "PUBLIC", "P1", "Cambridge, UK", "Bengaluru,Noida", null, null),
            c("Micron", "micron.com", "OTHER_GCC", "SEMICONDUCTOR", "PUBLIC", "P1", "Boise, US", "Hyderabad,Bengaluru", null, null),
            c("Texas Instruments", "ti.com", "OTHER_GCC", "SEMICONDUCTOR", "PUBLIC", "P1", "Dallas, US", "Bengaluru", null, null),
            c("Applied Materials", "appliedmaterials.com", "OTHER_GCC", "SEMICONDUCTOR", "PUBLIC", "P1", "Santa Clara, US", "Bengaluru,Chennai", null, null),
            c("Cadence", "cadence.com", "OTHER_GCC", "SEMICONDUCTOR", "PUBLIC", "P1", "San Jose, US", "Noida,Bengaluru,Pune", null, null),
            c("Synopsys", "synopsys.com", "OTHER_GCC", "SEMICONDUCTOR", "PUBLIC", "P1", "Sunnyvale, US", "Bengaluru,Hyderabad,Noida", null, null),
            c("MediaTek", "mediatek.com", "OTHER_GCC", "SEMICONDUCTOR", "PUBLIC", "P1", "Hsinchu, TW", "Bengaluru,Noida", null, null),

            // Retail
            c("Target India", "target.com", "OTHER_GCC", "RETAIL_GCC", "GCC", "P2", "Bengaluru, IN", "Bengaluru", null, null),
            c("Tesco", "tesco.com", "OTHER_GCC", "RETAIL_GCC", "PUBLIC", "P1", "Welwyn Garden City, UK", "Bengaluru", null, null),
            c("Lowe's", "lowes.com", "OTHER_GCC", "RETAIL_GCC", "PUBLIC", "P1", "Mooresville, US", "Bengaluru", null, null),
            c("IKEA", "ikea.com", "OTHER_GCC", "RETAIL_GCC", "GLOBAL_MNC", "P2", "Delft, NL", "Bengaluru", null, null),
            c("Tesco Technology", "tescotech.com", "OTHER_GCC", "RETAIL_GCC", "GCC", "P2", "Bengaluru, IN", "Bengaluru", null, null),

            // Telecom
            c("Ericsson", "ericsson.com", "OTHER_GCC", "TELECOM", "PUBLIC", "P1", "Stockholm, SE", "Bengaluru,Gurugram,Noida,Chennai", null, null),
            c("Nokia", "nokia.com", "OTHER_GCC", "TELECOM", "PUBLIC", "P1", "Espoo, FI", "Bengaluru,Chennai,Noida", null, null),
            c("Verizon", "verizon.com", "OTHER_GCC", "TELECOM", "PUBLIC", "P1", "New York, US", "Hyderabad,Chennai,Bengaluru", null, null),
            c("Vodafone", "vodafone.com", "OTHER_GCC", "TELECOM", "PUBLIC", "P1", "Newbury, UK", "Pune,Ahmedabad,Bengaluru", null, null),

            // Analytics
            c("NielsenIQ", "nielseniq.com", "OTHER_GCC", "ANALYTICS", "LATE_STAGE", "P2", "Chicago, US", "Chennai,Bengaluru,Pune", null, null),
            c("EXL", "exlservice.com", "OTHER_GCC", "ANALYTICS", "PUBLIC", "P2", "New York, US", "Noida,Gurugram,Bengaluru,Pune", null, null),
            c("Genpact", "genpact.com", "OTHER_GCC", "ANALYTICS", "PUBLIC", "P2", "New York, US", "Gurugram,Hyderabad,Bengaluru,Noida", null, null),
            c("Mu Sigma", "mu-sigma.com", "OTHER_GCC", "ANALYTICS", "LATE_STAGE", "P2", "Bengaluru, IN", "Bengaluru", null, null),

            // Gaming
            c("Ubisoft", "ubisoft.com", "OTHER_GCC", "GAMING", "PUBLIC", "P2", "Saint-Mande, FR", "Pune,Mumbai", null, null),
            c("Electronic Arts", "ea.com", "OTHER_GCC", "GAMING", "PUBLIC", "P1", "Redwood City, US", "Hyderabad", null, null),
            c("Rockstar Games", "rockstargames.com", "OTHER_GCC", "GAMING", "PUBLIC", "P2", "New York, US", "Bengaluru", null, null),
            c("Zynga", "zynga.com", "OTHER_GCC", "GAMING", "PUBLIC", "P2", "San Mateo, US", "Bengaluru", null, null),
            c("PlaySimple", "playsimple.in", "OTHER_GCC", "GAMING", "GROWTH", "P2", "Bengaluru, IN", "Bengaluru", null, null)
        );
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
