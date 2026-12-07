import { useMemo, useState } from "react";
import { BrowserRouter, Routes, Route, Outlet, Link } from "react-router-dom";
import { QueryClient, QueryClientProvider, useQuery } from "@tanstack/react-query";
import { LayoutGrid, List, Database, SearchX } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Badge } from "@/components/ui/badge";
import { Navbar } from "@/components/common/Navbar";
import { AuthGuard } from "@/components/common/AuthGuard";
import { EmptyState } from "@/components/common/EmptyState";
import { JobSearchBand } from "@/components/jobs/JobSearchBand";
import { FeedFilterSidebar, type FilterState } from "@/components/jobs/FeedFilterSidebar";
import { JobFeedCard } from "@/components/jobs/JobFeedCard";
import { JobDetailPanel } from "@/components/jobs/JobDetailPanel";
import { JobCardSkeleton } from "@/components/jobs/JobCardSkeleton";
import { LoginPage } from "@/routes/LoginPage";
import { RegisterPage } from "@/routes/RegisterPage";
import { ProfilePage } from "@/routes/ProfilePage";
import { SourcesPage } from "@/routes/SourcesPage";
import { apiFetch } from "@/lib/api-client";
import type { HarvestedJobListing } from "@/types/api";

const queryClient = new QueryClient();

function MarketplaceHomePage() {
  const [query, setQuery] = useState("");
  const [location, setLocation] = useState("");
  const [sortBy, setSortBy] = useState("latest");
  const [layout, setLayout] = useState<"grid" | "list">("grid");
  const [savedIds, setSavedIds] = useState<string[]>([]);
  const [selectedJob, setSelectedJob] = useState<HarvestedJobListing | null>(null);
  const [filters, setFilters] = useState<FilterState>({
    employmentTypes: [],
    seniorityLevels: [],
    workArrangements: [],
    postedWithin: [],
  });

  const { data: jobs = [], isLoading } = useQuery({
    queryKey: ["harvested-jobs", query, location],
    queryFn: () => {
      const params = new URLSearchParams();
      if (query.trim()) params.set("q", query.trim());
      if (location.trim()) params.set("location", location.trim());
      return apiFetch<HarvestedJobListing[]>(`/sources/jobs?${params.toString()}`);
    },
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
    setFilters({
      employmentTypes: [],
      seniorityLevels: [],
      workArrangements: [],
      postedWithin: [],
    });
  };

  const toggleSave = (id: string) => {
    setSavedIds((prev) =>
      prev.includes(id) ? prev.filter((item) => item !== id) : [...prev, id]
    );
  };

  const filteredJobs = useMemo(() => {
    return jobs.filter((job) => {
      if (filters.employmentTypes.length > 0 && !filters.employmentTypes.includes(job.employmentType)) {
        return false;
      }
      if (filters.workArrangements.length > 0 && !filters.workArrangements.includes(job.workArrangement)) {
        return false;
      }
      return true;
    });
  }, [jobs, filters]);

  const countBy = (predicate: (j: HarvestedJobListing) => boolean) =>
    jobs.filter(predicate).length;

  return (
    <main className="flex-1">
      <JobSearchBand
        query={query}
        location={location}
        sortBy={sortBy}
        onQueryChange={(v) => {
          setQuery(v);
          setSelectedJob(null);
        }}
        onLocationChange={(v) => {
          setLocation(v);
          setSelectedJob(null);
        }}
        onSortChange={setSortBy}
      />

      <section className="container max-w-6xl py-8">
        <div className="flex flex-col lg:flex-row gap-6 items-start">
          <FeedFilterSidebar
            filters={filters}
            employmentOptions={[
              { value: "FULL_TIME", label: "Full Time", count: countBy((j) => j.employmentType === "FULL_TIME") },
              { value: "PART_TIME", label: "Part Time", count: countBy((j) => j.employmentType === "PART_TIME") },
              { value: "INTERNSHIP", label: "Internship", count: countBy((j) => j.employmentType === "INTERNSHIP") },
              { value: "CONTRACT", label: "Contract", count: countBy((j) => j.employmentType === "CONTRACT") },
            ]}
            experienceOptions={[
              { value: "ENTRY_LEVEL", label: "Entry Level", count: 0 },
              { value: "MID_LEVEL", label: "Mid Level", count: 0 },
              { value: "SENIOR", label: "Senior Level", count: 0 },
            ]}
            workModeOptions={[
              { value: "REMOTE", label: "Remote", count: countBy((j) => j.workArrangement === "REMOTE") },
              { value: "HYBRID", label: "Hybrid", count: countBy((j) => j.workArrangement === "HYBRID") },
              { value: "ON_SITE", label: "On Site", count: countBy((j) => j.workArrangement === "ON_SITE") },
            ]}
            postedOptions={[
              { value: "24H", label: "Last 24 hours", count: jobs.length },
              { value: "7D", label: "Last 7 days", count: jobs.length },
              { value: "30D", label: "Last 30 days", count: jobs.length },
            ]}
            onToggleFilter={(g, v) => {
              toggleFilter(g, v);
              setSelectedJob(null);
            }}
            onReset={() => {
              resetFilters();
              setSelectedJob(null);
            }}
          />

          <div className="flex-1 w-full space-y-5">
            {selectedJob ? (
              /* Full-Space Expanded Job Detail View */
              <JobDetailPanel
                job={selectedJob}
                saved={savedIds.includes(selectedJob.id)}
                onBack={() => setSelectedJob(null)}
                onToggleSave={toggleSave}
              />
            ) : (
              <>
                <div className="flex flex-wrap items-center justify-between gap-3">
                  <div className="flex items-center gap-2.5">
                    <h2 className="text-base font-heading font-semibold text-[#27241D]">
                      {isLoading
                        ? "Loading Central Job Catalogue..."
                        : `${filteredJobs.length} ${filteredJobs.length === 1 ? "Job" : "Jobs"} Found`}
                    </h2>
                    <Badge
                      variant="outline"
                      className="rounded-full bg-white text-[#6F6B63] border-[#DAD6CD] text-[11px] font-medium"
                    >
                      60-Min Autonomous Sync
                    </Badge>
                  </div>

                  <div className="flex items-center gap-1 rounded-xl border border-[#DAD6CD] bg-white p-0.5">
                    <Button
                      type="button"
                      variant={layout === "grid" ? "secondary" : "ghost"}
                      size="icon"
                      className="h-7 w-7 rounded-lg"
                      onClick={() => setLayout("grid")}
                      aria-label="Grid view"
                    >
                      <LayoutGrid className="h-3.5 w-3.5" />
                    </Button>
                    <Button
                      type="button"
                      variant={layout === "list" ? "secondary" : "ghost"}
                      size="icon"
                      className="h-7 w-7 rounded-lg"
                      onClick={() => setLayout("list")}
                      aria-label="List view"
                    >
                      <List className="h-3.5 w-3.5" />
                    </Button>
                  </div>
                </div>

                {isLoading ? (
                  <div
                    className={
                      layout === "grid"
                        ? "grid grid-cols-1 md:grid-cols-2 xl:grid-cols-3 gap-4"
                        : "flex flex-col gap-3"
                    }
                  >
                    {Array.from({ length: 6 }).map((_, idx) => (
                      <JobCardSkeleton key={idx} />
                    ))}
                  </div>
                ) : filteredJobs.length === 0 && jobs.length === 0 ? (
                  <div className="space-y-4">
                    <EmptyState
                      icon={<Database className="h-5 w-5" />}
                      title="No jobs synced yet"
                      description="Your PostgreSQL source registry is ready. Sync a live ATS board in Sources (or wait for the 60-minute background agent)."
                      action={
                        <Button asChild size="sm" className="rounded-xl">
                          <Link to="/sources">Open Source Registry &amp; Sync</Link>
                        </Button>
                      }
                    />
                    <div className="grid grid-cols-1 md:grid-cols-2 xl:grid-cols-3 gap-4">
                      {Array.from({ length: 3 }).map((_, idx) => (
                        <JobCardSkeleton key={idx} />
                      ))}
                    </div>
                  </div>
                ) : filteredJobs.length === 0 ? (
                  <EmptyState
                    icon={<SearchX className="h-5 w-5" />}
                    title="No matching roles"
                    description="Try clearing one of your active filters or broadening your location."
                    action={
                      <Button variant="outline" size="sm" onClick={resetFilters} className="rounded-xl">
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
                        saved={savedIds.includes(job.id)}
                        onToggleSave={toggleSave}
                        onSelect={setSelectedJob}
                      />
                    ))}
                  </div>
                )}
              </>
            )}
          </div>
        </div>
      </section>
    </main>
  );
}

function StandardLayout() {
  return (
    <>
      <Navbar />
      <Outlet />
    </>
  );
}

export default function App() {
  return (
    <QueryClientProvider client={queryClient}>
      <BrowserRouter>
        <div className="min-h-screen bg-background text-foreground flex flex-col">
          <Routes>
            <Route path="/" element={<MarketplaceHomePage />} />
            <Route element={<StandardLayout />}>
              <Route path="/sources" element={<SourcesPage />} />
              <Route path="/login" element={<LoginPage />} />
              <Route path="/register" element={<RegisterPage />} />
              <Route element={<AuthGuard />}>
                <Route path="/profile" element={<ProfilePage />} />
              </Route>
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
