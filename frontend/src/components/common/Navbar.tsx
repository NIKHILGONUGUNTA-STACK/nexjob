import { Link, useLocation, useNavigate } from "react-router-dom";
import { Sparkles, LogOut, User, ArrowRight } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Badge } from "@/components/ui/badge";
import { useAuthStore } from "@/stores/auth-store";
import { apiFetch } from "@/lib/api-client";

export function Navbar() {
  const { isAuthenticated, user, refreshToken, clearAuth } = useAuthStore();
  const navigate = useNavigate();
  const location = useLocation();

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
    <header className="sticky top-0 z-40 border-b border-[#E2DFD7] bg-white/95 backdrop-blur-md">
      <div className="container flex h-16 max-w-6xl items-center justify-between">
        <div className="flex items-center gap-8">
          <Link to="/" className="flex items-center gap-2.5">
            <div className="flex h-8 w-8 items-center justify-center rounded-lg bg-primary text-primary-foreground shadow-sm">
              <Sparkles className="h-4 w-4" />
            </div>
            <span className="font-heading text-xl font-bold tracking-tight text-[#27241D]">
              NexJob
            </span>
          </Link>

          <nav className="hidden md:flex items-center gap-1">
            <Link
              to="/"
              className={`px-3 py-1.5 rounded-md text-sm font-medium transition-colors ${
                location.pathname === "/"
                  ? "bg-[#EFEBE2]/80 text-[#27241D]"
                  : "text-[#6F6B63] hover:text-[#27241D] hover:bg-[#FAF8F4]"
              }`}
            >
              Find Jobs
            </Link>
            <Link
              to="/sources"
              className={`px-3 py-1.5 rounded-md text-sm font-medium transition-colors ${
                location.pathname === "/sources"
                  ? "bg-[#EFEBE2]/80 text-[#27241D]"
                  : "text-[#6F6B63] hover:text-[#27241D] hover:bg-[#FAF8F4]"
              }`}
            >
              Sources
            </Link>
            {isAuthenticated && (
              <Link
                to="/profile"
                className={`px-3 py-1.5 rounded-md text-sm font-medium transition-colors ${
                  location.pathname === "/profile"
                    ? "bg-[#EFEBE2]/80 text-[#27241D]"
                    : "text-[#6F6B63] hover:text-[#27241D] hover:bg-[#FAF8F4]"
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
                className="hidden sm:inline-flex gap-1.5 py-1.5 px-3 bg-[#FAF8F4] text-[#27241D] border border-[#DAD6CD] font-medium"
              >
                <User className="h-3.5 w-3.5 text-primary" />
                {user.firstName} {user.lastName}
              </Badge>
              <Button variant="outline" size="sm" onClick={handleLogout} className="bg-white border-[#DAD6CD] text-[#27241D]">
                <LogOut className="h-4 w-4 mr-1.5" />
                Sign out
              </Button>
            </>
          ) : (
            <>
              <Button variant="ghost" size="sm" asChild className="text-[#6F6B63] hover:text-[#27241D]">
                <Link to="/login">Sign in</Link>
              </Button>
              <Button size="sm" asChild className="shadow-sm">
                <Link to="/register">
                  Get started
                  <ArrowRight className="h-3.5 w-3.5 ml-1.5" />
                </Link>
              </Button>
            </>
          )}
        </div>
      </div>
    </header>
  );
}
