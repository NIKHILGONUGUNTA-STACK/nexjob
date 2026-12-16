import { useState } from "react";
import { Bookmark, ExternalLink, MapPin, Briefcase, Banknote } from "lucide-react";
import { Card, CardContent, CardFooter, CardHeader } from "@/components/ui/card";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import type { CanonicalJobListing } from "@/types/api";

interface JobFeedCardProps {
  job: CanonicalJobListing;
  layout?: "grid" | "list";
  saved?: boolean;
  onToggleSave?: (jobId: string) => void;
  onSelect?: (job: CanonicalJobListing) => void;
}

const TYPE_LABELS: Record<string, string> = {
  FULL_TIME: "Full Time",
  PART_TIME: "Part Time",
  INTERNSHIP: "Internship",
  CONTRACT: "Contract",
};

const MODE_LABELS: Record<string, string> = {
  REMOTE: "Remote",
  HYBRID: "Hybrid",
  ON_SITE: "On-site",
};

export function JobFeedCard({
  job,
  layout = "grid",
  saved = false,
  onToggleSave,
  onSelect,
}: JobFeedCardProps) {
  const [logoError, setLogoError] = useState(false);

  const initials = job.companyName
    .split(" ")
    .map((w) => w[0])
    .join("")
    .slice(0, 2)
    .toUpperCase();

  const experienceText = job.experienceLabel?.trim() ? job.experienceLabel : "Not mentioned";
  const salaryText = job.salaryLabel?.trim() ? job.salaryLabel : "Not mentioned";

  return (
    <Card
      onClick={() => onSelect?.(job)}
      className={`cursor-pointer bg-white/90 backdrop-blur-sm border border-stone-300/70 rounded-2xl shadow-[0_2px_12px_rgba(28,25,23,0.04)] hover:border-stone-400/90 hover:bg-white hover:shadow-[0_10px_28px_rgba(28,25,23,0.08)] transition-all duration-200 flex ${
        layout === "list" ? "flex-col sm:flex-row sm:items-center justify-between" : "flex-col justify-between"
      }`}
    >
      <div className={layout === "list" ? "flex-1 min-w-0" : ""}>
        <CardHeader className="pb-2.5">
          <div className="flex items-start justify-between gap-3">
            <div className="flex items-center gap-3 min-w-0">
              <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-xl border border-[#E2DFD7] bg-[#FAF8F4] overflow-hidden">
                {job.companyLogoUrl && !logoError ? (
                  <img
                    src={job.companyLogoUrl}
                    alt={`${job.companyName} logo`}
                    className="h-6 w-6 object-contain"
                    onError={() => setLogoError(true)}
                  />
                ) : (
                  <span className="font-heading text-xs font-bold text-[#27241D]">{initials}</span>
                )}
              </div>
              <div className="min-w-0">
                <p className="text-xs font-medium text-[#6F6B63] truncate">{job.companyName}</p>
                <h3 className="text-base font-heading font-semibold text-[#27241D] leading-snug line-clamp-1">
                  {job.title}
                </h3>
              </div>
            </div>

            <Button
              type="button"
              variant="ghost"
              size="icon"
              className="h-8 w-8 shrink-0 rounded-xl bg-stone-100/70 hover:bg-stone-200/80 backdrop-blur-sm border border-stone-200/80 text-stone-600 hover:text-stone-900"
              onClick={(e) => {
                e.stopPropagation();
                onToggleSave?.(job.id);
              }}
              aria-label={saved ? "Unsave job" : "Save job"}
            >
              <Bookmark className={`h-4 w-4 ${saved ? "fill-primary text-primary" : ""}`} />
            </Button>
          </div>
        </CardHeader>

        <CardContent className="pb-3 space-y-3">
          {/* Core Meta Row: Type, Work Mode, Experience */}
          <div className="flex flex-wrap items-center gap-1.5">
            <Badge
              variant="secondary"
              className="bg-[#EFEBE2]/70 text-[#3D3A33] border border-[#DAD6CD] font-medium text-[11px]"
            >
              {TYPE_LABELS[job.employmentType] || job.employmentType}
            </Badge>
            <Badge
              variant="outline"
              className="bg-[#EEF6FF] text-[#1D4ED8] border-[#BFDBFE] font-medium text-[11px]"
            >
              {MODE_LABELS[job.workArrangement] || job.workArrangement}
            </Badge>
            <Badge
              variant="outline"
              className="bg-[#F5F5FF] text-[#6159D5] border-[#D9D8FF] font-medium text-[11px] gap-1"
            >
              <Briefcase className="h-3 w-3" />
              Exp: {experienceText}
            </Badge>
            {job.hiringTrack && job.hiringTrack !== "REGULAR" && (
              <Badge
                variant="outline"
                className="bg-[#FFFBEB] text-[#B45309] border-[#FDE68A] font-medium text-[11px]"
              >
                {job.hiringTrack === "HACKATHON" ? "Hackathon" : "Off-Campus"}
              </Badge>
            )}
            {job.programStatus === "LIVE" && (
              <Badge
                variant="outline"
                className="bg-emerald-50 text-emerald-700 border-emerald-200 font-semibold text-[11px]"
              >
                ● Live
              </Badge>
            )}
            {job.programStatus === "NOT_STARTED" && (
              <Badge
                variant="outline"
                className="bg-[#F5F4F0] text-[#56524B] border-[#DAD6CD] font-medium text-[11px]"
              >
                Not Started
              </Badge>
            )}
          </div>

          {job.tentativeWindow && (
            <p className="text-[11px] font-medium text-[#56524B] bg-[#FAF8F4] border border-[#E2DFD7] rounded-lg px-2.5 py-1 inline-block">
              {job.tentativeWindow}
            </p>
          )}

          {/* Skills Pills */}
          {job.skills && job.skills.length > 0 && (
            <div className="flex flex-wrap gap-1.5">
              {job.skills.slice(0, 4).map((skill) => (
                <span
                  key={skill}
                  className="px-2 py-0.5 rounded-md bg-[#FAF8F4] border border-[#E2DFD7] text-[11px] font-medium text-[#3D3A33]"
                >
                  {skill}
                </span>
              ))}
              {job.skills.length > 4 && (
                <span className="px-1.5 py-0.5 text-[11px] text-[#89867E] font-mono">
                  +{job.skills.length - 4}
                </span>
              )}
            </div>
          )}

          {/* Short JD Excerpt */}
          <p className="text-xs text-[#6F6B63] line-clamp-2 leading-relaxed">
            {job.descriptionClean || "Click card to view full job description."}
          </p>

          {/* Location & Salary */}
          <div className="flex flex-wrap items-center gap-x-4 gap-y-1 text-xs text-[#56524B]">
            <span className="inline-flex items-center gap-1 truncate max-w-[180px]">
              <MapPin className="h-3.5 w-3.5 text-[#89867E] shrink-0" />
              <span className="truncate">{job.location || "Not mentioned"}</span>
            </span>
            <span className="inline-flex items-center gap-1 font-mono text-[11px]">
              <Banknote className="h-3.5 w-3.5 text-[#89867E] shrink-0" />
              {salaryText}
            </span>
          </div>
        </CardContent>
      </div>

      <CardFooter
        className={`pt-3 border-t border-stone-200/70 bg-stone-50/40 rounded-b-2xl flex items-center justify-between gap-2 ${
          layout === "list" ? "sm:border-t-0 sm:border-l sm:rounded-b-none sm:rounded-r-2xl sm:pl-5 sm:py-4 sm:flex-col sm:items-end" : ""
        }`}
      >
        <span className="text-[11px] text-stone-500">
          Updated {formatRelativeTime(job.lastSeenAt)}
        </span>

        <Button
          asChild
          size="sm"
          className="h-8 rounded-xl px-4 text-xs font-medium bg-stone-900/85 hover:bg-stone-900 text-white backdrop-blur-md border border-stone-700/30 shadow-[0_2px_8px_rgba(28,25,23,0.12)] transition-all"
          onClick={(e) => e.stopPropagation()}
        >
          <a href={job.applyUrl} target="_blank" rel="noopener noreferrer">
            Apply
            <ExternalLink className="h-3 w-3 ml-1.5" />
          </a>
        </Button>
      </CardFooter>
    </Card>
  );
}

function formatRelativeTime(iso: string): string {
  const diffMs = Date.now() - new Date(iso).getTime();
  const mins = Math.max(1, Math.floor(diffMs / 60000));
  if (mins < 60) return `${mins}m ago`;
  const hrs = Math.floor(mins / 60);
  if (hrs < 24) return `${hrs}h ago`;
  return `${Math.floor(hrs / 24)}d ago`;
}
