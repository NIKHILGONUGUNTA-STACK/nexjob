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
import { Activity, Database, CheckCircle2, ShieldCheck, Terminal } from "lucide-react";

const queryClient = new QueryClient();

function WorkbenchHomePage() {
  const [backendStatus, setBackendStatus] = useState<string>("Click 'Test Connection' to verify");
  const [isLoading, setIsLoading] = useState<boolean>(false);

  const checkBackendHealth = async () => {
    setIsLoading(true);
    try {
      const response = await fetch("http://localhost:8080/api/v1/health");
      if (response.ok) {
        const data = await response.json();
        setBackendStatus(`Connected: ${data.status} (v${data.version})`);
      } else {
        setBackendStatus(`HTTP ${response.status}: Failed to reach Spring Boot`);
      }
    } catch {
      setBackendStatus("Backend offline or waiting for Docker Compose start");
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <main className="flex-1 container py-8 max-w-5xl">
      <div className="flex flex-col gap-6">
        <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
          <div className="flex flex-col gap-1">
            <h1 className="text-3xl font-extrabold tracking-tight sm:text-4xl text-foreground">
              Engineering Workbench & Candidate OS
            </h1>
            <p className="text-muted-foreground text-base">
              Phase 2 Active: Stateless JWT Authentication & Multi-Tenant Candidate Profile.
            </p>
          </div>
          <div className="flex gap-2">
            <Button asChild variant="outline" size="sm">
              <Link to="/login">Sign In</Link>
            </Button>
            <Button asChild size="sm">
              <Link to="/profile">Open Profile</Link>
            </Button>
          </div>
        </div>

        <Separator />

        <div className="grid gap-6 md:grid-cols-2">
          <Card className="border-primary/20 shadow-sm">
            <CardHeader className="pb-3">
              <div className="flex items-center justify-between">
                <Badge variant="default" className="w-fit">System A</Badge>
                <Database className="h-4 w-4 text-primary" />
              </div>
              <CardTitle className="text-xl mt-2">Centralized Job Intelligence</CardTitle>
              <CardDescription>
                Autonomous background ingestion, canonical normalization, deduplication, and central catalogue.
              </CardDescription>
            </CardHeader>
            <CardContent className="text-sm space-y-2">
              <div className="flex items-center gap-2 text-muted-foreground">
                <CheckCircle2 className="h-4 w-4 text-emerald-500" />
                <span>Independent background discovery (No on-demand scraping)</span>
              </div>
              <div className="flex items-center gap-2 text-muted-foreground">
                <CheckCircle2 className="h-4 w-4 text-emerald-500" />
                <span>Multi-tier deduplication & source attribution</span>
              </div>
              <div className="flex items-center gap-2 text-muted-foreground">
                <CheckCircle2 className="h-4 w-4 text-emerald-500" />
                <span>Central catalogue shared across all users (PostgreSQL 16)</span>
              </div>
            </CardContent>
            <CardFooter className="pt-2 border-t text-xs text-muted-foreground">
              Worker: Python 3.11+ / FastAPI & Connectors
            </CardFooter>
          </Card>

          <Card className="border-accent/20 shadow-sm">
            <CardHeader className="pb-3">
              <div className="flex items-center justify-between">
                <Badge variant="secondary" className="w-fit">System B</Badge>
                <Activity className="h-4 w-4 text-accent" />
              </div>
              <CardTitle className="text-xl mt-2">Candidate Career Platform</CardTitle>
              <CardDescription>
                Multi-user candidate career management, resume review, explainable matching, and career agent.
              </CardDescription>
            </CardHeader>
            <CardContent className="text-sm space-y-2">
              <div className="flex items-center gap-2 text-muted-foreground">
                <CheckCircle2 className="h-4 w-4 text-emerald-500" />
                <span>Stateless JWT auth with rotating refresh tokens</span>
              </div>
              <div className="flex items-center gap-2 text-muted-foreground">
                <CheckCircle2 className="h-4 w-4 text-emerald-500" />
                <span>Tenant-isolated candidate profiles & preferences</span>
              </div>
              <div className="flex items-center gap-2 text-muted-foreground">
                <CheckCircle2 className="h-4 w-4 text-emerald-500" />
                <span>Human-in-the-loop approval gate for career agent actions</span>
              </div>
            </CardContent>
            <CardFooter className="pt-2 border-t text-xs text-muted-foreground">
              Backend: Java 21 / Spring Boot 3.3+ Modular Monolith
            </CardFooter>
          </Card>
        </div>

        <Card className="border-border">
          <CardHeader className="pb-3">
            <div className="flex items-center gap-2">
              <Terminal className="h-5 w-5 text-primary" />
              <CardTitle className="text-lg">Service Health & Integration Probe</CardTitle>
            </div>
            <CardDescription>
              Validate connectivity to the core Spring Boot backend and interservice private bridge.
            </CardDescription>
          </CardHeader>
          <CardContent className="space-y-4">
            <div className="p-3 rounded-md bg-muted/50 font-mono text-sm border flex items-center justify-between">
              <span>{backendStatus}</span>
              <Badge variant="outline" className="font-mono text-xs">
                :8080/api/v1/health
              </Badge>
            </div>
          </CardContent>
          <CardFooter className="flex justify-between items-center pt-2">
            <div className="flex items-center gap-2 text-xs text-muted-foreground">
              <ShieldCheck className="h-4 w-4 text-emerald-500" />
              <span>Strict shadcn/ui components verified</span>
            </div>
            <Button onClick={checkBackendHealth} disabled={isLoading} size="sm">
              {isLoading ? "Probing..." : "Test Backend Connection"}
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
          <footer className="border-t border-border/40 py-4 text-center text-xs text-muted-foreground">
            NexJob Platform Architecture • Phase 2 Auth & Candidate Workspace • React + Vite + Tailwind + shadcn/ui
          </footer>
        </div>
      </BrowserRouter>
    </QueryClientProvider>
  );
}
