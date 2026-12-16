package com.nexjob.job.service;

import com.nexjob.job.entity.Job;
import com.nexjob.job.entity.JobRequirement;
import com.nexjob.job.entity.JobSkill;
import com.nexjob.job.repository.JobRepository;
import com.nexjob.job.repository.JobRequirementRepository;
import com.nexjob.job.repository.JobSkillRepository;
import com.nexjob.source.entity.Company;
import com.nexjob.source.repository.CompanyRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;

@Component
@Order(20)
public class OffCampusProgramSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(OffCampusProgramSeeder.class);

    private final CompanyRepository companyRepository;
    private final JobRepository jobRepository;
    private final JobSkillRepository jobSkillRepository;
    private final JobRequirementRepository jobRequirementRepository;

    public OffCampusProgramSeeder(
            CompanyRepository companyRepository,
            JobRepository jobRepository,
            JobSkillRepository jobSkillRepository,
            JobRequirementRepository jobRequirementRepository) {
        this.companyRepository = companyRepository;
        this.jobRepository = jobRepository;
        this.jobSkillRepository = jobSkillRepository;
        this.jobRequirementRepository = jobRequirementRepository;
    }

    private record BoardSeed(String name, String slug, String domain, String url, String cities) {}

    private record ProgramSeed(
            String companyName,
            String companySlug,
            String domain,
            String title,
            String hiringTrack,
            String employmentType,
            String programStatus,
            String tentativeWindow,
            String location,
            String experienceLabel,
            String salaryLabel,
            String applyUrl,
            List<String> skills,
            String description
    ) {}

    @Override
    @Transactional
    public void run(String... args) {
        List<BoardSeed> boards = List.of(
                new BoardSeed("JobLeLo", "joblelo", "joblelo.online", "https://www.joblelo.online/", "India"),
                new BoardSeed("CareersAt.Tech", "careersat-tech", "careersat.tech", "https://careersat.tech/", "India,Remote"),
                new BoardSeed("Samanyastra", "samanyastra", "samanyastra.com", "https://samanyastra.com/external-careers", "India"),
                new BoardSeed("ORBNET", "orbnet", "orbnet.in", "https://www.orbnet.in/", "India"),
                new BoardSeed("Vage", "vage", "vage.in", "https://vage.in/", "India,UAE"),
                new BoardSeed("HireStraight", "hirestraight", "hirestraight.com", "https://hirestraight.com/", "India,Global"),
                new BoardSeed("Nityaved", "nityaved", "nityaved.com", "https://www.nityaved.com/", "India,Remote"),
                new BoardSeed("Jobiruka", "jobiruka", "jobiruka.com", "https://jobiruka.com/", "India"),
                new BoardSeed("GullyHire", "gullyhire", "gullyhire.in", "https://gullyhire.in/companies", "India")
        );

        int boardsAdded = 0;
        for (BoardSeed b : boards) {
            if (companyRepository.findBySlug(b.slug()).isEmpty()) {
                Company c = new Company();
                c.setName(b.name());
                c.setSlug(b.slug());
                c.setWebsiteUrl(b.url());
                c.setCareersUrl(b.url());
                c.setLogoUrl("https://www.google.com/s2/favicons?domain=" + b.domain() + "&sz=128");
                c.setIndustry("JOB_BOARD");
                c.setCategory("INDIAN_STARTUP");
                c.setCompanyType("JOB_BOARD");
                c.setCompanyStage("GROWTH");
                c.setPriority("P1");
                c.setHeadquarters("India");
                c.setHiringCities(b.cities());
                c.setHiringCountries("India");
                companyRepository.save(c);
                boardsAdded++;
            }
        }

        List<ProgramSeed> programs = List.of(
                // Tier 1 IT Mass-Hiring
                p("TCS", "tcs", "tcs.com", "TCS NQT — All India Hiring (Ninja, Digital, Prime)", "OFF_CAMPUS", "FULL_TIME", "NOT_STARTED", "Tentative: Mar–Apr (Prev: Mar 2026)", "Pan-India", "Fresher (0–1 years)", "3.36 – 9.0 LPA", "https://www.tcs.com/careers/india/tcs-all-india-nqt-hiring", List.of("Java", "Python", "SQL", "C++"), "Major national off-campus hiring program for Ninja, Digital, and Prime tracks via TCS NextStep. Covers aptitude, reasoning, coding, and technical interviews."),
                p("TCS", "tcs", "tcs.com", "TCS CodeVita — Global Coding Competition", "HACKATHON", "FULL_TIME", "LIVE", "Open / Season 14 Active", "Pan-India / Global", "Fresher / Students", "Not mentioned", "https://www.tcscodevita.com/", List.of("C++", "Java", "Python", "DSA"), "International competitive programming competition on TCS entry-level careers offering cash prizes and potential employment opportunities."),
                p("TCS", "tcs", "tcs.com", "TCS HackQuest — Cybersecurity Hiring Challenge", "HACKATHON", "FULL_TIME", "NOT_STARTED", "Tentative: Jan–Feb (Prev: Jan 2026)", "Pan-India", "Fresher / Students", "Not mentioned", "https://www.tcs.com/careers/india/entry-level", List.of("Linux", "Security", "Python"), "Cybersecurity capture-the-flag and vulnerability assessment competition leading to cybersecurity recruitment opportunities at TCS."),
                p("Infosys", "infosys", "infosys.com", "Infosys HackWithInfy — Specialist Programmer & DSE", "HACKATHON", "FULL_TIME", "NOT_STARTED", "Tentative: Apr–Jun (Prev: May 2026)", "Pan-India", "Fresher / Final Year", "5.0 – 9.5 LPA", "https://www.infosys.com/careers/hackwithinfy.html", List.of("Java", "Python", "C++", "DSA"), "National coding competition for engineering students focusing on DSA, problem-solving, and emerging tech. Top performers receive PPI opportunities for Specialist Programmer and internship tracks."),
                p("Infosys", "infosys", "infosys.com", "Infosys InfyTQ & Systems Engineer Early Careers", "OFF_CAMPUS", "FULL_TIME", "LIVE", "Rolling / Early Careers Open", "Pan-India", "Fresher (0–1 years)", "Not mentioned", "https://www.infosys.com/careers/", List.of("Java", "Python", "SQL"), "Off-campus engineering graduate hiring track for Systems Engineer and Specialist Programmer roles via InfyTQ certification and assessments."),
                p("Wipro", "wipro", "wipro.com", "Wipro Elite / Early Careers — Project Engineer", "OFF_CAMPUS", "FULL_TIME", "LIVE", "Rolling / Early Careers Open", "Pan-India", "Fresher (0–1 years)", "Not mentioned", "https://careers.wipro.com/", List.of("Java", "Python", "SQL", "Git"), "Engineering graduate off-campus recruitment for Project Engineer and entry-level software roles with aptitude, coding, and technical interviews."),
                p("HCLTech", "hcltech", "hcltech.com", "HCLTech Graduate Engineer Trainee (GET)", "OFF_CAMPUS", "FULL_TIME", "LIVE", "Rolling / Campus & Off-Campus Open", "Noida, Chennai, Bengaluru, Hyderabad", "Fresher (0–1 years)", "Not mentioned", "https://www.hcltech.com/careers", List.of("Java", "Cloud", "Linux", "SQL"), "High-priority Graduate Engineer Trainee off-campus program across software engineering, cloud, and infrastructure roles."),
                p("Cognizant", "cognizant", "cognizant.com", "Cognizant GenC & GenC Next Fresher Hiring", "OFF_CAMPUS", "FULL_TIME", "LIVE", "Rolling / GenC Portal Open", "Chennai, Bengaluru, Hyderabad, Pune", "Fresher (0–1 years)", "4.0 – 6.75 LPA", "https://careers.cognizant.com/", List.of("Java", "Python", "SQL", "REST"), "Specialized fresher hiring tracks (GenC, GenC Elevate, GenC Next) for programmer analyst and software engineer roles."),
                p("Cognizant", "cognizant", "cognizant.com", "Cognizant Technoverse Innovation Challenge", "HACKATHON", "FULL_TIME", "NOT_STARTED", "Tentative: Aug–Sep (Prev: Aug 2026)", "Pan-India", "Fresher / Students", "Not mentioned", "https://careers.cognizant.com/", List.of("AI", "Cloud", "Python", "Java"), "Cognizant technology competition offering prizes and potential recruitment exposure for engineering graduates."),
                p("Accenture", "accenture", "accenture.com", "Accenture ASE & Advanced ASE Graduate Hiring", "OFF_CAMPUS", "FULL_TIME", "LIVE", "Rolling / Graduate Careers Open", "Bengaluru, Hyderabad, Pune, Chennai, Gurugram", "Fresher (0–1 years)", "4.5 – 6.5 LPA", "https://www.accenture.com/in-en/careers", List.of("Java", "Python", "Cloud", "SQL"), "Associate Software Engineer (ASE) and Advanced ASE off-campus graduate recruitment program."),
                p("Accenture", "accenture", "accenture.com", "Accenture Innovation Challenge", "HACKATHON", "FULL_TIME", "NOT_STARTED", "Tentative: Aug–Oct (Prev: Sep 2026)", "Pan-India", "Students / Freshers", "Not mentioned", "https://www.accenture.com/in-en/careers", List.of("Python", "React", "Cloud", "LLM"), "Technology and innovation competition where top teams can earn pre-placement interview opportunities."),

                // Tier 2 Graduate Programs
                p("Capgemini", "capgemini", "capgemini.com", "Capgemini Exceller — Graduate Engineering Hiring", "OFF_CAMPUS", "FULL_TIME", "LIVE", "Rolling / Exceller Portal Open", "Bengaluru, Pune, Mumbai, Hyderabad", "Fresher (0–1 years)", "4.0 – 7.5 LPA", "https://www.capgemini.com/careers/", List.of("Java", "Python", "SQL", "Cloud"), "Capgemini Exceller off-campus graduate engineering recruitment program."),
                p("LTIMindtree", "ltimindtree", "ltimindtree.com", "LTIMindtree EDGE — Graduate Engineer Hiring", "OFF_CAMPUS", "FULL_TIME", "LIVE", "Rolling / Early Careers Open", "Mumbai, Pune, Bengaluru, Chennai", "Fresher (0–1 years)", "Not mentioned", "https://www.ltimindtree.com/careers/", List.of("Java", "Spring Boot", "React", "SQL"), "LTIMindtree EDGE early-careers graduate engineering recruitment track."),
                p("Tech Mahindra", "tech-mahindra", "techmahindra.com", "Tech Mahindra Associate Software Engineer", "OFF_CAMPUS", "FULL_TIME", "LIVE", "Rolling / Careers Portal Open", "Pune, Hyderabad, Bengaluru, Noida", "Fresher (0–1 years)", "Not mentioned", "https://www.techmahindra.com/careers/", List.of("Java", "Python", "SQL"), "Entry-level Associate Software Engineer off-campus hiring program."),
                p("Hexaware", "hexaware", "hexaware.com", "Hexaware GET / Premier Graduate Hiring", "OFF_CAMPUS", "FULL_TIME", "LIVE", "Rolling / GET Portal Open", "Mumbai, Chennai, Pune, Noida", "Fresher (0–1 years)", "Not mentioned", "https://hexaware.com/careers/", List.of("Java", "Python", ".NET", "SQL"), "Graduate Engineer Trainee off-campus recruitment track."),
                p("Persistent Systems", "persistent-systems", "persistent.com", "Persistent Systems Graduate Engineer Trainee", "OFF_CAMPUS", "FULL_TIME", "LIVE", "Rolling / Careers Portal Open", "Pune, Nagpur, Hyderabad, Bengaluru", "Fresher (0–1 years)", "Not mentioned", "https://www.persistent.com/careers/", List.of("Java", "Python", "React", "AWS"), "Graduate Engineer Trainee off-campus hiring for product engineering teams."),
                p("Mphasis", "mphasis", "mphasis.com", "Mphasis Graduate & Fresher Engineering Hiring", "OFF_CAMPUS", "FULL_TIME", "LIVE", "Rolling / Careers Portal Open", "Bengaluru, Pune, Chennai, Mumbai", "Fresher (0–1 years)", "Not mentioned", "https://careers.mphasis.com/", List.of("Java", "SQL", "Cloud"), "Off-campus associate software engineer and fresher hiring track."),
                p("IBM", "ibm", "ibm.com", "IBM Associate Systems Engineer / Developer", "OFF_CAMPUS", "FULL_TIME", "LIVE", "Rolling / Entry-Level Open", "Bengaluru, Hyderabad, Pune, Chennai", "Fresher (0–1 years)", "Not mentioned", "https://www.ibm.com/careers/", List.of("Java", "Python", "Kubernetes", "Cloud"), "IBM entry-level Associate Developer and Systems Engineer off-campus hiring."),
                p("DXC Technology", "dxc-technology", "dxc.com", "DXC Technology Associate Professional Graduate", "OFF_CAMPUS", "FULL_TIME", "LIVE", "Rolling / Careers Portal Open", "Bengaluru, Chennai, Noida, Hyderabad", "Fresher (0–1 years)", "Not mentioned", "https://careers.dxc.com/", List.of("Java", "Linux", "SQL"), "DXC Associate Professional off-campus graduate hiring program."),
                p("Deloitte", "deloitte", "deloitte.com", "Deloitte NLA — Analyst & Graduate Hiring", "OFF_CAMPUS", "FULL_TIME", "NOT_STARTED", "Tentative: Jan–Feb (Prev: Feb 2026)", "Hyderabad, Bengaluru, Mumbai, Gurugram", "Fresher (0–1 years)", "Not mentioned", "https://www.deloitte.com/global/en/careers.html", List.of("Python", "SQL", "Java", "AWS"), "Deloitte National Level Assessment (NLA) for Analyst and engineering graduates."),
                p("UST", "ust", "ust.com", "UST Graduate Engineer & Associate Hiring", "OFF_CAMPUS", "FULL_TIME", "LIVE", "Rolling / Careers Portal Open", "Thiruvananthapuram, Bengaluru, Kochi, Hyderabad", "Fresher (0–1 years)", "Not mentioned", "https://www.ust.com/en/careers", List.of("Java", "Python", "React", "SQL"), "UST early-career graduate engineer off-campus hiring program."),

                // Product Company Competitions & Hackathons
                p("Amazon", "amazon", "amazon.com", "HackOn with Amazon — SDE & Internship PPIs", "HACKATHON", "FULL_TIME", "NOT_STARTED", "Tentative: May–Jun (Prev: Jun 2026)", "Bengaluru, Hyderabad, Chennai, Gurugram", "Fresher / Students", "Not mentioned", "https://www.amazon.jobs/en/teams/university-roles", List.of("Java", "C++", "Python", "AWS"), "Amazon national coding and technology challenge offering pre-placement interviews (PPIs) for SDE-1 and internship roles."),
                p("Flipkart", "flipkart", "flipkart.com", "Flipkart GRiD — Engineering & InfoSec Challenge", "HACKATHON", "INTERNSHIP", "NOT_STARTED", "Tentative: Jul–Aug (Prev: Jul 2026)", "Bengaluru, IN", "Students / Freshers", "Not mentioned", "https://www.flipkartcareers.com/", List.of("Java", "Python", "React", "Distributed Systems"), "National-level engineering & information security hackathon leading to internships and PPOs at Flipkart."),
                p("Google", "google", "google.com", "Google Student & Early Career Programs (STEP / New Grad)", "OFF_CAMPUS", "INTERNSHIP", "LIVE", "Rolling / Student Careers Open", "Bengaluru, Hyderabad, Pune", "Students / Freshers", "Not mentioned", "https://buildyourfuture.withgoogle.com/", List.of("C++", "Python", "Java", "Go"), "Google Build Your Future student internships, STEP, and university graduate software engineering opportunities."),
                p("Walmart Global Tech", "walmart-global-tech", "walmart.com", "Walmart Early Careers & CodeHers", "HACKATHON", "FULL_TIME", "NOT_STARTED", "Tentative: Mar–Apr (Prev: Mar 2026)", "Bengaluru, Chennai", "Fresher / Students", "Not mentioned", "https://tech.walmart.com/", List.of("Java", "Spring Boot", "React", "Kafka"), "Walmart Global Tech early-career hiring and CodeHers women-focused coding challenge offering PPIs."),
                p("Goldman Sachs", "goldman-sachs", "goldmansachs.com", "Goldman Sachs India Hackathon — Engineering PPIs", "HACKATHON", "INTERNSHIP", "NOT_STARTED", "Tentative: Feb–Mar (Prev: Feb 2026)", "Bengaluru, Hyderabad", "Students / Freshers", "Not mentioned", "https://www.goldmansachs.com/careers/students/", List.of("Java", "C++", "Python", "SQL"), "Financial technology and software engineering competition offering interview opportunities for internships and analyst roles."),
                p("JPMorgan Chase", "jpmorgan-chase", "jpmorganchase.com", "JPMorgan Chase Code for Good — Tech Recruitment", "HACKATHON", "INTERNSHIP", "NOT_STARTED", "Tentative: Mar–May (Prev: Apr 2026)", "Bengaluru, Hyderabad, Mumbai", "Students / Freshers", "Not mentioned", "https://www.jpmorganchase.com/careers/students", List.of("Java", "Python", "React", "SQL"), "Team hackathon solving real-world nonprofit challenges; top performers progress directly to internship and full-time software engineering offers."),
                p("Adobe", "adobe", "adobe.com", "Adobe University Hackathon & Student Careers", "HACKATHON", "INTERNSHIP", "NOT_STARTED", "Tentative: Aug–Sep (Prev: Aug 2026)", "Noida, Bengaluru", "Students / Freshers", "Not mentioned", "https://careers.adobe.com/", List.of("C++", "Python", "React", "TypeScript"), "Adobe India university hackathon focusing on product engineering and AI, offering PPIs for internships and MTS roles."),
                p("Cisco", "cisco", "cisco.com", "Cisco — Code with Cisco & Ideathon", "HACKATHON", "INTERNSHIP", "NOT_STARTED", "Tentative: Feb–Apr (Prev: Mar 2026)", "Bengaluru, Chennai", "Students / Freshers", "Not mentioned", "https://careers.cisco.com/code-with-cisco", List.of("Python", "C++", "Linux", "Networking"), "Cisco coding and innovation challenges offering six-month internships and potential full-time offers."),
                p("Razorpay", "razorpay", "razorpay.com", "Razorpay AI Buildathon — Direct AI Internship", "HACKATHON", "INTERNSHIP", "NOT_STARTED", "Tentative: Apr–May (Prev: Apr 2026)", "Bengaluru, IN", "Students / Freshers", "₹75,000 / month", "https://razorpay.com/buildathon/", List.of("Python", "LLM", "RAG", "FastAPI", "React"), "Build a real AI product across agentic commerce, risk, or finance automation. Offers ₹75,000/month 6- or 12-month in-person Bengaluru internships."),
                p("Honeywell", "honeywell", "honeywell.com", "Honeywell Technologies Campus Connect", "HACKATHON", "INTERNSHIP", "NOT_STARTED", "Tentative: Sep–Oct (Prev: Sep 2026)", "Bengaluru, Hyderabad, Madurai", "Fresher / Students", "Not mentioned", "https://honeywelltechnologiescampusconnect.mycareernet.co/", List.of("Java", "Python", "Embedded C", "Cloud"), "Technical MCQs, coding, and hackathon leading to a six-month paid winter internship and potential FTE conversion."),
                p("Larsen & Toubro", "larsen-toubro", "larsentoubro.com", "L&T CreaTech — Engineering Innovation Challenge", "HACKATHON", "FULL_TIME", "NOT_STARTED", "Tentative: Oct–Nov (Prev: Oct 2026)", "Mumbai, Bengaluru, Chennai", "Students / Freshers", "Not mentioned", "https://www.larsentoubro.com/corporate/careers/", List.of("Python", "Embedded C", "MATLAB", "Cloud"), "Real-world engineering and industrial technology challenge leading to PPI opportunities."),
                p("Myntra", "myntra", "myntra.com", "Myntra HackerRamp: WeForShe", "HACKATHON", "INTERNSHIP", "NOT_STARTED", "Tentative: Jul–Aug (Prev: Jul 2026)", "Bengaluru, IN", "Students / Freshers", "Not mentioned", "https://www.myntra.com/", List.of("React", "Python", "Java", "LLM"), "Women-focused engineering hackathon offering PPIs for software engineering internships and full-time roles."),
                p("Meesho", "meesho", "meesho.com", "Meesho ScriptedBy — Engineering Challenge", "HACKATHON", "INTERNSHIP", "NOT_STARTED", "Tentative: Aug–Sep (Prev: Aug 2026)", "Bengaluru, IN", "Students / Freshers", "Not mentioned", "https://www.meesho.io/jobs", List.of("Java", "Go", "React", "Kafka"), "Women-focused e-commerce engineering challenge offering internship and PPI opportunities."),
                p("American Express", "american-express", "americanexpress.com", "American Express Campus Challenge / CodeStreet", "HACKATHON", "INTERNSHIP", "NOT_STARTED", "Tentative: May–Jun (Prev: May 2026)", "Gurugram, Bengaluru", "Students / Freshers", "Not mentioned", "https://www.americanexpress.com/en-us/careers/", List.of("Java", "Python", "React", "SQL"), "Fintech and data engineering campus challenge with potential PPI opportunities."),
                p("HSBC", "hsbc", "hsbc.com", "HSBC Technology India Hackathon", "HACKATHON", "INTERNSHIP", "NOT_STARTED", "Tentative: Jul–Aug (Prev: Jul 2026)", "Pune, Hyderabad, Bengaluru", "Students / Freshers", "Not mentioned", "https://www.hsbc.com/careers", List.of("Java", "Python", "Cloud", "React"), "Banking technology hackathon offering PPI / PPO opportunities in eligible editions."),
                p("Juspay", "juspay", "juspay.in", "Juspay Hiring Challenge — Functional & Systems", "HACKATHON", "FULL_TIME", "LIVE", "Rolling / Hiring Challenge Open", "Bengaluru, IN", "Fresher (0–2 years)", "21 – 27 LPA", "https://juspay.in/careers", List.of("Rust", "Go", "Java", "PostgreSQL"), "Intense systems and functional programming hiring challenge for PPO and full-time backend roles."),
                p("Virtusa", "virtusa", "virtusa.com", "Virtusa Jatayu — NeuralHack & Coding", "HACKATHON", "FULL_TIME", "NOT_STARTED", "Tentative: Aug–Oct (Prev: Sep 2026)", "Hyderabad, Chennai, Pune", "Students / Freshers", "Not mentioned", "https://www.virtusa.com/careers", List.of("Java", "Python", "Cloud", "SQL"), "National coding and engineering challenge offering direct job opportunities."),
                p("Microsoft", "microsoft", "microsoft.com", "Microsoft Imagine Cup & University Hiring", "HACKATHON", "INTERNSHIP", "LIVE", "Open / Student Careers Active", "Hyderabad, Bengaluru, Noida", "Students / Freshers", "Not mentioned", "https://careers.microsoft.com/v2/global/en/students", List.of("C#", ".NET", "Python", "Azure", "LLM"), "Global student technology competition and university SWE internship / new-grad hiring tracks."),
                p("Uber", "uber", "uber.com", "Uber HackTag & She++ University Hiring", "HACKATHON", "INTERNSHIP", "NOT_STARTED", "Tentative: Feb–Mar (Prev: Feb 2026)", "Bengaluru, Hyderabad", "Students / Freshers", "Not mentioned", "https://www.uber.com/us/en/careers/teams/university/", List.of("Go", "Java", "Python", "Distributed Systems"), "Uber national coding hackathon and university engineering internship pipeline.")
        );

        int added = 0;
        int updated = 0;
        Instant now = Instant.now();
        for (ProgramSeed ps : programs) {
            String key = sha256("program::" + ps.companySlug() + "::" + ps.title().toLowerCase(Locale.ROOT));
            Job existing = jobRepository.findByCanonicalKey(key).orElse(null);
            if (existing != null) {
                existing.setProgramStatus(ps.programStatus());
                existing.setTentativeWindow(ps.tentativeWindow());
                existing.setApplyUrl(ps.applyUrl());
                jobRepository.save(existing);
                updated++;
                continue;
            }
            Company company = companyRepository.findBySlug(ps.companySlug()).orElse(null);

            Job job = new Job();
            job.setCompany(company);
            job.setCompanyName(ps.companyName());
            job.setCanonicalKey(key);
            job.setContentHash(key);
            job.setTitle(ps.title());
            job.setNormalizedTitle(ps.title().toLowerCase(Locale.ROOT));
            job.setLocation(ps.location());
            job.setNormalizedCity("india");
            job.setWorkArrangement("ON_SITE");
            job.setEmploymentType(ps.employmentType());
            job.setSeniorityLevel("ENTRY_LEVEL");
            job.setExperienceLabel(ps.experienceLabel());
            job.setSalaryLabel(ps.salaryLabel());
            job.setDescriptionClean(ps.description());
            job.setApplyUrl(ps.applyUrl());
            job.setListingStatus("ACTIVE");
            job.setEnrichmentSource("DETERMINISTIC");
            job.setHiringTrack(ps.hiringTrack());
            job.setProgramStatus(ps.programStatus());
            job.setTentativeWindow(ps.tentativeWindow());
            job.setFirstSeenAt(now);
            job.setLastSeenAt(now);
            job.setPublishedAt(now);
            Job saved = jobRepository.save(job);

            for (String skill : ps.skills()) {
                JobSkill js = new JobSkill();
                js.setJob(saved);
                js.setSkillName(skill);
                js.setNormalizedSkill(skill.toLowerCase(Locale.ROOT));
                js.setRequired(true);
                jobSkillRepository.save(js);
            }

            JobRequirement jr = new JobRequirement();
            jr.setJob(saved);
            jr.setRequirementType("ELIGIBILITY");
            jr.setRequirementText("Track: " + ps.hiringTrack().replace("_", " ") + " · " + ps.experienceLabel() + " · " + ps.tentativeWindow());
            jobRequirementRepository.save(jr);

            added++;
        }

        if (boardsAdded > 0 || added > 0 || updated > 0) {
            log.info("Registered {} fresher job boards, {} new and {} updated off-campus/hackathon programs.",
                    boardsAdded, added, updated);
        }
    }

    private static ProgramSeed p(
            String companyName, String companySlug, String domain, String title,
            String hiringTrack, String employmentType, String programStatus, String tentativeWindow,
            String location, String exp, String salary, String url, List<String> skills, String desc) {
        return new ProgramSeed(companyName, companySlug, domain, title, hiringTrack, employmentType, programStatus, tentativeWindow, location, exp, salary, url, skills, desc);
    }

    private static String sha256(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(md.digest(input.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
