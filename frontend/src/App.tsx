import { useState } from "react";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardDescription, CardFooter, CardHeader, CardTitle } from "@/components/ui/card";
import { Badge } from "@/components/ui/badge";
import { Separator } from "@/components/ui/separator";
import { Activity, Database, CheckCircle2, ShieldCheck, Terminal, Layers } from "lucide-react";

export default function App() {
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
    <div className="min-h-screen bg-background text-foreground flex flex-col">
      {/* Top Navigation */}
      <header className="border-b border-border/40 bg-background/95 backdrop-blur supports-[backdrop-filter]:bg-background/60">
        <div className="container flex h-14 max-w-screen-2xl items-center justify-between">
          <div className="flex items-center gap-2 font-bold text-xl tracking-tight text-primary">
            <Layers className="h-6 w-6 text-primary" />
            <span>NexJob</span>
          </div>
          <div className="flex items-center gap-2">
            <Badge variant="outline" className="text-xs">
              Phase 1: Foundation
            </Badge>
            <Badge variant="secondary" className="bg-emerald-950/40 text-emerald-400 border-emerald-800">
              Dual-System Ready
            </Badge>
          </div>
        </div>
      </header>

      {/* Main Content Area */}
      <main className="flex-1 container py-8 max-w-5xl">
        <div className="flex flex-col gap-6">
          {/* Hero Banner */}
          <div className="flex flex-col gap-2">
            <h1 className="text-3xl font-extrabold tracking-tight sm:text-4xl text-foreground">
              Engineering Workbench & System Baseline
            </h1>
            <p className="text-muted-foreground text-base">
              Autonomous Dual-System Job Intelligence & Personal Career Platform foundation initialized.
            </p>
          </div>

          <Separator />

          {/* Dual System Status Cards */}
          <div className="grid gap-6 md:grid-cols-2">
            {/* System A Card */}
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

            {/* System B Card */}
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
                  <span>Public & authenticated marketplace browsing</span>
                </div>
                <div className="flex items-center gap-2 text-muted-foreground">
                  <CheckCircle2 className="h-4 w-4 text-emerald-500" />
                  <span>Deterministic eligibility & explainable match scoring</span>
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

          {/* Interservice Connectivity Verification Card */}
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

      {/* Footer */}
      <footer className="border-t border-border/40 py-4 text-center text-xs text-muted-foreground">
        NexJob Platform Architecture • Phase 1 Foundation Active • React + Vite + Tailwind + shadcn/ui
      </footer>
    </div>
  );
}
