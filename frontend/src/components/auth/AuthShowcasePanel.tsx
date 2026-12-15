import { useQuery } from "@tanstack/react-query";
import { Building2, CheckCircle2, ExternalLink, Sparkles } from "lucide-react";
import { Card, CardContent } from "@/components/ui/card";
import { Badge } from "@/components/ui/badge";
import { apiFetch } from "@/lib/api-client";
import type { JobFacetsResponse } from "@/types/api";

export function AuthShowcasePanel() {
  const { data: facets } = useQuery({
    queryKey: ["job-facets"],
    queryFn: () => apiFetch<JobFacetsResponse>("/jobs/facets"),
    staleTime: 60000,
  });

  const openCount = facets?.totalActive
    ? `${facets.totalActive.toLocaleString()}+ open roles`
    : "6,900+ open roles";

  return (
    <aside
      className="relative overflow-hidden lg:col-span-6 bg-[#F3F2FE] lg:border-l border-[#E2DFD7] flex flex-col justify-center px-6 py-12 sm:px-12"
      style={{
        backgroundImage: "radial-gradient(rgba(29, 78, 216, 0.14) 1px, transparent 1px)",
        backgroundSize: "24px 24px",
      }}
    >
      <div className="relative w-full max-w-lg mx-auto space-y-7">
        {/* Live Status Eyebrow */}
        <div className="inline-flex items-center gap-2 rounded-full border border-[#D4D7EA] bg-white px-3.5 py-1.5 shadow-xs">
          <span className="inline-block h-2 w-2 rounded-full bg-emerald-600" aria-hidden="true" />
          <span className="text-xs font-semibold text-[#1A1B23]">{openCount}</span>
          <span className="text-[#C4C5D7]" aria-hidden="true">·</span>
          <span className="font-mono text-[11px] text-[#434655]">Updated every 30m</span>
        </div>

        {/* Editorial Headline */}
        <div className="space-y-3">
          <h2 className="font-heading text-3xl sm:text-4xl font-bold tracking-tight text-[#1A1B23] text-balance">
            Find your next role in one place
          </h2>
          <p className="text-base text-[#434655] leading-relaxed text-pretty">
            Curated internships and full-time openings from company career pages, startups, and global engineering teams.
          </p>
        </div>

        {/* Floating Showcase Cards */}
        <div className="space-y-3 pt-2">
          <Card className="bg-white/95 border-[#D8DBF0] rounded-2xl shadow-[0_16px_36px_-12px_rgba(0,55,176,0.12)]">
            <CardContent className="p-4 flex items-center justify-between gap-3">
              <div className="flex items-center gap-3 min-w-0">
                <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-xl bg-[#EEF2FF] text-[#1D4ED8] font-heading font-bold text-sm">
                  S
                </div>
                <div className="min-w-0">
                  <p className="text-sm font-semibold text-[#1A1B23] truncate">
                    Software Engineer, Backend Infrastructure
                  </p>
                  <p className="text-xs text-[#434655] truncate">
                    Stripe · Bengaluru / Remote · Full-time
                  </p>
                </div>
              </div>
              <Badge className="bg-[#EEF6FF] text-[#1D4ED8] border border-[#BFDBFE] hover:bg-[#EEF6FF] shrink-0">
                Direct ATS
              </Badge>
            </CardContent>
          </Card>

          <Card className="bg-white/95 border-[#D8DBF0] rounded-2xl shadow-[0_16px_36px_-12px_rgba(0,55,176,0.10)] sm:ml-6">
            <CardContent className="p-4 flex items-center justify-between gap-3">
              <div className="flex items-center gap-3 min-w-0">
                <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-xl bg-[#EEF2FF] text-[#1D4ED8] font-heading font-bold text-sm">
                  A
                </div>
                <div className="min-w-0">
                  <p className="text-sm font-semibold text-[#1A1B23] truncate">
                    AI Research &amp; Systems Intern
                  </p>
                  <p className="text-xs text-[#434655] truncate">
                    Anthropic · Internship · Verified Career Link
                  </p>
                </div>
              </div>
              <ExternalLink className="h-4 w-4 text-[#1D4ED8] shrink-0" />
            </CardContent>
          </Card>

          <div className="grid grid-cols-2 gap-3 pt-1">
            <Card className="bg-white/90 border-[#D8DBF0] rounded-xl shadow-none">
              <CardContent className="p-3.5 flex items-center gap-2.5">
                <Building2 className="h-4 w-4 text-[#1D4ED8] shrink-0" />
                <div>
                  <p className="text-sm font-bold text-[#1A1B23]">1,218+</p>
                  <p className="text-[11px] text-[#434655]">Registered Companies</p>
                </div>
              </CardContent>
            </Card>
            <Card className="bg-white/90 border-[#D8DBF0] rounded-xl shadow-none">
              <CardContent className="p-3.5 flex items-center gap-2.5">
                <CheckCircle2 className="h-4 w-4 text-emerald-600 shrink-0" />
                <div>
                  <p className="text-sm font-bold text-[#1A1B23]">Zero Spam</p>
                  <p className="text-[11px] text-[#434655]">Direct Career Links</p>
                </div>
              </CardContent>
            </Card>
          </div>
        </div>

        <div className="flex items-center gap-2 text-xs text-[#434655]">
          <Sparkles className="h-3.5 w-3.5 text-[#1D4ED8]" />
          <span>Autonomous 30-minute ingestion across 150+ official ATS boards</span>
        </div>
      </div>
    </aside>
  );
}
