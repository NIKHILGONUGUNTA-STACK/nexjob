import { useMemo, useState } from "react";
import { BrowserRouter, Routes, Route } from "react-router-dom";
import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { LayoutGrid, List, SearchX } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Badge } from "@/components/ui/badge";
import { Navbar } from "@/components/common/Navbar";
import { AuthGuard } from "@/components/common/AuthGuard";
import { EmptyState } from "@/components/common/EmptyState";
import { JobSearchBand } from "@/components/jobs/JobSearchBand";
import { FeedFilterSidebar, type FilterState } from "@/components/jobs/FeedFilterSidebar";
import { JobFeedCard, type JobCardItem } from "@/components/jobs/JobFeedCard";
import { LoginPage } from "@/routes/LoginPage";
import { RegisterPage } from "@/routes/RegisterPage";
import { ProfilePage } from "@/routes/ProfilePage";

const queryClient = new QueryClient();

const PREVIEW_JOBS: JobCardItem[] = [
  {
    id: "preview-1",
    companyName: "Stripe",
    title: "Backend Software Engineer (Java 21)",
    description:
      "Build resilient payment ledger services and distributed APIs serving millions of global businesses.",
    location: "Remote · Global",
    workArrangement: "REMOTE",
    employmentType: "FULL_TIME",
    seniorityLevel: "MID_LEVEL",
    compensationLabel: "$145k – $185k/yr",
    postedAgo: "2h ago",
    matchScore: 91,
    eligibilityStatus: "ELIGIBLE",
  },
  {
    id: "preview-2",
    companyName: "Razorpay",
    title: "Software Engineering Intern (2026)",
    description:
      "Work alongside platform engineers on high-throughput checkout APIs, observability, and React dashboards.",
    location: "Bengaluru · Hybrid",
    workArrangement: "HYBRID",
    employmentType: "INTERNSHIP",
    seniorityLevel: "ENTRY_LEVEL",
    compensationLabel: "₹65k/mo stipend",
    postedAgo: "4h ago",
    matchScore: 88,
    eligibilityStatus: "ELIGIBLE",
  },
  {
    id: "preview-3",
    companyName: "Linear",
    title: "Senior Fullstack Engineer",
    description:
      "Craft ultra-fast, keyboard-first product experiences with TypeScript, React, and real-time sync engines.",
    location: "Remote",
    workArrangement: "REMOTE",
    employmentType: "FULL_TIME",
    seniorityLevel: "SENIOR",
    compensationLabel: "$170k – $210k/yr",
    postedAgo: "1d ago",
  },
  {
    id: "preview-4",
    companyName: "Google",
    title: "Associate Cloud Engineer",
    description:
      "Design scalable cloud-native infrastructure, Kubernetes workloads, and automated CI/CD pipelines.",
    location: "Hyderabad · On-site",
    workArrangement: "ON_SITE",
    employmentType: "FULL_TIME",
    seniorityLevel: "ENTRY_LEVEL",
    compensationLabel: "₹18L – ₹24L/yr",
    postedAgo: "1d ago",
    matchScore: 84,
  },
  {
    id: "preview-5",
    companyName: "Figma",
    title: "AI Systems Engineer",
    description:
      "Build structured extraction pipelines, vector retrieval, and human-in-the-loop creative assistants.",
    location: "San Francisco · Hybrid",
    workArrangement: "HYBRID",
    employmentType: "FULL_TIME",
    seniorityLevel: "MID_LEVEL",
    compensationLabel: "$160k – $200k/yr",
    postedAgo: "2d ago",
  },
  {
    id: "preview-6",
    companyName: "Postman",
    title: "Frontend Platform Engineer (React)",
    description:
      "Architect accessible design system primitives and high-density developer workspace components.",
    location: "Bengaluru · Remote",
    workArrangement: "REMOTE",
    employmentType: "CONTRACT",
    seniorityLevel: "MID_LEVEL",
    compensationLabel: "$65 – $85/hr",
    postedAgo: "3d ago",
  },
];

function MarketplaceHomePage() {
  const [query, setQuery] = useState("");
  const [location, setLocation] = useState("");
  const [sortBy, setSortBy] = useState("latest");
  const [layout, setLayout] = useState<"grid" | "list">("grid");
  const [savedIds, setSavedIds] = useState<string[]>([]);
  const [filters, setFilters] = useState<FilterState>({
    employmentTypes: [],
    seniorityLevels: [],
    workArrangements: [],
  });

  const toggleFilter = (group: keyof FilterState, value: string) => {
    setFilters((prev) => {
      const current = prev[group];
      const next = current.includes(value)
        ? current.filter((v) => v !== value)
        : [...current, value];
      return { ...prev, [group]: next };
    });
  };

  const resetFilters = () => {
    setQuery("");
    setLocation("");
    setFilters({ employmentTypes: [], seniorityLevels: [], workArrangements: [] });
  };

  const toggleSave = (id: string) => {
    setSavedIds((prev) =>
      prev.includes(id) ? prev.filter((item) => item !== id) : [...prev, id]
    );
  };

  const filteredJobs = useMemo(() => {
    const q = query.trim().toLowerCase();
    const loc = location.trim().toLowerCase();
    return PREVIEW_JOBS.filter((job) => {
      if (q && !`${job.title} ${job.companyName} ${job.description}`.toLowerCase().includes(q)) {
        return false;
      }
      if (loc && !job.location.toLowerCase().includes(loc)) {
        return false;
      }
      if (filters.employmentTypes.length > 0 && !filters.employmentTypes.includes(job.employmentType)) {
        return false;
      }
      if (filters.seniorityLevels.length > 0 && !filters.seniorityLevels.includes(job.seniorityLevel)) {
        return false;
      }
      if (filters.workArrangements.length > 0 && !filters.workArrangements.includes(job.workArrangement)) {
        return false;
      }
      return true;
    }).map((job) => ({ ...job, saved: savedIds.includes(job.id) }));
  }, [query, location, filters, savedIds]);

  return (
    <main className="flex-1">
      <JobSearchBand
        query={query}
        location={location}
        sortBy={sortBy}
        onQueryChange={setQuery}
        onLocationChange={setLocation}
        onSortChange={setSortBy}
      />

      <section className="container max-w-6xl py-8">
        <div className="flex flex-col lg:flex-row gap-6 items-start">
          <FeedFilterSidebar
            filters={filters}
            employmentOptions={[
              { value: "FULL_TIME", label: "Full Time", count: 4 },
              { value: "INTERNSHIP", label: "Internship", count: 1 },
              { value: "CONTRACT", label: "Contract", count: 1 },
            ]}
            experienceOptions={[
              { value: "ENTRY_LEVEL", label: "Entry Level", count: 2 },
              { value: "MID_LEVEL", label: "Mid Level", count: 3 },
              { value: "SENIOR", label: "Senior", count: 1 },
            ]}
            workModeOptions={[
              { value: "REMOTE", label: "Remote", count: 3 },
              { value: "HYBRID", label: "Hybrid", count: 2 },
              { value: "ON_SITE", label: "On Site", count: 1 },
            ]}
            onToggleFilter={toggleFilter}
            onReset={resetFilters}
          />

          <div className="flex-1 w-full space-y-4">
            <div className="flex flex-wrap items-center justify-between gap-3">
              <div className="flex items-center gap-2.5">
                <h2 className="text-base font-heading font-semibold text-[#27241D]">
                  {filteredJobs.length} {filteredJobs.length === 1 ? "Opportunity" : "Opportunities"} Found
                </h2>
                <Badge
                  variant="outline"
                  className="bg-[#FFF9EB] text-[#9B5A0E] border-[#FFE7B8] text-[11px] font-medium"
                >
                  UI Preview · Live Ingestion in Phases 3–5
                </Badge>
              </div>

              <div className="flex items-center gap-1 rounded-lg border border-[#DAD6CD] bg-white p-0.5">
                <Button
                  type="button"
                  variant={layout === "grid" ? "secondary" : "ghost"}
                  size="icon"
                  className="h-7 w-7"
                  onClick={() => setLayout("grid")}
                  aria-label="Grid view"
                >
                  <LayoutGrid className="h-3.5 w-3.5" />
                </Button>
                <Button
                  type="button"
                  variant={layout === "list" ? "secondary" : "ghost"}
                  size="icon"
                  className="h-7 w-7"
                  onClick={() => setLayout("list")}
                  aria-label="List view"
                >
                  <List className="h-3.5 w-3.5" />
                </Button>
              </div>
            </div>

            {filteredJobs.length === 0 ? (
              <EmptyState
                icon={<SearchX className="h-5 w-5" />}
                title="No matching roles"
                description="Try clearing one of your active filters or broadening your location."
                action={
                  <Button variant="outline" size="sm" onClick={resetFilters}>
                    Reset all filters
                  </Button>
                }
              />
            ) : (
              <div
                className={
                  layout === "grid"
                    ? "grid grid-cols-1 md:grid-cols-2 xl:grid-cols-3 gap-4"
                    : "flex flex-col gap-3"
                }
              >
                {filteredJobs.map((job) => (
                  <JobFeedCard
                    key={job.id}
                    job={job}
                    layout={layout}
                    onToggleSave={toggleSave}
                  />
                ))}
              </div>
            )}
          </div>
        </div>
      </section>
    </main>
  );
}

export default function App() {
  return (
    <QueryClientProvider client={queryClient}>
      <BrowserRouter>
        <div className="min-h-screen bg-background text-foreground flex flex-col">
          <Navbar />
          <Routes>
            <Route path="/" element={<MarketplaceHomePage />} />
            <Route path="/login" element={<LoginPage />} />
            <Route path="/register" element={<RegisterPage />} />
            <Route element={<AuthGuard />}>
              <Route path="/profile" element={<ProfilePage />} />
            </Route>
          </Routes>
          <footer className="border-t border-[#E2DFD7] bg-white py-5 text-center text-xs text-[#6F6B63]">
            NexJob · Agentic Job Intelligence &amp; Personal Career OS
          </footer>
        </div>
      </BrowserRouter>
    </QueryClientProvider>
  );
}
