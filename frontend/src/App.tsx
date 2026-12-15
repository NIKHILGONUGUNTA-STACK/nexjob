import { useEffect, useState } from "react";
import { BrowserRouter, Routes, Route, Outlet, Link } from "react-router-dom";
import { QueryClient, QueryClientProvider, useQuery } from "@tanstack/react-query";
import { LayoutGrid, List, Database, SearchX, ChevronLeft, ChevronRight } from "lucide-react";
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
import type { CanonicalJobListing, JobFacetsResponse, PagedJobsResponse } from "@/types/api";

const queryClient = new QueryClient();

function MarketplaceHomePage() {
  const [query, setQuery] = useState("");
  const [debouncedQuery, setDebouncedQuery] = useState("");
  const [jobType, setJobType] = useState<"ALL" | "INTERNSHIP" | "FULL_TIME">("ALL");
  const [company, setCompany] = useState("ALL");
  const [city, setCity] = useState("ALL");
  const [mode, setMode] = useState("ALL");
  const [sortBy, setSortBy] = useState("newest");
  const [page, setPage] = useState(0);
  const [layout, setLayout] = useState<"grid" | "list">("grid");
  const [savedIds, setSavedIds] = useState<string[]>([]);
  const [selectedJob, setSelectedJob] = useState<CanonicalJobListing | null>(null);

  useEffect(() => {
    const timer = setTimeout(() => {
      setDebouncedQuery(query);
      setPage(0);
    }, 300);
    return () => clearTimeout(timer);
  }, [query]);

  const { data: facets } = useQuery({
    queryKey: ["job-facets"],
    queryFn: () => apiFetch<JobFacetsResponse>("/jobs/facets"),
    staleTime: 60000,
  });

  const { data: pagedJobs, isLoading, isError, error, refetch } = useQuery({
    queryKey: ["canonical-jobs", debouncedQuery, jobType, company, city, mode, sortBy, page],
    queryFn: () => {
      const params = new URLSearchParams();
      if (debouncedQuery.trim()) params.set("q", debouncedQuery.trim());
      if (jobType !== "ALL") params.set("employmentType", jobType);
      if (company !== "ALL") params.set("company", company);
      if (city !== "ALL") params.set("location", city);
      if (mode !== "ALL") params.set("workArrangement", mode);
      params.set("sortBy", sortBy);
      params.set("page", String(page));
      params.set("size", "24");
      return apiFetch<PagedJobsResponse>(`/jobs?${params.toString()}`);
    },
  });

  const jobs = pagedJobs?.items ?? [];
  const totalElements = pagedJobs?.totalElements ?? 0;
  const totalPages = pagedJobs?.totalPages ?? 0;

  const resetFilters = () => {
    setQuery("");
    setDebouncedQuery("");
    setJobType("ALL");
    setCompany("ALL");
    setCity("ALL");
    setMode("ALL");
    setSortBy("newest");
    setPage(0);
    setSelectedJob(null);
  };

  const toggleSave = (id: string) => {
    setSavedIds((prev) =>
      prev.includes(id) ? prev.filter((item) => item !== id) : [...prev, id]
    );
  };

  return (
    <main className="flex-1">
      <JobSearchBand
        query={query}
        jobType={jobType}
        company={company}
        city={city}
        mode={mode}
        sortBy={sortBy}
        internshipCount={facets?.internshipCount ?? 0}
        fullTimeCount={facets?.fullTimeCount ?? 0}
        totalCount={facets?.totalActive ?? totalElements}
        companyOptions={facets?.companies ?? []}
        cityOptions={facets?.cities ?? []}
        onQueryChange={(v) => {
          setQuery(v);
          setSelectedJob(null);
        }}
        onJobTypeChange={(v) => {
          setJobType(v);
          setPage(0);
          setSelectedJob(null);
        }}
        onCompanyChange={(v) => {
          setCompany(v);
          setPage(0);
          setSelectedJob(null);
        }}
        onCityChange={(v) => {
          setCity(v);
          setPage(0);
          setSelectedJob(null);
        }}
        onModeChange={(v) => {
          setMode(v);
          setPage(0);
          setSelectedJob(null);
        }}
        onSortChange={(v) => {
          setSortBy(v);
          setPage(0);
        }}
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
                        : `${totalElements} ${totalElements === 1 ? "Job" : "Jobs"} Found`}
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
                ) : isError ? (
                  <EmptyState
                    icon={<Database className="h-5 w-5 text-destructive" />}
                    title="Unable to reach NexJob API"
                    description={
                      error instanceof Error
                        ? error.message
                        : "Please make sure the backend service is running on port 8085."
                    }
                    action={
                      <Button variant="outline" size="sm" onClick={() => refetch()} className="rounded-xl">
                        Retry Connection
                      </Button>
                    }
                  />
                ) : jobs.length === 0 && (facets?.totalActive ?? 0) === 0 ? (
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
                ) : jobs.length === 0 ? (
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
                  <div className="space-y-6">
                    <div
                      className={
                        layout === "grid"
                          ? "grid grid-cols-1 md:grid-cols-2 xl:grid-cols-3 gap-4"
                          : "flex flex-col gap-3"
                      }
                    >
                      {jobs.map((job) => (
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

                    {totalPages > 1 && (
                      <div className="flex items-center justify-between pt-2 border-t border-[#E2DFD7]">
                        <Button
                          type="button"
                          variant="outline"
                          size="sm"
                          disabled={!pagedJobs?.hasPrevious}
                          onClick={() => {
                            setPage((p) => Math.max(0, p - 1));
                            window.scrollTo({ top: 0, behavior: "smooth" });
                          }}
                          className="rounded-full bg-white border-[#DAD6CD]"
                        >
                          <ChevronLeft className="h-4 w-4 mr-1" />
                          Previous
                        </Button>
                        <span className="text-xs font-mono text-[#6F6B63]">
                          Page {page + 1} of {totalPages}
                        </span>
                        <Button
                          type="button"
                          variant="outline"
                          size="sm"
                          disabled={!pagedJobs?.hasNext}
                          onClick={() => {
                            setPage((p) => p + 1);
                            window.scrollTo({ top: 0, behavior: "smooth" });
                          }}
                          className="rounded-full bg-white border-[#DAD6CD]"
                        >
                          Next
                          <ChevronRight className="h-4 w-4 ml-1" />
                        </Button>
                      </div>
                    )}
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
