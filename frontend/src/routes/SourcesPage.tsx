import { useState } from "react";
import { useQuery, useMutation, useQueryClient } from "@tanstack/react-query";
import { RefreshCw, ExternalLink, Search, CheckCircle2, AlertCircle } from "lucide-react";
import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/components/ui/tabs";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select";
import { apiFetch, ApiError } from "@/lib/api-client";
import { useAuthStore } from "@/stores/auth-store";
import type { CompanyRegistryItem, JobSourceItem, SyncResult } from "@/types/api";

export function SourcesPage() {
  const queryClient = useQueryClient();
  const isAuthenticated = useAuthStore((s) => s.isAuthenticated);
  const [companySearch, setCompanySearch] = useState("");
  const [categoryFilter, setCategoryFilter] = useState("ALL");
  const [priorityFilter, setPriorityFilter] = useState("ALL");
  const [visibleCount, setVisibleCount] = useState(60);
  const [syncMessage, setSyncMessage] = useState<string | null>(null);
  const [syncError, setSyncError] = useState<string | null>(null);

  const { data: sources = [], isLoading: loadingSources } = useQuery({
    queryKey: ["job-sources"],
    queryFn: () => apiFetch<JobSourceItem[]>("/sources"),
  });

  const { data: companies = [], isLoading: loadingCompanies } = useQuery({
    queryKey: ["company-registry", categoryFilter, priorityFilter, companySearch],
    queryFn: () => {
      const params = new URLSearchParams();
      if (categoryFilter !== "ALL") params.set("category", categoryFilter);
      if (priorityFilter !== "ALL") params.set("priority", priorityFilter);
      if (companySearch.trim()) params.set("q", companySearch.trim());
      return apiFetch<CompanyRegistryItem[]>(`/sources/companies?${params.toString()}`);
    },
  });

  const syncMutation = useMutation({
    mutationFn: (sourceId: string) =>
      apiFetch<SyncResult>(`/sources/${sourceId}/sync`, { method: "POST" }),
    onSuccess: (res) => {
      setSyncError(null);
      if (res.status === "HEALTHY") {
        setSyncMessage(
          `Synced ${res.sourceName}: ${res.fetchedCount} active (${res.insertedCount} new, ${res.updatedCount} updated, ${res.expiredCount} expired).`
        );
      } else {
        setSyncError(`Sync degraded for ${res.sourceName}: ${res.errorMessage}`);
      }
      queryClient.invalidateQueries({ queryKey: ["job-sources"] });
      queryClient.invalidateQueries({ queryKey: ["harvested-jobs"] });
    },
    onError: (err) => {
      setSyncMessage(null);
      if (err instanceof ApiError && (err.status === 401 || err.status === 403)) {
        setSyncError("Please sign in first to trigger a manual source sync.");
      } else {
        setSyncError(err instanceof Error ? err.message : "Failed to trigger sync.");
      }
    },
  });

  return (
    <div className="container max-w-6xl py-10 space-y-6">
      <div className="flex flex-col sm:flex-row sm:items-end justify-between gap-4">
        <div>
          <p className="text-xs font-medium uppercase tracking-wider text-primary mb-1">
            System A · Background Intelligence
          </p>
          <h1 className="text-3xl font-heading font-bold tracking-tight text-[#27241D]">
            Company &amp; Job-Source Registry
          </h1>
          <p className="text-sm text-[#6F6B63] mt-1">
            Autonomous agent checks enabled ATS sources every 60 minutes, updates active roles, and expires closed listings.
          </p>
        </div>
        <Badge variant="outline" className="w-fit rounded-full bg-white border-[#DAD6CD] text-[#27241D] py-1.5 px-3 font-mono text-xs">
          {companies.length} Companies · {sources.length} Live ATS Feeds
        </Badge>
      </div>

      {syncMessage && (
        <div className="p-3.5 rounded-xl bg-[#F4FBF2] border border-[#D2EAC9] text-[#214B21] text-sm flex items-center gap-2">
          <CheckCircle2 className="h-4 w-4 text-[#52924F] shrink-0" />
          <span>{syncMessage}</span>
        </div>
      )}

      {syncError && (
        <div className="p-3.5 rounded-xl bg-rose-50 border border-rose-200 text-rose-800 text-sm flex items-center gap-2">
          <AlertCircle className="h-4 w-4 text-rose-600 shrink-0" />
          <span>{syncError}</span>
        </div>
      )}

      <Tabs defaultValue="sources" className="w-full">
        <TabsList className="bg-[#EFEBE2]/80 p-1 rounded-xl">
          <TabsTrigger value="sources" className="rounded-lg data-[state=active]:bg-white data-[state=active]:text-[#27241D]">
            Live ATS Sources ({sources.length})
          </TabsTrigger>
          <TabsTrigger value="companies" className="rounded-lg data-[state=active]:bg-white data-[state=active]:text-[#27241D]">
            Company Directory ({companies.length})
          </TabsTrigger>
        </TabsList>

        <TabsContent value="sources" className="mt-6">
          <Card className="bg-white border-[#E2DFD7] rounded-2xl shadow-none">
            <CardHeader>
              <CardTitle className="text-lg">Connected ATS Job Boards</CardTitle>
              <CardDescription>
                {isAuthenticated
                  ? "Click 'Sync Now' to harvest live roles immediately, or let the 60-minute scheduler run automatically."
                  : "Sign in to trigger manual syncs. Background 60-minute sync runs automatically."}
              </CardDescription>
            </CardHeader>
            <CardContent className="space-y-3">
              {loadingSources ? (
                <p className="text-sm text-[#6F6B63]">Loading sources...</p>
              ) : (
                sources.map((src) => (
                  <div
                    key={src.id}
                    className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 p-4 rounded-xl border border-[#EFEBE2] bg-[#FAF8F4]/50"
                  >
                    <div className="flex items-center gap-3 min-w-0">
                      <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-xl border border-[#E2DFD7] bg-white overflow-hidden">
                        {src.companyLogoUrl ? (
                          <img src={src.companyLogoUrl} alt={src.companyName} className="h-6 w-6 object-contain" />
                        ) : (
                          <span className="text-xs font-bold">{src.companyName.slice(0, 2).toUpperCase()}</span>
                        )}
                      </div>
                      <div className="min-w-0">
                        <div className="flex items-center gap-2 flex-wrap">
                          <span className="font-heading font-semibold text-sm text-[#27241D]">{src.name}</span>
                          <Badge variant="outline" className="text-[10px] font-mono bg-white border-[#DAD6CD]">
                            {src.atsProvider} · {src.atsCompanySlug}
                          </Badge>
                          <Badge
                            variant="outline"
                            className={`text-[10px] font-mono ${
                              src.syncStatus === "HEALTHY"
                                ? "bg-[#F4FBF2] text-[#214B21] border-[#D2EAC9]"
                                : src.syncStatus === "DEGRADED"
                                ? "bg-rose-50 text-rose-700 border-rose-200"
                                : "bg-white text-[#6F6B63] border-[#DAD6CD]"
                            }`}
                          >
                            {src.syncStatus}
                          </Badge>
                        </div>
                        <p className="text-xs text-[#6F6B63] mt-0.5">
                          Active jobs: <span className="font-mono font-semibold text-[#27241D]">{src.activeJobCount}</span> · Every {src.syncIntervalMinutes}m
                          {src.lastSuccessfulSyncAt && ` · Last sync ${new Date(src.lastSuccessfulSyncAt).toLocaleTimeString()}`}
                        </p>
                      </div>
                    </div>

                    <Button
                      size="sm"
                      variant="outline"
                      className="rounded-xl bg-white border-[#DAD6CD] shrink-0"
                      disabled={syncMutation.isPending}
                      onClick={() => syncMutation.mutate(src.id)}
                    >
                      <RefreshCw className={`h-3.5 w-3.5 mr-1.5 ${syncMutation.isPending ? "animate-spin" : ""}`} />
                      Sync Now
                    </Button>
                  </div>
                ))
              )}
            </CardContent>
          </Card>
        </TabsContent>

        <TabsContent value="companies" className="mt-6 space-y-4">
          <div className="grid grid-cols-1 sm:grid-cols-12 gap-3">
            <div className="sm:col-span-6 relative">
              <Search className="h-4 w-4 text-[#89867E] absolute left-3 top-1/2 -translate-y-1/2" />
              <Input
                value={companySearch}
                onChange={(e) => setCompanySearch(e.target.value)}
                placeholder="Search company or hiring city (e.g. Bengaluru, Stripe, AI)..."
                className="pl-9 rounded-xl bg-white border-[#DAD6CD]"
              />
            </div>
            <div className="sm:col-span-3">
              <Select value={categoryFilter} onValueChange={setCategoryFilter}>
                <SelectTrigger className="rounded-xl bg-white border-[#DAD6CD]">
                  <SelectValue placeholder="Category" />
                </SelectTrigger>
                <SelectContent>
                  <SelectItem value="ALL">All Categories</SelectItem>
                  <SelectItem value="GLOBAL_MNC">Global MNCs</SelectItem>
                  <SelectItem value="INDIAN_IT_SERVICES">Indian IT Services</SelectItem>
                  <SelectItem value="INDIAN_PRODUCT">Indian Product</SelectItem>
                  <SelectItem value="INDIAN_STARTUP">Indian Startups</SelectItem>
                  <SelectItem value="AI_ML">AI &amp; ML Infra</SelectItem>
                  <SelectItem value="CLOUD_DEVOPS">Cloud &amp; DevTools</SelectItem>
                  <SelectItem value="OTHER_GCC">GCCs &amp; Sectors</SelectItem>
                </SelectContent>
              </Select>
            </div>
            <div className="sm:col-span-3">
              <Select value={priorityFilter} onValueChange={setPriorityFilter}>
                <SelectTrigger className="rounded-xl bg-white border-[#DAD6CD]">
                  <SelectValue placeholder="Priority" />
                </SelectTrigger>
                <SelectContent>
                  <SelectItem value="ALL">All Priorities</SelectItem>
                  <SelectItem value="P0">P0 · Must-Have</SelectItem>
                  <SelectItem value="P1">P1 · High-Value</SelectItem>
                  <SelectItem value="P2">P2 · Growth &amp; Startups</SelectItem>
                  <SelectItem value="P3">P3 · Emerging</SelectItem>
                </SelectContent>
              </Select>
            </div>
          </div>

          {loadingCompanies ? (
            <p className="text-sm text-[#6F6B63]">Loading company directory...</p>
          ) : (
            <div className="space-y-4">
              <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-3">
                {companies.slice(0, visibleCount).map((co) => (
                  <Card key={co.id} className="bg-white border-[#E2DFD7] rounded-2xl shadow-none">
                    <CardContent className="p-4 flex items-start justify-between gap-3">
                      <div className="flex items-start gap-3 min-w-0">
                        <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-xl border border-[#E2DFD7] bg-[#FAF8F4] overflow-hidden">
                          {co.logoUrl ? (
                            <img src={co.logoUrl} alt={co.name} className="h-6 w-6 object-contain" />
                          ) : (
                            <span className="text-xs font-bold">{co.name.slice(0, 2).toUpperCase()}</span>
                          )}
                        </div>
                        <div className="min-w-0 space-y-1">
                          <div className="flex items-center gap-1.5">
                            <span className="font-heading font-semibold text-sm text-[#27241D] truncate">
                              {co.name}
                            </span>
                            <Badge variant="outline" className="text-[10px] font-mono bg-[#EEF6FF] text-[#1D4ED8] border-[#BFDBFE]">
                              {co.priority}
                            </Badge>
                          </div>
                          <p className="text-[11px] text-[#6F6B63] truncate">
                            {co.companyType.replace(/_/g, " ")} · {co.companyStage.replace(/_/g, " ")}
                          </p>
                          {co.hiringCities && (
                            <p className="text-[11px] text-[#89867E] truncate">{co.hiringCities}</p>
                          )}
                        </div>
                      </div>
                      {co.careersUrl && (
                        <Button asChild variant="ghost" size="icon" className="h-8 w-8 shrink-0 rounded-lg text-[#6F6B63]">
                          <a href={co.careersUrl} target="_blank" rel="noopener noreferrer" aria-label={`${co.name} careers`}>
                            <ExternalLink className="h-3.5 w-3.5" />
                          </a>
                        </Button>
                      )}
                    </CardContent>
                  </Card>
                ))}
              </div>
              {visibleCount < companies.length && (
                <div className="flex justify-center pt-2">
                  <Button
                    type="button"
                    variant="outline"
                    onClick={() => setVisibleCount((c) => c + 60)}
                    className="rounded-full bg-white border-[#DAD6CD] px-6"
                  >
                    Show more ({companies.length - visibleCount} remaining)
                  </Button>
                </div>
              )}
            </div>
          )}
        </TabsContent>
      </Tabs>
    </div>
  );
}
