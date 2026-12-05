import { Link, useNavigate } from "react-router-dom";
import { Layers, LogOut, User } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Badge } from "@/components/ui/badge";
import { useAuthStore } from "@/stores/auth-store";
import { apiFetch } from "@/lib/api-client";

export function Navbar() {
  const { isAuthenticated, user, refreshToken, clearAuth } = useAuthStore();
  const navigate = useNavigate();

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
    <header className="border-b border-border/40 bg-background/95 backdrop-blur supports-[backdrop-filter]:bg-background/60">
      <div className="container flex h-14 max-w-screen-2xl items-center justify-between">
        <div className="flex items-center gap-6">
          <Link to="/" className="flex items-center gap-2 font-bold text-xl tracking-tight text-primary">
            <Layers className="h-6 w-6 text-primary" />
            <span>NexJob</span>
          </Link>
          <nav className="hidden md:flex items-center gap-4 text-sm font-medium">
            <Link to="/" className="text-muted-foreground hover:text-foreground transition-colors">
              Workbench
            </Link>
            {isAuthenticated && (
              <Link to="/profile" className="text-muted-foreground hover:text-foreground transition-colors">
                Candidate Profile
              </Link>
            )}
          </nav>
        </div>

        <div className="flex items-center gap-3">
          {isAuthenticated && user ? (
            <>
              <Badge variant="secondary" className="hidden sm:inline-flex gap-1.5 py-1">
                <User className="h-3.5 w-3.5" />
                {user.firstName} {user.lastName}
              </Badge>
              <Button variant="outline" size="sm" onClick={handleLogout}>
                <LogOut className="h-4 w-4 mr-1.5" />
                Logout
              </Button>
            </>
          ) : (
            <>
              <Button variant="ghost" size="sm" asChild>
                <Link to="/login">Sign In</Link>
              </Button>
              <Button size="sm" asChild>
                <Link to="/register">Create Account</Link>
              </Button>
            </>
          )}
        </div>
      </div>
    </header>
  );
}
