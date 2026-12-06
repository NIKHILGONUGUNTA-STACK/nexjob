import { useState } from "react";
import { BrowserRouter, Routes, Route, Link } from "react-router-dom";
import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardDescription, CardFooter, CardHeader, CardTitle } from "@/components/ui/card";
import { Badge } from "@/components/ui/badge";
import { Separator } from "@/components/ui/separator";
import { Navbar } from "@/components/common/Navbar";
import { AuthGuard } from "@/components/common/AuthGuard";
import { LoginPage } from "@/routes/LoginPage";
import { RegisterPage } from "@/routes/RegisterPage";
import { ProfilePage } from "@/routes/ProfilePage";
import { useAuthStore } from "@/stores/auth-store";
import { Activity, Database, CheckCircle2, ShieldCheck, ArrowRight, Sparkles } from "lucide-react";

const queryClient = new QueryClient();

function WorkbenchHomePage() {
  const isAuthenticated = useAuthStore((state) => state.isAuthenticated);
  const [backendStatus, setBackendStatus] = useState<string>("Ready to verify live Spring Boot + Python bridge");
  const [isHealthy, setIsHealthy] = useState<boolean | null>(null);
  const [isLoading, setIsLoading] = useState<boolean>(false);

  const checkBackendHealth = async () => {
    setIsLoading(true);
    try {
      const apiBase = import.meta.env.VITE_API_BASE_URL || "http://localhost:8085/api/v1";
      const response = await fetch(`${apiBase}/health/interservice`);
      if (response.ok) {
        const data = await response.json();
        setIsHealthy(true);
        setBackendStatus(`Spring Boot: ${data.details?.springBoot || "UP"} · Python Intelligence: ${data.details?.pythonIntelligence?.status || "UP"}`);
      } else {
        setIsHealthy(false);
        setBackendStatus(`HTTP ${response.status}: Backend responded with degraded state`);
      }
    } catch {
      setIsHealthy(false);
      setBackendStatus("Backend unreachable — ensure Docker Compose services are running");
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <main className="flex-1 container py-12 max-w-6xl">
      <div className="flex flex-col gap-10">
        {/* Editorial Hero Section */}
        <section className="flex flex-col lg:flex-row lg:items-center justify-between gap-8 pb-2">
          <div className="max-w-2xl space-y-4">
            <Badge
              variant="secondary"
              className="bg-indigo-50 text-indigo-700 border border-indigo-200 font-medium px-3 py-1"
            >
              <Sparkles className="h-3.5 w-3.5 mr-1.5" />
              Phase 2 Active · Auth &amp; Candidate OS
            </Badge>
            <h1 className="text-3xl sm:text-4xl lg:text-5xl font-heading font-bold tracking-tight text-slate-900 leading-[1.15]">
              Your Career OS, powered by autonomous job intelligence.
            </h1>
            <p className="text-base text-slate-600 leading-relaxed">
              NexJob continuously harvests, normalizes, and deduplicates opportunities in the background—so you get instant catalogue search, explainable eligibility, and a human-in-the-loop Career Agent.
            </p>
            <div className="flex flex-wrap items-center gap-3 pt-2">
              {isAuthenticated ? (
                <Button asChild size="lg" className="shadow-sm">
                  <Link to="/profile">
                    Open Career Profile
                    <ArrowRight className="h-4 w-4 ml-2" />
                  </Link>
                </Button>
              ) : (
                <>
                  <Button asChild size="lg" className="shadow-sm">
                    <Link to="/register">
                      Get started in 30s
                      <ArrowRight className="h-4 w-4 ml-2" />
                    </Link>
                  </Button>
                  <Button asChild variant="outline" size="lg" className="bg-white">
                    <Link to="/login">Sign in</Link>
                  </Button>
                </>
              )}
            </div>
          </div>

          {/* Simple 3-Step Onboarding Preview */}
          <Card className="w-full lg:w-80 shrink-0 bg-white border-slate-200 shadow-[0_1px_3px_rgba(15,23,42,0.05)]">
            <CardHeader className="pb-3">
              <CardTitle className="text-sm font-semibold uppercase tracking-wider text-slate-500">
                Simple Onboarding
              </CardTitle>
              <CardDescription className="text-slate-900 font-medium">
                Ready in 3 quick steps
              </CardDescription>
            </CardHeader>
            <CardContent className="space-y-3 text-sm">
              <div className="flex items-start gap-3">
                <span className="flex h-6 w-6 shrink-0 items-center justify-center rounded-full bg-primary/10 text-primary font-mono text-xs font-semibold">
                  1
                </span>
                <div>
                  <div className="font-medium text-slate-900">Create account</div>
                  <div className="text-xs text-slate-500">Private, tenant-isolated workspace</div>
                </div>
              </div>
              <div className="flex items-start gap-3">
                <span className="flex h-6 w-6 shrink-0 items-center justify-center rounded-full bg-primary/10 text-primary font-mono text-xs font-semibold">
                  2
                </span>
                <div>
                  <div className="font-medium text-slate-900">Add headline &amp; skills</div>
                  <div className="text-xs text-slate-500">For deterministic eligibility &amp; fit</div>
                </div>
              </div>
              <div className="flex items-start gap-3">
                <span className="flex h-6 w-6 shrink-0 items-center justify-center rounded-full bg-primary/10 text-primary font-mono text-xs font-semibold">
                  3
                </span>
                <div>
                  <div className="font-medium text-slate-900">Set preferences</div>
                  <div className="text-xs text-slate-500">Roles, locations &amp; work mode</div>
                </div>
              </div>
            </CardContent>
          </Card>
        </section>

        <Separator className="bg-slate-200" />

        {/* Dual-System Architecture Overview */}
        <section className="grid gap-6 md:grid-cols-2">
          <Card className="bg-white border-slate-200 shadow-[0_1px_2px_rgba(15,23,42,0.04)]">
            <CardHeader className="pb-3">
              <div className="flex items-center justify-between">
                <Badge className="bg-blue-50 text-blue-700 border border-blue-200 hover:bg-blue-50">
                  System A · Background
                </Badge>
                <Database className="h-4 w-4 text-primary" />
              </div>
              <CardTitle className="text-xl mt-2 text-slate-900">Centralized Job Intelligence</CardTitle>
              <CardDescription className="text-slate-600">
                Autonomous background ingestion, canonical normalization, and multi-tier deduplication.
              </CardDescription>
            </CardHeader>
            <CardContent className="text-sm space-y-2.5 text-slate-600">
              <div className="flex items-center gap-2.5">
                <CheckCircle2 className="h-4 w-4 text-emerald-600 shrink-0" />
                <span>Continuous discovery independent of user searches</span>
              </div>
              <div className="flex items-center gap-2.5">
                <CheckCircle2 className="h-4 w-4 text-emerald-600 shrink-0" />
                <span>Shared PostgreSQL 16 + pgvector catalogue</span>
              </div>
              <div className="flex items-center gap-2.5">
                <CheckCircle2 className="h-4 w-4 text-emerald-600 shrink-0" />
                <span>Coming next in Phases 3–4 (Connectors &amp; Pipeline)</span>
              </div>
            </CardContent>
            <CardFooter className="pt-3 border-t border-slate-100 text-xs text-slate-500 font-mono">
              Python 3.11+ · FastAPI · Gemini Structured Output
            </CardFooter>
          </Card>

          <Card className="bg-white border-slate-200 shadow-[0_1px_2px_rgba(15,23,42,0.04)]">
            <CardHeader className="pb-3">
              <div className="flex items-center justify-between">
                <Badge className="bg-emerald-50 text-emerald-700 border border-emerald-200 hover:bg-emerald-50">
                  System B · Candidate OS
                </Badge>
                <Activity className="h-4 w-4 text-emerald-600" />
              </div>
              <CardTitle className="text-xl mt-2 text-slate-900">Candidate Career Platform</CardTitle>
              <CardDescription className="text-slate-600">
                Tenant-isolated career workspace, profile management, matching, and application tracking.
              </CardDescription>
            </CardHeader>
            <CardContent className="text-sm space-y-2.5 text-slate-600">
              <div className="flex items-center gap-2.5">
                <CheckCircle2 className="h-4 w-4 text-emerald-600 shrink-0" />
                <span>Stateless JWT auth with rotating refresh tokens</span>
              </div>
              <div className="flex items-center gap-2.5">
                <CheckCircle2 className="h-4 w-4 text-emerald-600 shrink-0" />
                <span>Verified candidate profile, skills &amp; preferences</span>
              </div>
              <div className="flex items-center gap-2.5">
                <CheckCircle2 className="h-4 w-4 text-emerald-600 shrink-0" />
                <span>Human-in-the-loop approval for all agentic actions</span>
              </div>
            </CardContent>
            <CardFooter className="pt-3 border-t border-slate-100 text-xs text-slate-500 font-mono">
              Java 21 · Spring Boot 3.3+ · Modular Monolith
            </CardFooter>
          </Card>
        </section>

        {/* Live Interservice Telemetry Probe */}
        <Card className="bg-white border-slate-200 shadow-[0_1px_2px_rgba(15,23,42,0.04)]">
          <CardHeader className="pb-3">
            <div className="flex items-center justify-between">
              <div>
                <CardTitle className="text-base font-semibold text-slate-900">
                  Live Platform Health Probe
                </CardTitle>
                <CardDescription className="text-xs">
                  Verify real-time connectivity across Spring Boot Core and Python Intelligence.
                </CardDescription>
              </div>
              <Badge variant="outline" className="font-mono text-xs text-slate-600 bg-slate-50">
                /api/v1/health/interservice
              </Badge>
            </div>
          </CardHeader>
          <CardContent>
            <div
              className={`p-3.5 rounded-lg font-mono text-xs border flex items-center justify-between ${
                isHealthy === true
                  ? "bg-emerald-50 border-emerald-200 text-emerald-800"
                  : isHealthy === false
                  ? "bg-rose-50 border-rose-200 text-rose-800"
                  : "bg-slate-50 border-slate-200 text-slate-700"
              }`}
            >
              <span>{backendStatus}</span>
              {isHealthy === true && <CheckCircle2 className="h-4 w-4 text-emerald-600 shrink-0" />}
            </div>
          </CardContent>
          <CardFooter className="flex justify-between items-center pt-2 border-t border-slate-100">
            <div className="flex items-center gap-2 text-xs text-slate-500">
              <ShieldCheck className="h-4 w-4 text-emerald-600" />
              <span>100% official shadcn/ui primitives · Light Mode</span>
            </div>
            <Button onClick={checkBackendHealth} disabled={isLoading} size="sm" variant="outline" className="bg-white">
              {isLoading ? "Probing..." : "Test live connection"}
            </Button>
          </CardFooter>
        </Card>
      </div>
    </main>
  );
}

export default function App() {
  return (
    <QueryClientProvider client={queryClient}>
      <BrowserRouter>
        <div className="min-h-screen bg-background text-foreground flex flex-col">
          <Navbar />
          <Routes>
            <Route path="/" element={<WorkbenchHomePage />} />
            <Route path="/login" element={<LoginPage />} />
            <Route path="/register" element={<RegisterPage />} />
            <Route element={<AuthGuard />}>
              <Route path="/profile" element={<ProfilePage />} />
            </Route>
          </Routes>
          <footer className="border-t border-slate-200 bg-white py-5 text-center text-xs text-slate-500">
            NexJob — Agentic Job Intelligence &amp; Career OS · Built with React, official shadcn/ui, Spring Boot &amp; FastAPI
          </footer>
        </div>
      </BrowserRouter>
    </QueryClientProvider>
  );
}
