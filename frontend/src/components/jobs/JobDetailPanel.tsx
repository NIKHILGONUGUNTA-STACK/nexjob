import { useState } from "react";
import { Bookmark, ExternalLink, MapPin, Briefcase, Banknote, Clock } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Badge } from "@/components/ui/badge";
import { Separator } from "@/components/ui/separator";
import { Dialog, DialogContent, DialogTitle } from "@/components/ui/dialog";
import type { CanonicalJobListing } from "@/types/api";

interface JobDetailPanelProps {
  job: CanonicalJobListing | null;
  saved?: boolean;
  onBack: () => void;
  onToggleSave?: (jobId: string) => void;
}

export function JobDetailPanel({ job, saved = false, onBack, onToggleSave }: JobDetailPanelProps) {
  const [logoError, setLogoError] = useState(false);

  if (!job) {
    return null;
  }

  const initials = job.companyName
    .split(" ")
    .map((w) => w[0])
    .join("")
    .slice(0, 2)
    .toUpperCase();

  const experienceText = job.experienceLabel?.trim() ? job.experienceLabel : "Not mentioned";
  const salaryText = job.salaryLabel?.trim() ? job.salaryLabel : "Not mentioned";

  return (
    <Dialog open={!!job} onOpenChange={(open) => { if (!open) onBack(); }}>
      <DialogContent className="max-w-3xl max-h-[86vh] overflow-y-auto p-0 bg-white/95 backdrop-blur-xl border border-stone-300/75 shadow-[0_24px_64px_rgba(28,25,23,0.14)] rounded-2xl">
        <DialogTitle className="sr-only">{job.title} at {job.companyName}</DialogTitle>
        {/* Top Action Bar */}
        <div className="sticky top-0 z-10 flex flex-wrap items-center justify-between gap-3 px-6 py-4 pr-12 border-b border-stone-200/80 bg-stone-50/85 backdrop-blur-md">
          <div className="flex items-center gap-2 text-xs font-medium text-stone-500">
            <span className="truncate max-w-[260px]">{job.companyName}</span>
            <span>·</span>
            <span>{job.location || "India"}</span>
          </div>

          <div className="flex items-center gap-2.5">
            <Button
              type="button"
              variant="outline"
              size="sm"
              onClick={() => onToggleSave?.(job.id)}
              className="rounded-xl bg-white/75 hover:bg-white backdrop-blur-sm border-stone-300/80 text-stone-800"
            >
              <Bookmark className={`h-4 w-4 mr-1.5 ${saved ? "fill-primary text-primary" : ""}`} />
              {saved ? "Saved" : "Save"}
            </Button>
            <Button
              asChild
              size="sm"
              className="rounded-xl px-4 font-medium bg-stone-900/85 hover:bg-stone-900 text-white backdrop-blur-md border border-stone-700/30 shadow-sm"
            >
              <a href={job.applyUrl} target="_blank" rel="noopener noreferrer">
                Apply on Career Page
                <ExternalLink className="h-3.5 w-3.5 ml-1.5" />
              </a>
            </Button>
          </div>
        </div>

      {/* Full Expanded Job Content */}
      <div className="p-6 sm:p-8 space-y-6">
        <div className="flex flex-col sm:flex-row sm:items-start gap-4">
          <div className="flex h-14 w-14 shrink-0 items-center justify-center rounded-2xl border border-[#E2DFD7] bg-[#FAF8F4] overflow-hidden">
            {job.companyLogoUrl && !logoError ? (
              <img
                src={job.companyLogoUrl}
                alt={`${job.companyName} logo`}
                className="h-9 w-9 object-contain"
                onError={() => setLogoError(true)}
              />
            ) : (
              <span className="font-heading text-base font-bold text-[#27241D]">{initials}</span>
            )}
          </div>

          <div className="space-y-1.5">
            <div className="flex flex-wrap items-center gap-2">
              <span className="text-sm font-semibold text-[#56524B]">{job.companyName}</span>
              <Badge variant="outline" className="bg-[#FAF8F4] text-[#6F6B63] border-[#DAD6CD] text-[11px]">
                {job.companyCategory.replace(/_/g, " ")}
              </Badge>
              {job.programStatus === "LIVE" && (
                <Badge variant="outline" className="bg-emerald-50 text-emerald-700 border-emerald-200 text-[11px] font-semibold">
                  ● Live
                </Badge>
              )}
              {job.programStatus === "NOT_STARTED" && (
                <Badge variant="outline" className="bg-[#F5F4F0] text-[#56524B] border-[#DAD6CD] text-[11px]">
                  Not Started · {job.tentativeWindow || "Check Official Portal"}
                </Badge>
              )}
            </div>
            <h2 className="text-2xl sm:text-3xl font-heading font-bold tracking-tight text-[#27241D]">
              {job.title}
            </h2>
          </div>
        </div>

        {/* Key Facts Grid */}
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-3">
          <MetaBox icon={<MapPin className="h-4 w-4 text-primary" />} label="Location" value={job.location || "Not mentioned"} />
          <MetaBox icon={<Briefcase className="h-4 w-4 text-[#6159D5]" />} label="Experience" value={experienceText} />
          <MetaBox icon={<Banknote className="h-4 w-4 text-[#52924F]" />} label="Compensation" value={salaryText} />
          <MetaBox
            icon={<Clock className="h-4 w-4 text-[#9B5A0E]" />}
            label="Type & Mode"
            value={`${job.employmentType.replace(/_/g, " ")} · ${job.workArrangement.replace(/_/g, " ")}`}
          />
        </div>

        {/* Skills */}
        {job.skills && job.skills.length > 0 && (
          <div className="space-y-2.5">
            <h3 className="text-xs font-semibold uppercase tracking-wider text-[#6F6B63]">
              Extracted Skills &amp; Stack
            </h3>
            <div className="flex flex-wrap gap-2">
              {job.skills.map((skill) => (
                <Badge
                  key={skill}
                  variant="secondary"
                  className="bg-[#EEF6FF] text-[#1D4ED8] border border-[#BFDBFE] font-medium px-3 py-1 rounded-full"
                >
                  {skill}
                </Badge>
              ))}
            </div>
          </div>
        )}

        {/* Extracted Requirements */}
        {job.requirements && job.requirements.length > 0 && (
          <div className="space-y-2">
            <h3 className="text-xs font-semibold uppercase tracking-wider text-[#6F6B63]">
              Normalized Requirements &amp; Eligibility
            </h3>
            <ul className="space-y-1.5 text-sm text-[#3D3A33] list-disc pl-5">
              {job.requirements.map((req, idx) => (
                <li key={idx}>{req}</li>
              ))}
            </ul>
          </div>
        )}

        <Separator className="bg-[#EFEBE2]" />

        {/* Complete Job Description */}
        <div className="space-y-3">
          <h3 className="text-base font-heading font-semibold text-[#27241D]">
            Complete Job Description
          </h3>
          <div className="text-sm text-[#3D3A33] leading-7 whitespace-pre-line">
            {job.descriptionClean || "Full description is available on the official company career page."}
          </div>
        </div>

        <Separator className="bg-[#EFEBE2]" />

        {/* Bottom CTA */}
        <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 pt-2">
          <div className="text-xs text-[#6F6B63]">
            Last verified by NexJob background agent on{" "}
            <span className="font-mono font-medium text-[#27241D]">
              {new Date(job.lastSeenAt).toLocaleString()}
            </span>
          </div>
          <Button
            asChild
            size="lg"
            className="rounded-xl px-6 font-medium bg-stone-900/85 hover:bg-stone-900 text-white backdrop-blur-md border border-stone-700/30 shadow-sm"
          >
            <a href={job.applyUrl} target="_blank" rel="noopener noreferrer">
              Apply on {job.companyName} Careers
              <ExternalLink className="h-4 w-4 ml-2" />
            </a>
          </Button>
        </div>
      </div>
      </DialogContent>
    </Dialog>
  );
}

function MetaBox({ icon, label, value }: { icon: React.ReactNode; label: string; value: string }) {
  return (
    <div className="rounded-xl border border-[#EFEBE2] bg-[#FAF8F4]/70 p-3 space-y-1">
      <div className="flex items-center gap-1.5 text-[11px] font-medium uppercase tracking-wider text-[#6F6B63]">
        {icon}
        <span>{label}</span>
      </div>
      <div className="text-sm font-semibold text-[#27241D] truncate" title={value}>
        {value}
      </div>
    </div>
  );
}
