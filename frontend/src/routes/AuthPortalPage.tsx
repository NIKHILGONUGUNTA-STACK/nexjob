import { useEffect, useState } from "react";
import { Link, useLocation, useNavigate } from "react-router-dom";
import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import * as z from "zod";
import { Eye, EyeOff, Lock, Mail, User } from "lucide-react";
import { Form, FormControl, FormField, FormItem, FormLabel, FormMessage } from "@/components/ui/form";
import { Input } from "@/components/ui/input";
import { Button } from "@/components/ui/button";
import { Separator } from "@/components/ui/separator";
import { GoogleSignInButton } from "@/components/auth/GoogleSignInButton";
import { AuthShowcasePanel } from "@/components/auth/AuthShowcasePanel";
import { apiFetch, ApiError } from "@/lib/api-client";
import { useAuthStore } from "@/stores/auth-store";
import type { AuthResponse } from "@/types/api";

const loginSchema = z.object({
  email: z.string().email("Enter a valid email address"),
  password: z.string().min(1, "Password is required"),
});

const registerSchema = z.object({
  firstName: z.string().min(1, "Required").max(100),
  lastName: z.string().min(1, "Required").max(100),
  email: z.string().email("Enter a valid email address"),
  password: z.string().min(8, "Min. 8 characters").max(128),
});

type LoginFormValues = z.infer<typeof loginSchema>;
type RegisterFormValues = z.infer<typeof registerSchema>;

export function AuthPortalPage() {
  const location = useLocation();
  const navigate = useNavigate();
  const setAuth = useAuthStore((state) => state.setAuth);

  const isSignup = location.pathname === "/register";
  const [serverError, setServerError] = useState<string | null>(null);
  const [showLoginPassword, setShowLoginPassword] = useState(false);
  const [showSignupPassword, setShowSignupPassword] = useState(false);

  useEffect(() => {
    setServerError(null);
  }, [isSignup]);

  const loginForm = useForm<LoginFormValues>({
    resolver: zodResolver(loginSchema),
    defaultValues: { email: "", password: "" },
  });

  const registerForm = useForm<RegisterFormValues>({
    resolver: zodResolver(registerSchema),
    defaultValues: { firstName: "", lastName: "", email: "", password: "" },
  });

  const switchMode = (mode: "login" | "register") => {
    setServerError(null);
    navigate(mode === "register" ? "/register" : "/login");
  };

  const onLoginSubmit = async (values: LoginFormValues) => {
    setServerError(null);
    try {
      const response = await apiFetch<AuthResponse>(
        "/auth/login",
        {
          method: "POST",
          body: JSON.stringify(values),
        },
        false
      );
      setAuth(response);
      navigate("/profile");
    } catch (err) {
      setServerError(err instanceof ApiError ? err.detail : "Unable to reach authentication server");
    }
  };

  const onRegisterSubmit = async (values: RegisterFormValues) => {
    setServerError(null);
    try {
      const response = await apiFetch<AuthResponse>(
        "/auth/register",
        {
          method: "POST",
          body: JSON.stringify(values),
        },
        false
      );
      setAuth(response);
      navigate("/profile");
    } catch (err) {
      setServerError(err instanceof ApiError ? err.detail : "Unable to reach registration server");
    }
  };

  return (
    <main className="flex-1 grid grid-cols-1 lg:grid-cols-12 min-h-screen">
      {/* Left Column: Top-anchored steady form so header, tabs, and Google button never jump */}
      <section className="lg:col-span-6 bg-white flex flex-col px-6 py-5 sm:px-10 sm:py-6">
        <div className="flex items-center justify-between">
          <Link to="/" className="inline-flex items-center gap-2">
            <img src="/nexjob-brand-logo.png" alt="NexJob" className="h-10 w-auto object-contain" />
          </Link>
          <Link to="/" className="text-xs font-medium text-[#56524B] hover:text-[#27241D]">
            Browse Jobs →
          </Link>
        </div>

        <div className="w-full max-w-[400px] mx-auto pt-8 pb-6 space-y-4">
          <div className="space-y-1 min-h-[62px]">
            <h1 className="font-heading text-2xl sm:text-[28px] font-bold tracking-tight text-[#1A1B23]">
              {isSignup ? "Create your account" : "Welcome back"}
            </h1>
            <p className="text-xs sm:text-sm text-[#434655]">
              {isSignup
                ? "Start your private career workspace in seconds."
                : "Sign in to access curated openings from company career pages and job boards."}
            </p>
          </div>

          {/* Segmented Mode Switcher */}
          <div className="grid grid-cols-2 gap-1 rounded-xl bg-[#EDEDF9] p-1 border border-[#D8DBF0]">
            <button
              type="button"
              onClick={() => switchMode("login")}
              className={`text-center rounded-lg px-4 py-2 text-sm font-semibold transition-all duration-150 ${
                !isSignup
                  ? "bg-white text-[#1A1B23] shadow-xs"
                  : "text-[#434655] hover:text-[#1A1B23]"
              }`}
            >
              Log in
            </button>
            <button
              type="button"
              onClick={() => switchMode("register")}
              className={`text-center rounded-lg px-4 py-2 text-sm font-semibold transition-all duration-150 ${
                isSignup
                  ? "bg-white text-[#1A1B23] shadow-xs"
                  : "text-[#434655] hover:text-[#1A1B23]"
              }`}
            >
              Sign up
            </button>
          </div>

          {serverError && (
            <div className="p-3 rounded-xl bg-rose-50 border border-rose-200 text-rose-700 text-xs leading-relaxed">
              {serverError}
            </div>
          )}

          <GoogleSignInButton
            label={isSignup ? "Sign up with Google" : "Continue with Google"}
            onError={setServerError}
          />

          <div className="relative flex items-center py-0.5">
            <Separator className="flex-1 bg-[#E2DFD7]" />
            <span className="px-3 text-xs text-[#6F6B63]">or continue with email</span>
            <Separator className="flex-1 bg-[#E2DFD7]" />
          </div>

          {!isSignup ? (
            <Form {...loginForm} key="login-form">
              <form onSubmit={loginForm.handleSubmit(onLoginSubmit)} className="space-y-3.5">
                <FormField
                  control={loginForm.control}
                  name="email"
                  render={({ field }) => (
                    <FormItem>
                      <FormLabel className="text-xs font-semibold text-[#1A1B23]">
                        Email address
                      </FormLabel>
                      <FormControl>
                        <div className="relative flex items-center">
                          <Mail className="h-4 w-4 text-[#6F6B63] absolute left-3 pointer-events-none" />
                          <Input
                            type="email"
                            autoComplete="email"
                            placeholder="name@company.com"
                            className="h-10 pl-10 bg-white border-[#C4C5D7] focus-visible:ring-0 focus-visible:ring-offset-0 focus-visible:border-[#1A1B23]"
                            {...field}
                          />
                        </div>
                      </FormControl>
                      <FormMessage />
                    </FormItem>
                  )}
                />

                <FormField
                  control={loginForm.control}
                  name="password"
                  render={({ field }) => (
                    <FormItem>
                      <FormLabel className="text-xs font-semibold text-[#1A1B23]">
                        Password
                      </FormLabel>
                      <FormControl>
                        <div className="relative flex items-center">
                          <Lock className="h-4 w-4 text-[#6F6B63] absolute left-3 pointer-events-none" />
                          <Input
                            type={showLoginPassword ? "text" : "password"}
                            autoComplete="current-password"
                            placeholder="Enter your password"
                            className="h-10 pl-10 pr-10 bg-white border-[#C4C5D7] focus-visible:ring-0 focus-visible:ring-offset-0 focus-visible:border-[#1A1B23]"
                            {...field}
                          />
                          <button
                            type="button"
                            onClick={() => setShowLoginPassword((prev) => !prev)}
                            aria-label={showLoginPassword ? "Hide password" : "Show password"}
                            className="absolute right-2.5 p-1 rounded text-[#6F6B63] hover:text-[#1A1B23]"
                          >
                            {showLoginPassword ? <EyeOff className="h-4 w-4" /> : <Eye className="h-4 w-4" />}
                          </button>
                        </div>
                      </FormControl>
                      <FormMessage />
                    </FormItem>
                  )}
                />

                <Button
                  type="submit"
                  className="w-full h-10 rounded-xl bg-[#1D4ED8] hover:bg-[#0037B0] text-white font-semibold"
                  disabled={loginForm.formState.isSubmitting}
                >
                  {loginForm.formState.isSubmitting ? "Signing in..." : "Log in to NexJob"}
                </Button>
              </form>
            </Form>
          ) : (
            <Form {...registerForm} key="register-form">
              <form onSubmit={registerForm.handleSubmit(onRegisterSubmit)} className="space-y-3.5">
                <div className="grid grid-cols-2 gap-3">
                  <FormField
                    control={registerForm.control}
                    name="firstName"
                    render={({ field }) => (
                      <FormItem>
                        <FormLabel className="text-xs font-semibold text-[#1A1B23]">First name</FormLabel>
                        <FormControl>
                          <div className="relative flex items-center">
                            <User className="h-4 w-4 text-[#6F6B63] absolute left-3 pointer-events-none" />
                            <Input placeholder="First name" className="h-10 pl-9 bg-white border-[#C4C5D7] focus-visible:ring-0 focus-visible:ring-offset-0 focus-visible:border-[#1A1B23]" {...field} />
                          </div>
                        </FormControl>
                        <FormMessage />
                      </FormItem>
                    )}
                  />
                  <FormField
                    control={registerForm.control}
                    name="lastName"
                    render={({ field }) => (
                      <FormItem>
                        <FormLabel className="text-xs font-semibold text-[#1A1B23]">Last name</FormLabel>
                        <FormControl>
                          <Input placeholder="Last name" className="h-10 bg-white border-[#C4C5D7] focus-visible:ring-0 focus-visible:ring-offset-0 focus-visible:border-[#1A1B23]" {...field} />
                        </FormControl>
                        <FormMessage />
                      </FormItem>
                    )}
                  />
                </div>

                <FormField
                  control={registerForm.control}
                  name="email"
                  render={({ field }) => (
                    <FormItem>
                      <FormLabel className="text-xs font-semibold text-[#1A1B23]">Email address</FormLabel>
                      <FormControl>
                        <div className="relative flex items-center">
                          <Mail className="h-4 w-4 text-[#6F6B63] absolute left-3 pointer-events-none" />
                          <Input
                            type="email"
                            autoComplete="email"
                            placeholder="name@company.com"
                            className="h-10 pl-10 bg-white border-[#C4C5D7] focus-visible:ring-0 focus-visible:ring-offset-0 focus-visible:border-[#1A1B23]"
                            {...field}
                          />
                        </div>
                      </FormControl>
                      <FormMessage />
                    </FormItem>
                  )}
                />

                <FormField
                  control={registerForm.control}
                  name="password"
                  render={({ field }) => (
                    <FormItem>
                      <FormLabel className="text-xs font-semibold text-[#1A1B23]">Create password</FormLabel>
                      <FormControl>
                        <div className="relative flex items-center">
                          <Lock className="h-4 w-4 text-[#6F6B63] absolute left-3 pointer-events-none" />
                          <Input
                            type={showSignupPassword ? "text" : "password"}
                            autoComplete="new-password"
                            placeholder="At least 8 characters"
                            className="h-10 pl-10 pr-10 bg-white border-[#C4C5D7] focus-visible:ring-0 focus-visible:ring-offset-0 focus-visible:border-[#1A1B23]"
                            {...field}
                          />
                          <button
                            type="button"
                            onClick={() => setShowSignupPassword((prev) => !prev)}
                            aria-label={showSignupPassword ? "Hide password" : "Show password"}
                            className="absolute right-2.5 p-1 rounded text-[#6F6B63] hover:text-[#1A1B23]"
                          >
                            {showSignupPassword ? <EyeOff className="h-4 w-4" /> : <Eye className="h-4 w-4" />}
                          </button>
                        </div>
                      </FormControl>
                      <FormMessage />
                    </FormItem>
                  )}
                />

                <Button
                  type="submit"
                  className="w-full h-10 rounded-xl bg-[#1D4ED8] hover:bg-[#0037B0] text-white font-semibold"
                  disabled={registerForm.formState.isSubmitting}
                >
                  {registerForm.formState.isSubmitting ? "Creating account..." : "Create NexJob account"}
                </Button>
              </form>
            </Form>
          )}
        </div>

        <footer className="mt-auto flex flex-wrap items-center justify-between gap-2 pt-4 border-t border-[#E2DFD7] text-xs text-[#6F6B63]">
          <span>NexJob Career Platform</span>
          <div className="flex items-center gap-4">
            <Link to="/sources" className="hover:text-[#1A1B23]">Sources</Link>
            <Link to="/" className="hover:text-[#1A1B23]">Jobs</Link>
          </div>
        </footer>
      </section>

      {/* Right Column: Persistent Dotted-Grid Showcase Panel (never unmounts on tab switch) */}
      <AuthShowcasePanel />
    </main>
  );
}
