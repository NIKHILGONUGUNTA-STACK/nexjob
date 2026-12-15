import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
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

const registerSchema = z.object({
  firstName: z.string().min(1, "Required").max(100),
  lastName: z.string().min(1, "Required").max(100),
  email: z.string().email("Enter a valid email address"),
  password: z.string().min(8, "Min. 8 characters").max(128),
});

type RegisterFormValues = z.infer<typeof registerSchema>;

export function RegisterPage() {
  const navigate = useNavigate();
  const setAuth = useAuthStore((state) => state.setAuth);
  const [serverError, setServerError] = useState<string | null>(null);
  const [showPassword, setShowPassword] = useState(false);

  const form = useForm<RegisterFormValues>({
    resolver: zodResolver(registerSchema),
    defaultValues: { firstName: "", lastName: "", email: "", password: "" },
  });

  const onSubmit = async (values: RegisterFormValues) => {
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
      {/* Left Column: Clean Registration Form */}
      <section className="lg:col-span-6 bg-white flex flex-col justify-between px-6 py-5 sm:px-10 sm:py-6">
        <div className="flex items-center justify-between">
          <Link to="/" className="inline-flex items-center gap-2">
            <img src="/nexjob-brand-logo.png" alt="NexJob" className="h-10 w-auto object-contain" />
          </Link>
          <Link to="/" className="text-xs font-medium text-[#56524B] hover:text-[#27241D]">
            Browse Jobs →
          </Link>
        </div>

        <div className="w-full max-w-[400px] mx-auto py-4 space-y-4">
          <div className="space-y-1">
            <h1 className="font-heading text-2xl sm:text-[28px] font-bold tracking-tight text-[#1A1B23]">
              Create your account
            </h1>
            <p className="text-xs sm:text-sm text-[#434655]">
              Start your private career workspace in seconds.
            </p>
          </div>

          {/* Segmented Mode Switcher */}
          <div className="grid grid-cols-2 gap-1 rounded-xl bg-[#EDEDF9] p-1 border border-[#D8DBF0]">
            <Link
              to="/login"
              className="text-center rounded-lg px-4 py-2 text-sm font-semibold text-[#434655] hover:text-[#1A1B23] transition-colors"
            >
              Log in
            </Link>
            <Link
              to="/register"
              className="text-center rounded-lg px-4 py-2 text-sm font-semibold bg-white text-[#1A1B23] shadow-xs"
            >
              Sign up
            </Link>
          </div>

          {serverError && (
            <div className="p-3 rounded-xl bg-rose-50 border border-rose-200 text-rose-700 text-xs leading-relaxed">
              {serverError}
            </div>
          )}

          <GoogleSignInButton label="Continue with Google" onError={setServerError} />

          <div className="relative flex items-center py-0.5">
            <Separator className="flex-1 bg-[#E2DFD7]" />
            <span className="px-3 text-xs text-[#6F6B63]">or continue with email</span>
            <Separator className="flex-1 bg-[#E2DFD7]" />
          </div>

          <Form {...form}>
            <form onSubmit={form.handleSubmit(onSubmit)} className="space-y-4">
              <div className="grid grid-cols-2 gap-3">
                <FormField
                  control={form.control}
                  name="firstName"
                  render={({ field }) => (
                    <FormItem>
                      <FormLabel className="text-xs font-semibold text-[#1A1B23]">First name</FormLabel>
                      <FormControl>
                        <div className="relative flex items-center">
                          <User className="h-4 w-4 text-[#6F6B63] absolute left-3 pointer-events-none" />
                          <Input placeholder="Nikhil" className="h-10 pl-9 bg-white border-[#C4C5D7]" {...field} />
                        </div>
                      </FormControl>
                      <FormMessage />
                    </FormItem>
                  )}
                />
                <FormField
                  control={form.control}
                  name="lastName"
                  render={({ field }) => (
                    <FormItem>
                      <FormLabel className="text-xs font-semibold text-[#1A1B23]">Last name</FormLabel>
                      <FormControl>
                        <Input placeholder="Gonugunta" className="h-10 bg-white border-[#C4C5D7]" {...field} />
                      </FormControl>
                      <FormMessage />
                    </FormItem>
                  )}
                />
              </div>

              <FormField
                control={form.control}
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
                          className="h-10 pl-10 bg-white border-[#C4C5D7]"
                          {...field}
                        />
                      </div>
                    </FormControl>
                    <FormMessage />
                  </FormItem>
                )}
              />

              <FormField
                control={form.control}
                name="password"
                render={({ field }) => (
                  <FormItem>
                    <FormLabel className="text-xs font-semibold text-[#1A1B23]">Create password</FormLabel>
                    <FormControl>
                      <div className="relative flex items-center">
                        <Lock className="h-4 w-4 text-[#6F6B63] absolute left-3 pointer-events-none" />
                        <Input
                          type={showPassword ? "text" : "password"}
                          autoComplete="new-password"
                          placeholder="At least 8 characters"
                          className="h-10 pl-10 pr-10 bg-white border-[#C4C5D7]"
                          {...field}
                        />
                        <button
                          type="button"
                          onClick={() => setShowPassword((prev) => !prev)}
                          aria-label={showPassword ? "Hide password" : "Show password"}
                          className="absolute right-2.5 p-1 rounded text-[#6F6B63] hover:text-[#1A1B23]"
                        >
                          {showPassword ? <EyeOff className="h-4 w-4" /> : <Eye className="h-4 w-4" />}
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
                disabled={form.formState.isSubmitting}
              >
                {form.formState.isSubmitting ? "Creating account..." : "Create NexJob account"}
              </Button>
            </form>
          </Form>
        </div>

        <footer className="flex flex-wrap items-center justify-between gap-2 pt-4 border-t border-[#E2DFD7] text-xs text-[#6F6B63]">
          <span>NexJob Career Platform · JWT Secured</span>
          <div className="flex items-center gap-4">
            <Link to="/sources" className="hover:text-[#1A1B23]">Sources</Link>
            <Link to="/" className="hover:text-[#1A1B23]">Jobs</Link>
          </div>
        </footer>
      </section>

      {/* Right Column: Dotted-Grid Showcase Panel */}
      <AuthShowcasePanel />
    </main>
  );
}
