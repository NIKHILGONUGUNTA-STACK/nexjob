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
  const [jobType, setJobType] = useState<"ALL" | "INTERNSHIP" | "FULL_TIME">("ALL");
  const [company, setCompany] = useState("ALL");
  const [city, setCity] = useState("ALL");
  const [mode, setMode] = useState("ALL");
  const [sortBy, setSortBy] = useState("newest");
  const [layout, setLayout] = useState<"grid" | "list">("grid");
  const [savedIds, setSavedIds] = useState<string[]>([]);
  const [selectedJob, setSelectedJob] = useState<HarvestedJobListing | null>(null);

  const { data: jobs = [], isLoading } = useQuery({
    queryKey: ["harvested-jobs", query],
    queryFn: () => {
      const params = new URLSearchParams();
      if (query.trim()) params.set("q", query.trim());
      return apiFetch<HarvestedJobListing[]>(`/sources/jobs?${params.toString()}`);
    },
  });

  const resetFilters = () => {
    setQuery("");
    setJobType("ALL");
    setCompany("ALL");
    setCity("ALL");
    setMode("ALL");
    setSortBy("newest");
    setSelectedJob(null);
  };

  const toggleSave = (id: string) => {
    setSavedIds((prev) =>
      prev.includes(id) ? prev.filter((item) => item !== id) : [...prev, id]
    );
  };

  const companyOptions = useMemo(() => {
    const set = new Set<string>();
    jobs.forEach((j) => {
      if (j.companyName) set.add(j.companyName);
    });
    return Array.from(set).sort((a, b) => a.localeCompare(b));
  }, [jobs]);

  const cityOptions = useMemo(() => {
    const set = new Set<string>();
    jobs.forEach((j) => {
      if (j.location && j.location.trim()) set.add(j.location.trim());
    });
    return Array.from(set).sort((a, b) => a.localeCompare(b));
  }, [jobs]);

  const internshipCount = useMemo(
    () => jobs.filter((j) => j.employmentType === "INTERNSHIP").length,
    [jobs]
  );

  const fullTimeCount = useMemo(
    () => jobs.filter((j) => j.employmentType === "FULL_TIME").length,
    [jobs]
  );

  const filteredJobs = useMemo(() => {
    const list = jobs.filter((job) => {
      if (jobType !== "ALL" && job.employmentType !== jobType) return false;
      if (company !== "ALL" && job.companyName !== company) return false;
      if (city !== "ALL" && job.location !== city) return false;
      if (mode !== "ALL" && job.workArrangement !== mode) return false;
      return true;
    });

    if (sortBy === "company") {
      return [...list].sort((a, b) => a.companyName.localeCompare(b.companyName));
    }
    if (sortBy === "title") {
      return [...list].sort((a, b) => a.title.localeCompare(b.title));
    }
    return list;
  }, [jobs, jobType, company, city, mode, sortBy]);

  return (
    <main className="flex-1">
      <JobSearchBand
        query={query}
        jobType={jobType}
        company={company}
        city={city}
        mode={mode}
        sortBy={sortBy}
        internshipCount={internshipCount}
        fullTimeCount={fullTimeCount}
        totalCount={jobs.length}
        companyOptions={companyOptions}
        cityOptions={cityOptions}
        onQueryChange={(v) => {
          setQuery(v);
          setSelectedJob(null);
        }}
        onJobTypeChange={(v) => {
          setJobType(v);
          setSelectedJob(null);
        }}
        onCompanyChange={(v) => {
          setCompany(v);
          setSelectedJob(null);
        }}
        onCityChange={(v) => {
          setCity(v);
          setSelectedJob(null);
        }}
        onModeChange={(v) => {
          setMode(v);
          setSelectedJob(null);
        }}
        onSortChange={setSortBy}
        onResetFilters={resetFilters}
      />

      <section className="container max-w-6xl py-8">
        <div className="w-full space-y-5">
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
