import { Link, useLocation, useNavigate } from "react-router-dom";
import { Search, MapPin, Sparkles, User, LogOut, ArrowRight } from "lucide-react";
import { Input } from "@/components/ui/input";
import { Button } from "@/components/ui/button";
import { Badge } from "@/components/ui/badge";
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/components/ui/select";
import { useAuthStore } from "@/stores/auth-store";
import { apiFetch } from "@/lib/api-client";

interface JobSearchBandProps {
  query: string;
  location: string;
  sortBy: string;
  onQueryChange: (value: string) => void;
  onLocationChange: (value: string) => void;
  onSortChange: (value: string) => void;
  onSearch?: () => void;
}

export function JobSearchBand({
  query,
  location,
  sortBy,
  onQueryChange,
  onLocationChange,
  onSortChange,
  onSearch,
}: JobSearchBandProps) {
  const { isAuthenticated, user, refreshToken, clearAuth } = useAuthStore();
  const navigate = useNavigate();
  const routeLocation = useLocation();

  const handleLogout = async () => {
    try {
      await apiFetch("/auth/logout", {
        method: "POST",
        body: JSON.stringify({ refreshToken }),
      });
    } catch {
      // Clear local session even if server logout fails
    } finally {
      clearAuth();
      navigate("/login");
    }
  };

  return (
    <header className="bg-gradient-to-b from-[#D8E8FF] via-[#EDF2FF] to-[#FAF8F4] border-b border-[#E2DFD7]/80">
      <div className="container max-w-6xl pt-5 pb-9 space-y-8">
        {/* Integrated Top Navigation (No separate white header bar) */}
        <div className="flex items-center justify-between gap-4">
          <div className="flex items-center gap-8">
            <Link to="/" className="flex items-center gap-2.5">
              <div className="flex h-8 w-8 items-center justify-center rounded-xl bg-primary text-primary-foreground shadow-sm">
                <Sparkles className="h-4 w-4" />
              </div>
              <span className="font-heading text-xl font-bold tracking-tight text-[#27241D]">
                NexJob
              </span>
            </Link>

            <nav className="hidden md:flex items-center gap-1">
              <Link
                to="/"
                className={`px-3.5 py-1.5 rounded-full text-sm font-medium transition-colors ${
                  routeLocation.pathname === "/"
                    ? "bg-white/90 text-[#27241D] shadow-xs"
                    : "text-[#56524B] hover:text-[#27241D] hover:bg-white/60"
                }`}
              >
                Find Jobs
              </Link>
              <Link
                to="/sources"
                className={`px-3.5 py-1.5 rounded-full text-sm font-medium transition-colors ${
                  routeLocation.pathname === "/sources"
                    ? "bg-white/90 text-[#27241D] shadow-xs"
                    : "text-[#56524B] hover:text-[#27241D] hover:bg-white/60"
                }`}
              >
                Sources
              </Link>
              {isAuthenticated && (
                <Link
                  to="/profile"
                  className={`px-3.5 py-1.5 rounded-full text-sm font-medium transition-colors ${
                    routeLocation.pathname === "/profile"
                      ? "bg-white/90 text-[#27241D] shadow-xs"
                      : "text-[#56524B] hover:text-[#27241D] hover:bg-white/60"
                  }`}
                >
                  Career Profile
                </Link>
              )}
            </nav>
          </div>

          <div className="flex items-center gap-2.5">
            {isAuthenticated && user ? (
              <>
                <Badge
                  variant="secondary"
                  className="hidden sm:inline-flex gap-1.5 py-1.5 px-3 rounded-full bg-white/90 text-[#27241D] border border-[#DAD6CD] font-medium"
                >
                  <User className="h-3.5 w-3.5 text-primary" />
                  {user.firstName} {user.lastName}
                </Badge>
                <Button
                  variant="outline"
                  size="sm"
                  onClick={handleLogout}
                  className="rounded-full bg-white/90 border-[#DAD6CD] text-[#27241D] hover:bg-white"
                >
                  <LogOut className="h-3.5 w-3.5 mr-1.5" />
                  Sign out
                </Button>
              </>
            ) : (
              <>
                <Button
                  variant="ghost"
                  size="sm"
                  asChild
                  className="rounded-full text-[#3D3A33] hover:text-[#27241D] hover:bg-white/60"
                >
                  <Link to="/login">Sign in</Link>
                </Button>
                <Button size="sm" asChild className="rounded-full shadow-sm px-4">
                  <Link to="/register">
                    Get started
                    <ArrowRight className="h-3.5 w-3.5 ml-1.5" />
                  </Link>
                </Button>
              </>
            )}
          </div>
        </div>

        {/* Hero Title & Inline Search Bar */}
        <div className="space-y-4">
          <h1 className="text-2xl sm:text-3xl font-heading font-bold tracking-tight text-[#27241D]">
            Find Your Next Career Opportunity
          </h1>

          <form
            onSubmit={(e) => {
              e.preventDefault();
              onSearch?.();
            }}
            className="grid grid-cols-1 md:grid-cols-12 gap-2.5 p-2 rounded-2xl border border-[#DAD6CD]/90 bg-white/95 shadow-[0_4px_20px_rgba(39,36,29,0.05)]"
          >
            <div className="md:col-span-5 relative">
              <Search className="h-4 w-4 text-[#89867E] absolute left-3.5 top-1/2 -translate-y-1/2" />
              <Input
                value={query}
                onChange={(e) => onQueryChange(e.target.value)}
                placeholder="Role, skill, or company..."
                className="pl-10 h-11 rounded-xl bg-[#FAF8F4]/60 border-transparent focus:bg-white focus:border-[#DAD6CD]"
              />
            </div>

            <div className="md:col-span-3 relative">
              <MapPin className="h-4 w-4 text-[#89867E] absolute left-3.5 top-1/2 -translate-y-1/2" />
              <Input
                value={location}
                onChange={(e) => onLocationChange(e.target.value)}
                placeholder="Location or Remote"
                className="pl-10 h-11 rounded-xl bg-[#FAF8F4]/60 border-transparent focus:bg-white focus:border-[#DAD6CD]"
              />
            </div>

            <div className="md:col-span-2">
              <Select value={sortBy} onValueChange={onSortChange}>
                <SelectTrigger className="h-11 rounded-xl bg-[#FAF8F4]/60 border-transparent focus:bg-white focus:border-[#DAD6CD]">
                  <SelectValue placeholder="Sort by" />
                </SelectTrigger>
                <SelectContent>
                  <SelectItem value="latest">Sort: Latest</SelectItem>
                  <SelectItem value="match">Sort: Best Match</SelectItem>
                </SelectContent>
              </Select>
            </div>

            <div className="md:col-span-2">
              <Button type="submit" className="w-full h-11 rounded-xl font-medium shadow-xs">
                Search Jobs
              </Button>
            </div>
          </form>
        </div>
      </div>
    </header>
  );
}
