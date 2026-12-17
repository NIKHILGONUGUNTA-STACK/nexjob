import { useEffect, useState } from "react";
import { BrowserRouter, Routes, Route, Outlet, Link } from "react-router-dom";
import { QueryClient, QueryClientProvider, useQuery } from "@tanstack/react-query";
import { LayoutGrid, List, Database, SearchX, ChevronLeft, ChevronRight } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Badge } from "@/components/ui/badge";
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/components/ui/select";
import { Navbar } from "@/components/common/Navbar";
import { AuthGuard } from "@/components/common/AuthGuard";
import { EmptyState } from "@/components/common/EmptyState";
import { JobSearchBand } from "@/components/jobs/JobSearchBand";
import { JobFeedCard } from "@/components/jobs/JobFeedCard";
import { JobDetailPanel } from "@/components/jobs/JobDetailPanel";
import { JobCardSkeleton } from "@/components/jobs/JobCardSkeleton";
import { AuthPortalPage } from "@/routes/AuthPortalPage";
import { ProfilePage } from "@/routes/ProfilePage";
import { SourcesPage } from "@/routes/SourcesPage";
import { apiFetch } from "@/lib/api-client";
import type { CanonicalJobListing, JobFacetsResponse, PagedJobsResponse } from "@/types/api";

const queryClient = new QueryClient();

function MarketplaceHomePage() {
  const [query, setQuery] = useState("");
  const [debouncedQuery, setDebouncedQuery] = useState("");
  const [jobType, setJobType] = useState<"ALL" | "INTERNSHIP" | "FULL_TIME" | "OFF_CAMPUS">("ALL");
  const [company, setCompany] = useState("ALL");
  const [city, setCity] = useState("ALL");
  const [mode, setMode] = useState("ALL");
  const [sortBy, setSortBy] = useState("newest");
  const [page, setPage] = useState(0);
  const [pageSize, setPageSize] = useState<number>(100);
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
    queryKey: ["canonical-jobs", debouncedQuery, jobType, company, city, mode, sortBy, page, pageSize],
    queryFn: () => {
      const params = new URLSearchParams();
      if (debouncedQuery.trim()) params.set("q", debouncedQuery.trim());
      if (jobType === "OFF_CAMPUS") {
        params.set("hiringTrack", "OFF_CAMPUS");
      } else if (jobType !== "ALL") {
        params.set("employmentType", jobType);
      }
      if (company !== "ALL") params.set("company", company);
      if (city !== "ALL") params.set("location", city);
      if (mode !== "ALL") params.set("workArrangement", mode);
      params.set("sortBy", sortBy);
      params.set("page", String(page));
      params.set("size", String(pageSize));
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
      <Navbar />
      <JobSearchBand
        query={query}
        jobType={jobType}
        company={company}
        city={city}
        mode={mode}
        sortBy={sortBy}
        internshipCount={facets?.internshipCount ?? 0}
        fullTimeCount={facets?.fullTimeCount ?? 0}
        offCampusCount={facets?.offCampusCount ?? 0}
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
                <div className="flex flex-wrap items-center justify-between gap-3">
                  <div className="flex flex-wrap items-center gap-2.5">
                    <h2 className="text-base font-heading font-semibold text-[#27241D]">
                      {isLoading
                        ? "Loading Central Job Catalogue..."
                        : `${totalElements} ${totalElements === 1 ? "Job" : "Jobs"} Found`}
                    </h2>
                    {!isLoading && totalElements > 0 && (
                      <span className="text-xs font-mono text-stone-500">
                        (Showing {page * pageSize + 1}–{Math.min((page + 1) * pageSize, totalElements)} of {totalElements})
                      </span>
                    )}
                    <Badge
                      variant="outline"
                      className="rounded-full bg-white text-[#6F6B63] border-[#DAD6CD] text-[11px] font-medium"
                    >
                      30-Min Autonomous Sync
                    </Badge>
                  </div>

                  <div className="flex items-center gap-2.5">
                    <div className="flex items-center gap-1.5">
                      <span className="text-xs text-stone-500 hidden sm:inline">Per page</span>
                      <Select
                        value={String(pageSize)}
                        onValueChange={(val) => {
                          setPageSize(Number(val));
                          setPage(0);
                        }}
                      >
                        <SelectTrigger className="h-8 w-[108px] rounded-xl bg-white/90 border-stone-300/80 text-xs font-medium text-stone-800">
                          <SelectValue placeholder="100 / page" />
                        </SelectTrigger>
                        <SelectContent>
                          <SelectItem value="100">100 / page</SelectItem>
                          <SelectItem value="250">250 / page</SelectItem>
                          <SelectItem value="500">500 / page</SelectItem>
                          <SelectItem value="1000">1000 / page</SelectItem>
                        </SelectContent>
                      </Select>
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
                </div>

                {isLoading ? (
                  <div
                    className={
                      layout === "grid"
                        ? "grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-5"
                        : "flex flex-col gap-3"
                    }
                  >
                    {Array.from({ length: 3 }).map((_, idx) => (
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
                    <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-5">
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
                          ? "grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-5"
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
        </div>
      </section>

      <JobDetailPanel
        job={selectedJob}
        saved={selectedJob ? savedIds.includes(selectedJob.id) : false}
        onBack={() => setSelectedJob(null)}
        onToggleSave={toggleSave}
      />
    </main>
  );
}

function StandardLayout() {
  return (
    <div className="relative flex-1">
      <div
        className="pointer-events-none absolute inset-x-0 top-0 h-[250px] bg-gradient-to-b from-[#D8E8FF] via-[#EDF2FF] to-[#FAF8F4] border-b border-[#E2DFD7]/80"
        aria-hidden="true"
      />
      <Navbar />
      <div className="relative z-10 pt-[76px]">
        <Outlet />
      </div>
    </div>
  );
}

export default function App() {
  return (
    <QueryClientProvider client={queryClient}>
      <BrowserRouter>
        <div className="min-h-screen bg-background text-foreground flex flex-col">
          <Routes>
            <Route path="/" element={<MarketplaceHomePage />} />
            <Route path="/login" element={<AuthPortalPage />} />
            <Route path="/register" element={<AuthPortalPage />} />
            <Route element={<StandardLayout />}>
              <Route path="/sources" element={<SourcesPage />} />
              <Route element={<AuthGuard />}>
                <Route path="/profile" element={<ProfilePage />} />
              </Route>
            </Route>
          </Routes>
        </div>
      </BrowserRouter>
    </QueryClientProvider>
  );
}
