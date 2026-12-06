import { useEffect, useState } from "react";
import { BrowserRouter, Routes, Route, Link } from "react-router-dom";
import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Badge } from "@/components/ui/badge";
import { Navbar } from "@/components/common/Navbar";
import { AuthGuard } from "@/components/common/AuthGuard";
import { LoginPage } from "@/routes/LoginPage";
import { RegisterPage } from "@/routes/RegisterPage";
import { ProfilePage } from "@/routes/ProfilePage";
import { useAuthStore } from "@/stores/auth-store";
import { Radar, ShieldCheck, Sparkles, ArrowRight } from "lucide-react";

const queryClient = new QueryClient();

function HomePage() {
  const isAuthenticated = useAuthStore((state) => state.isAuthenticated);
  const [apiHealthy, setApiHealthy] = useState<boolean | null>(null);

  useEffect(() => {
    const apiBase = import.meta.env.VITE_API_BASE_URL || "http://localhost:8085/api/v1";
    fetch(`${apiBase}/health`)
      .then((res) => setApiHealthy(res.ok))
      .catch(() => setApiHealthy(false));
  }, []);

  return (
    <main className="flex-1">
      {/* Clean Editorial Hero */}
      <section className="container max-w-5xl pt-16 pb-14 text-center space-y-6">
        <Badge
          variant="secondary"
          className="bg-white border border-slate-200 text-slate-700 font-medium px-3 py-1 shadow-xs"
        >
          <span className="h-1.5 w-1.5 rounded-full bg-primary mr-2" />
          Agentic Job Intelligence &amp; Career OS
        </Badge>

        <h1 className="text-4xl sm:text-5xl font-heading font-bold tracking-tight text-slate-900 max-w-3xl mx-auto leading-[1.12]">
          Stop chasing job boards. Let verified opportunities come to you.
        </h1>

        <p className="text-base sm:text-lg text-slate-600 max-w-2xl mx-auto leading-relaxed">
          NexJob continuously curates roles in the background, checks your eligibility with deterministic precision, and prepares applications with a human-in-the-loop Career Agent.
        </p>

        <div className="flex flex-wrap items-center justify-center gap-3 pt-2">
          {isAuthenticated ? (
            <Button asChild size="lg" className="h-11 px-6 shadow-sm">
              <Link to="/profile">
                Open Career Profile
                <ArrowRight className="h-4 w-4 ml-2" />
              </Link>
            </Button>
          ) : (
            <>
              <Button asChild size="lg" className="h-11 px-6 shadow-sm">
                <Link to="/register">
                  Get started free
                  <ArrowRight className="h-4 w-4 ml-2" />
                </Link>
              </Button>
              <Button asChild variant="outline" size="lg" className="h-11 px-6 bg-white border-slate-200">
                <Link to="/login">Sign in</Link>
              </Button>
            </>
          )}
        </div>
      </section>

      {/* Clean 3-Pillar Product Grid */}
      <section className="container max-w-5xl pb-20">
        <div className="grid gap-5 md:grid-cols-3">
          <Card className="bg-white border-slate-200/90 shadow-[0_1px_3px_rgba(15,23,42,0.03)]">
            <CardHeader className="pb-2">
              <div className="h-9 w-9 rounded-lg bg-blue-50 text-primary flex items-center justify-center mb-2">
                <Radar className="h-4 w-4" />
              </div>
              <CardTitle className="text-base font-semibold text-slate-900">
                Background Discovery
              </CardTitle>
            </CardHeader>
            <CardContent className="text-sm text-slate-600 leading-relaxed">
              Approved career portals and ATS feeds are indexed and deduplicated continuously—never scraped on demand.
            </CardContent>
          </Card>

          <Card className="bg-white border-slate-200/90 shadow-[0_1px_3px_rgba(15,23,42,0.03)]">
            <CardHeader className="pb-2">
              <div className="h-9 w-9 rounded-lg bg-emerald-50 text-emerald-600 flex items-center justify-center mb-2">
                <ShieldCheck className="h-4 w-4" />
              </div>
              <CardTitle className="text-base font-semibold text-slate-900">
                Explainable Eligibility
              </CardTitle>
            </CardHeader>
            <CardContent className="text-sm text-slate-600 leading-relaxed">
              Clear Eligible, Uncertain, or Ineligible breakdowns with exact skill gaps—no black-box scores.
            </CardContent>
          </Card>

          <Card className="bg-white border-slate-200/90 shadow-[0_1px_3px_rgba(15,23,42,0.03)]">
            <CardHeader className="pb-2">
              <div className="h-9 w-9 rounded-lg bg-indigo-50 text-indigo-600 flex items-center justify-center mb-2">
                <Sparkles className="h-4 w-4" />
              </div>
              <CardTitle className="text-base font-semibold text-slate-900">
                Human-Approved Copilot
              </CardTitle>
            </CardHeader>
            <CardContent className="text-sm text-slate-600 leading-relaxed">
              Draft tailored resumes and cover letters with AI, while you review and approve every single change.
            </CardContent>
          </Card>
        </div>

        {/* Subtle Status Indicator */}
        <div className="mt-10 flex items-center justify-center">
          <div className="inline-flex items-center gap-2 rounded-full border border-slate-200 bg-white px-3.5 py-1.5 text-xs text-slate-500">
            <span
              className={`h-2 w-2 rounded-full ${
                apiHealthy === true
                  ? "bg-emerald-500"
                  : apiHealthy === false
                  ? "bg-rose-500"
                  : "bg-slate-300"
              }`}
            />
            <span>
              {apiHealthy === true
                ? "Platform services online"
                : apiHealthy === false
                ? "Backend offline"
                : "Checking platform status..."}
            </span>
          </div>
        </div>
      </section>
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
            <Route path="/" element={<HomePage />} />
            <Route path="/login" element={<LoginPage />} />
            <Route path="/register" element={<RegisterPage />} />
            <Route element={<AuthGuard />}>
              <Route path="/profile" element={<ProfilePage />} />
            </Route>
          </Routes>
          <footer className="border-t border-slate-200 bg-white py-5 text-center text-xs text-slate-500">
            NexJob · Agentic Job Intelligence &amp; Personal Career OS
          </footer>
        </div>
      </BrowserRouter>
    </QueryClientProvider>
  );
}
