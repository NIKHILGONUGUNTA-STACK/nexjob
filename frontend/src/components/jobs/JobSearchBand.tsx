import { Search, RotateCcw } from "lucide-react";
import { Input } from "@/components/ui/input";
import { Button } from "@/components/ui/button";
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/components/ui/select";

interface JobSearchBandProps {
  query: string;
  jobType: "ALL" | "INTERNSHIP" | "FULL_TIME" | "OFF_CAMPUS";
  company: string;
  city: string;
  mode: string;
  sortBy: string;
  internshipCount: number;
  fullTimeCount: number;
  offCampusCount: number;
  totalCount: number;
  companyOptions: string[];
  cityOptions: string[];
  onQueryChange: (value: string) => void;
  onJobTypeChange: (value: "ALL" | "INTERNSHIP" | "FULL_TIME" | "OFF_CAMPUS") => void;
  onCompanyChange: (value: string) => void;
  onCityChange: (value: string) => void;
  onModeChange: (value: string) => void;
  onSortChange: (value: string) => void;
  onResetFilters: () => void;
}

export function JobSearchBand({
  query,
  jobType,
  company,
  city,
  mode,
  sortBy,
  internshipCount,
  fullTimeCount,
  offCampusCount,
  totalCount,
  companyOptions,
  cityOptions,
  onQueryChange,
  onJobTypeChange,
  onCompanyChange,
  onCityChange,
  onModeChange,
  onSortChange,
  onResetFilters,
}: JobSearchBandProps) {
  const hasActiveFilter =
    query.trim() !== "" ||
    jobType !== "ALL" ||
    company !== "ALL" ||
    city !== "ALL" ||
    mode !== "ALL" ||
    sortBy !== "newest";

  return (
    <header className="bg-gradient-to-b from-[#D8E8FF] via-[#EDF2FF] to-[#FAF8F4] border-b border-[#E2DFD7]/80">
      <div className="container max-w-6xl pt-[88px] pb-7 space-y-5">

        {/* Hero Title */}
        <div className="space-y-4">
          <h1 className="text-2xl sm:text-3xl font-heading font-bold tracking-tight text-[#27241D]">
            Find Your Next Career Opportunity
          </h1>

          {/* Row 1: Segmented Job-Type Toggle + Rounded-Full Search Bar */}
          <div className="flex flex-col md:flex-row items-stretch md:items-center gap-3">
            <div className="inline-flex items-center rounded-full border border-[#DAD6CD] bg-white/80 p-1 shadow-xs self-start max-w-full">
              <button
                type="button"
                onClick={() => onJobTypeChange("ALL")}
                className={`hidden sm:inline-flex items-center gap-1.5 px-3.5 py-1.5 rounded-full text-xs sm:text-sm font-medium transition-all whitespace-nowrap ${
                  jobType === "ALL"
                    ? "bg-[#27241D] text-white shadow-xs"
                    : "text-[#56524B] hover:text-[#27241D]"
                }`}
              >
                <span>All</span>
                <span
                  className={`px-1.5 py-0.5 rounded-full text-[11px] font-mono ${
                    jobType === "ALL"
                      ? "bg-white/20 text-white"
                      : "bg-[#EFECE6] text-[#56524B]"
                  }`}
                >
                  {totalCount}
                </span>
              </button>

              <button
                type="button"
                onClick={() => onJobTypeChange("INTERNSHIP")}
                className={`inline-flex items-center gap-1 sm:gap-1.5 px-2.5 sm:px-3.5 py-1 sm:py-1.5 rounded-full text-xs sm:text-sm font-medium transition-all whitespace-nowrap ${
                  jobType === "INTERNSHIP"
                    ? "bg-[#27241D] text-white shadow-xs"
                    : "text-[#56524B] hover:text-[#27241D]"
                }`}
              >
                <span className="sm:hidden">Intern</span>
                <span className="hidden sm:inline">Internships</span>
                <span
                  className={`px-1.5 py-0.5 rounded-full text-[10px] sm:text-[11px] font-mono ${
                    jobType === "INTERNSHIP"
                      ? "bg-white/20 text-white"
                      : "bg-[#EFECE6] text-[#56524B]"
                  }`}
                >
                  {internshipCount}
                </span>
              </button>

              <button
                type="button"
                onClick={() => onJobTypeChange("FULL_TIME")}
                className={`inline-flex items-center gap-1 sm:gap-1.5 px-2.5 sm:px-3.5 py-1 sm:py-1.5 rounded-full text-xs sm:text-sm font-medium transition-all whitespace-nowrap relative ${
                  jobType === "FULL_TIME"
                    ? "bg-[#27241D] text-white shadow-xs"
                    : "text-[#56524B] hover:text-[#27241D]"
                }`}
              >
                <span className="sm:hidden">FTE</span>
                <span className="hidden sm:inline">Full-time</span>
                <span
                  className={`px-1.5 py-0.5 rounded-full text-[10px] sm:text-[11px] font-mono ${
                    jobType === "FULL_TIME"
                      ? "bg-white/20 text-white"
                      : "bg-[#EFECE6] text-[#56524B]"
                  }`}
                >
                  {fullTimeCount}
                </span>
                <span className="h-2 w-2 rounded-full bg-emerald-500 shrink-0" aria-hidden="true" />
              </button>

              <button
                type="button"
                onClick={() => onJobTypeChange("OFF_CAMPUS")}
                className={`inline-flex items-center gap-1 sm:gap-1.5 px-2.5 sm:px-3.5 py-1 sm:py-1.5 rounded-full text-xs sm:text-sm font-medium transition-all whitespace-nowrap ${
                  jobType === "OFF_CAMPUS"
                    ? "bg-[#27241D] text-white shadow-xs"
                    : "text-[#56524B] hover:text-[#27241D]"
                }`}
              >
                <span>Off-Campus</span>
                <span
                  className={`px-1.5 py-0.5 rounded-full text-[10px] sm:text-[11px] font-mono ${
                    jobType === "OFF_CAMPUS"
                      ? "bg-white/20 text-white"
                      : "bg-[#EFECE6] text-[#56524B]"
                  }`}
                >
                  {offCampusCount}
                </span>
              </button>
            </div>

            <div className="relative flex-1">
              <Search className="h-4 w-4 text-[#89867E] absolute left-4 top-1/2 -translate-y-1/2 pointer-events-none" />
              <Input
                value={query}
                onChange={(e) => onQueryChange(e.target.value)}
                placeholder="company, role, skill, city..."
                className="pl-11 pr-4 h-11 rounded-full bg-white/95 border-[#DAD6CD] text-sm text-[#27241D] placeholder:text-[#89867E] shadow-xs focus-visible:ring-1 focus-visible:ring-stone-400 focus-visible:border-stone-600"
              />
            </div>
          </div>

          {/* Row 2: Clean Pill Dropdown Filters Directly Below Search Bar (Desktop/Tablet) */}
          <div className="hidden sm:flex flex-wrap items-center gap-2.5">
            <Select value={company} onValueChange={onCompanyChange}>
              <SelectTrigger className="w-auto min-w-[140px] h-9 rounded-full bg-white/95 border-[#DAD6CD] px-3.5 text-xs sm:text-sm font-medium text-[#27241D] shadow-xs">
                <span className="text-[#89867E] mr-1.5 font-normal">Company</span>
                <SelectValue placeholder="Any" />
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="ALL">Any</SelectItem>
                {companyOptions.map((comp) => (
                  <SelectItem key={comp} value={comp}>
                    {comp}
                  </SelectItem>
                ))}
              </SelectContent>
            </Select>

            <Select value={city} onValueChange={onCityChange}>
              <SelectTrigger className="w-auto min-w-[130px] h-9 rounded-full bg-white/95 border-[#DAD6CD] px-3.5 text-xs sm:text-sm font-medium text-[#27241D] shadow-xs">
                <span className="text-[#89867E] mr-1.5 font-normal">City</span>
                <SelectValue placeholder="Any" />
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="ALL">Any</SelectItem>
                {cityOptions.map((c) => (
                  <SelectItem key={c} value={c}>
                    {c}
                  </SelectItem>
                ))}
              </SelectContent>
            </Select>

            <Select value={mode} onValueChange={onModeChange}>
              <SelectTrigger className="w-auto min-w-[130px] h-9 rounded-full bg-white/95 border-[#DAD6CD] px-3.5 text-xs sm:text-sm font-medium text-[#27241D] shadow-xs">
                <span className="text-[#89867E] mr-1.5 font-normal">Mode</span>
                <SelectValue placeholder="Any" />
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="ALL">Any</SelectItem>
                <SelectItem value="REMOTE">Remote</SelectItem>
                <SelectItem value="HYBRID">Hybrid</SelectItem>
                <SelectItem value="ON_SITE">On-site</SelectItem>
              </SelectContent>
            </Select>

            <Select value={sortBy} onValueChange={onSortChange}>
              <SelectTrigger className="w-auto min-w-[140px] h-9 rounded-full bg-white/95 border-[#DAD6CD] px-3.5 text-xs sm:text-sm font-medium text-[#27241D] shadow-xs">
                <span className="text-[#89867E] mr-1.5 font-normal">Sort</span>
                <SelectValue placeholder="Newest" />
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="newest">Newest</SelectItem>
                <SelectItem value="company">Company A–Z</SelectItem>
                <SelectItem value="title">Title A–Z</SelectItem>
              </SelectContent>
            </Select>

            {hasActiveFilter && (
              <Button
                type="button"
                variant="ghost"
                size="sm"
                onClick={onResetFilters}
                className="h-9 rounded-full px-3 text-xs text-[#6F6B63] hover:text-[#27241D] hover:bg-white/70"
              >
                <RotateCcw className="h-3.5 w-3.5 mr-1" />
                Reset
              </Button>
            )}
          </div>
        </div>
      </div>
    </header>
  );
}
