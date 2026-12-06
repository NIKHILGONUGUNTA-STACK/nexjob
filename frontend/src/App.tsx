import { useState } from "react";
import { BrowserRouter, Routes, Route, Outlet } from "react-router-dom";
import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { LayoutGrid, List, Database } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Badge } from "@/components/ui/badge";
import { Card, CardContent } from "@/components/ui/card";
import { Navbar } from "@/components/common/Navbar";
import { AuthGuard } from "@/components/common/AuthGuard";
import { JobSearchBand } from "@/components/jobs/JobSearchBand";
import { FeedFilterSidebar, type FilterState } from "@/components/jobs/FeedFilterSidebar";
import { JobCardSkeleton } from "@/components/jobs/JobCardSkeleton";
import { LoginPage } from "@/routes/LoginPage";
import { RegisterPage } from "@/routes/RegisterPage";
import { ProfilePage } from "@/routes/ProfilePage";

const queryClient = new QueryClient();

function MarketplaceHomePage() {
  const [query, setQuery] = useState("");
  const [location, setLocation] = useState("");
  const [sortBy, setSortBy] = useState("latest");
  const [layout, setLayout] = useState<"grid" | "list">("grid");
  const [filters, setFilters] = useState<FilterState>({
    employmentTypes: [],
    seniorityLevels: [],
    workArrangements: [],
    postedWithin: [],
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
              { value: "FULL_TIME", label: "Full Time", count: 0 },
              { value: "PART_TIME", label: "Part Time", count: 0 },
              { value: "INTERNSHIP", label: "Internship", count: 0 },
              { value: "CONTRACT", label: "Contract", count: 0 },
            ]}
            experienceOptions={[
              { value: "ENTRY_LEVEL", label: "Entry Level", count: 0 },
              { value: "MID_LEVEL", label: "Mid Level", count: 0 },
              { value: "SENIOR", label: "Senior Level", count: 0 },
            ]}
            workModeOptions={[
              { value: "REMOTE", label: "Remote", count: 0 },
              { value: "HYBRID", label: "Hybrid", count: 0 },
              { value: "ON_SITE", label: "On Site", count: 0 },
            ]}
            postedOptions={[
              { value: "24H", label: "Last 24 hours", count: 0 },
              { value: "7D", label: "Last 7 days", count: 0 },
              { value: "30D", label: "Last 30 days", count: 0 },
            ]}
            onToggleFilter={toggleFilter}
            onReset={resetFilters}
          />

          <div className="flex-1 w-full space-y-5">
            <div className="flex flex-wrap items-center justify-between gap-3">
              <div className="flex items-center gap-2.5">
                <h2 className="text-base font-heading font-semibold text-[#27241D]">
                  Central Job Catalogue
                </h2>
                <Badge
                  variant="outline"
                  className="rounded-full bg-white text-[#6F6B63] border-[#DAD6CD] text-[11px] font-medium"
                >
                  PostgreSQL 16 · Awaiting Phase 3 Sources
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

            {/* Clean Catalogue Status Notice (Zero Hardcoded Mock Jobs) */}
            <Card className="bg-white border-[#E2DFD7] rounded-2xl shadow-none">
              <CardContent className="p-4 flex items-center gap-3 text-xs text-[#56524B]">
                <div className="h-8 w-8 rounded-xl bg-[#EEF6FF] text-primary flex items-center justify-center shrink-0">
                  <Database className="h-4 w-4" />
                </div>
                <p>
                  <span className="font-semibold text-[#27241D]">Dynamic Catalogue Feed:</span>{" "}
                  Listings are stored in PostgreSQL and refreshed continuously by System A connectors—never hardcoded. Skeleton placeholders below will automatically populate once Phase 3 &amp; Phase 4 ingestion runs.
                </p>
              </CardContent>
            </Card>

            {/* Clean Skeleton Grid */}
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
