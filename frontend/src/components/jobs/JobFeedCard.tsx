import { Bookmark, ArrowUpRight, CheckCircle2 } from "lucide-react";
import { Card, CardContent, CardFooter, CardHeader } from "@/components/ui/card";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";

export interface JobCardItem {
  id: string;
  companyName: string;
  title: string;
  description: string;
  location: string;
  workArrangement: "REMOTE" | "HYBRID" | "ON_SITE";
  employmentType: "FULL_TIME" | "PART_TIME" | "INTERNSHIP" | "CONTRACT";
  seniorityLevel: "ENTRY_LEVEL" | "MID_LEVEL" | "SENIOR";
  compensationLabel?: string;
  postedAgo: string;
  matchScore?: number;
  eligibilityStatus?: "ELIGIBLE" | "UNCERTAIN" | "INELIGIBLE";
  skills?: string[];
  saved?: boolean;
}

interface JobFeedCardProps {
  job: JobCardItem;
  layout?: "grid" | "list";
  onToggleSave?: (jobId: string) => void;
  onViewDetails?: (jobId: string) => void;
}

const LEVEL_STYLES: Record<JobCardItem["seniorityLevel"], { label: string; className: string }> = {
  ENTRY_LEVEL: {
    label: "Entry Level",
    className: "bg-[#EEF6FF] text-[#1D4ED8] border-[#BFDBFE] hover:bg-[#EEF6FF]",
  },
  MID_LEVEL: {
    label: "Mid Level",
    className: "bg-[#F5F5FF] text-[#6159D5] border-[#D9D8FF] hover:bg-[#F5F5FF]",
  },
  SENIOR: {
    label: "Senior",
    className: "bg-[#FFF9EB] text-[#9B5A0E] border-[#FFE7B8] hover:bg-[#FFF9EB]",
  },
};

const TYPE_LABELS: Record<JobCardItem["employmentType"], string> = {
  FULL_TIME: "Full Time",
  PART_TIME: "Part Time",
  INTERNSHIP: "Internship",
  CONTRACT: "Contract",
};

export function JobFeedCard({
  job,
  layout = "grid",
  onToggleSave,
  onViewDetails,
}: JobFeedCardProps) {
  const levelStyle = LEVEL_STYLES[job.seniorityLevel];
  const initials = job.companyName
    .split(" ")
    .map((w) => w[0])
    .join("")
    .slice(0, 2)
    .toUpperCase();

  return (
    <Card
      className={`bg-white border-[#E2DFD7] rounded-2xl hover:border-primary/40 transition-colors shadow-[0_1px_2px_rgba(39,36,29,0.03)] flex ${
        layout === "list" ? "flex-col sm:flex-row sm:items-center justify-between" : "flex-col justify-between"
      }`}
    >
      <div className={layout === "list" ? "flex-1" : ""}>
        <CardHeader className="pb-3">
          <div className="flex items-start justify-between gap-3">
            <div className="flex items-center gap-3 min-w-0">
              <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-lg border border-[#E2DFD7] bg-[#FAF8F4] font-heading text-xs font-bold text-[#27241D]">
                {initials}
              </div>
              <div className="min-w-0">
                <p className="text-xs font-medium text-[#6F6B63] truncate">{job.companyName}</p>
                <h3 className="text-base font-heading font-semibold text-[#27241D] leading-snug truncate">
                  {job.title}
                </h3>
              </div>
            </div>

            <Button
              type="button"
              variant="ghost"
              size="icon"
              className="h-8 w-8 shrink-0 text-[#6F6B63] hover:text-primary"
              onClick={() => onToggleSave?.(job.id)}
              aria-label={job.saved ? "Unsave job" : "Save job"}
            >
              <Bookmark className={`h-4 w-4 ${job.saved ? "fill-primary text-primary" : ""}`} />
            </Button>
          </div>
        </CardHeader>

        <CardContent className="pb-3 space-y-3">
          <div className="flex flex-wrap items-center gap-1.5">
            <Badge
              variant="secondary"
              className="bg-[#EFEBE2]/70 text-[#3D3A33] border border-[#DAD6CD] font-medium text-[11px] hover:bg-[#EFEBE2]"
            >
              {TYPE_LABELS[job.employmentType]}
            </Badge>
            <Badge variant="outline" className={`font-medium text-[11px] ${levelStyle.className}`}>
              {levelStyle.label}
            </Badge>
            {job.eligibilityStatus === "ELIGIBLE" && (
              <Badge
                variant="outline"
                className="bg-[#F4FBF2] text-[#214B21] border-[#D2EAC9] font-medium text-[11px] gap-1"
              >
                <CheckCircle2 className="h-3 w-3 text-[#52924F]" />
                Eligible
              </Badge>
            )}
          </div>

          <p className="text-xs text-[#6F6B63] line-clamp-2 leading-relaxed">
            {job.description}
          </p>
        </CardContent>
      </div>

      <CardFooter
        className={`pt-3 border-t border-[#EFEBE2] flex items-center justify-between gap-3 ${
          layout === "list" ? "sm:border-t-0 sm:border-l sm:pl-5 sm:py-4 sm:flex-col sm:items-end" : ""
        }`}
      >
        <div className="flex items-center gap-2 text-xs">
          {job.compensationLabel ? (
            <span className="font-semibold text-[#27241D] font-mono">{job.compensationLabel}</span>
          ) : (
            <span className="text-[#6F6B63]">{job.location}</span>
          )}
          {job.matchScore !== undefined && (
            <Badge variant="outline" className="bg-[#EEF6FF] text-[#1D4ED8] border-[#BFDBFE] font-mono text-[11px]">
              {job.matchScore}% Fit
            </Badge>
          )}
        </div>

        <div className="flex items-center gap-2">
          <span className="text-[11px] text-[#89867E]">{job.postedAgo}</span>
          {onViewDetails && (
            <Button
              type="button"
              variant="ghost"
              size="sm"
              className="h-7 px-2 text-xs text-primary hover:text-primary"
              onClick={() => onViewDetails(job.id)}
            >
              View
              <ArrowUpRight className="h-3.5 w-3.5 ml-0.5" />
            </Button>
          )}
        </div>
      </CardFooter>
    </Card>
  );
}
