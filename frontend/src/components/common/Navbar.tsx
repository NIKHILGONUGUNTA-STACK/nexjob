import { useEffect, useState } from "react";
import { Link, useLocation, useNavigate } from "react-router-dom";
import { LogOut, User, ArrowRight } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Badge } from "@/components/ui/badge";
import { useAuthStore } from "@/stores/auth-store";
import { apiFetch } from "@/lib/api-client";

export function Navbar() {
  const { isAuthenticated, user, refreshToken, clearAuth } = useAuthStore();
  const navigate = useNavigate();
  const location = useLocation();
  const [isScrolled, setIsScrolled] = useState(false);

  useEffect(() => {
    const onScroll = () => setIsScrolled(window.scrollY > 20);
    onScroll();
    window.addEventListener("scroll", onScroll, { passive: true });
    return () => window.removeEventListener("scroll", onScroll);
  }, []);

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
    <header
      className={`fixed inset-x-0 z-40 transition-all duration-300 ease-out ${
        isScrolled ? "top-3 px-4 sm:px-6" : "top-0 px-0"
      }`}
    >
      <div
        className={`mx-auto flex flex-wrap items-center justify-between gap-3 transition-all duration-300 ease-out ${
          isScrolled
            ? "max-w-5xl rounded-full bg-transparent backdrop-blur-md backdrop-saturate-150 border border-white/55 shadow-[0_8px_32px_rgba(28,25,23,0.08),inset_0_1px_1px_rgba(255,255,255,0.8)] px-4 sm:px-5 py-2"
            : "container max-w-6xl pt-5 pb-3 border border-transparent rounded-none"
        }`}
      >
        <div className="flex items-center gap-2 sm:gap-8">
          <Link to="/" className="flex items-center gap-2 shrink-0">
            <img
              src="/nexjob-brand-logo.png"
              alt="NexJob"
              className={`w-auto object-contain transition-all duration-300 ease-out ${
                isScrolled ? "h-7 sm:h-9" : "h-9 sm:h-12"
              }`}
            />
          </Link>

            <nav className="flex items-center gap-0.5 sm:gap-1">
              <Link
                to="/"
                className={`px-2.5 sm:px-3.5 py-1 sm:py-1.5 rounded-full text-xs sm:text-sm font-medium transition-colors whitespace-nowrap ${
                  location.pathname === "/"
                    ? "bg-white/90 text-[#27241D] shadow-xs"
                    : "text-[#56524B] hover:text-[#27241D] hover:bg-white/60"
                }`}
              >
                Find Jobs
              </Link>
              <Link
                to="/sources"
                className={`px-2.5 sm:px-3.5 py-1 sm:py-1.5 rounded-full text-xs sm:text-sm font-medium transition-colors whitespace-nowrap ${
                  location.pathname === "/sources"
                    ? "bg-white/90 text-[#27241D] shadow-xs"
                    : "text-[#56524B] hover:text-[#27241D] hover:bg-white/60"
                }`}
              >
                Sources
              </Link>
              {isAuthenticated && (
                <Link
                  to="/profile"
                  className={`px-2.5 sm:px-3.5 py-1 sm:py-1.5 rounded-full text-xs sm:text-sm font-medium transition-colors whitespace-nowrap ${
                    location.pathname === "/profile"
                      ? "bg-white/90 text-[#27241D] shadow-xs"
                      : "text-[#56524B] hover:text-[#27241D] hover:bg-white/60"
                  }`}
                >
                  Profile
                </Link>
              )}
            </nav>
          </div>

          <div className="flex items-center gap-2">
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
                  <LogOut className="h-3.5 w-3.5 sm:mr-1.5" />
                  <span className="hidden sm:inline">Sign out</span>
                </Button>
              </>
            ) : (
              <>
                <Button
                  variant="ghost"
                  size="sm"
                  asChild
                  className="rounded-full px-2.5 sm:px-3 text-xs sm:text-sm text-[#3D3A33] hover:text-[#27241D] hover:bg-white/60"
                >
                  <Link to="/login">Sign in</Link>
                </Button>
                <Button size="sm" asChild className="hidden sm:inline-flex rounded-full shadow-sm px-4">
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
