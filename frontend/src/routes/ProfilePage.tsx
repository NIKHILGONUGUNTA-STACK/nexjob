import { useEffect, useState } from "react";
import { useQuery, useMutation, useQueryClient } from "@tanstack/react-query";
import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import * as z from "zod";
import { Trash2, Plus, CheckCircle2, Circle, Briefcase, Award, SlidersHorizontal } from "lucide-react";
import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/components/ui/tabs";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import { Form, FormControl, FormField, FormItem, FormLabel, FormMessage } from "@/components/ui/form";
import { Input } from "@/components/ui/input";
import { Textarea } from "@/components/ui/textarea";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Progress } from "@/components/ui/progress";
import { Separator } from "@/components/ui/separator";
import { apiFetch } from "@/lib/api-client";
import type { CandidateProfile } from "@/types/api";

const profileSchema = z.object({
  headline: z.string().max(255).optional(),
  bio: z.string().max(4000).optional(),
  currentLocation: z.string().max(255).optional(),
  countryCode: z.string().max(2).optional(),
  careerStage: z.string().optional(),
  highestEducationLevel: z.string().optional(),
  workAuthorizationStatus: z.string().max(100).optional(),
});

const preferencesSchema = z.object({
  preferredJobTitles: z.string().optional(),
  preferredLocations: z.string().optional(),
  preferredWorkArrangements: z.string().optional(),
  preferredEmploymentTypes: z.string().optional(),
  compensationCurrency: z.string().max(3).optional(),
});

const skillSchema = z.object({
  skillName: z.string().min(1, "Skill name is required").max(100),
  proficiencyLevel: z.string().optional(),
});

export function ProfilePage() {
  const queryClient = useQueryClient();
  const [statusMessage, setStatusMessage] = useState<string | null>(null);
  const [activeTab, setActiveTab] = useState<string>("overview");

  const { data: profile, isLoading } = useQuery({
    queryKey: ["candidate-profile"],
    queryFn: () => apiFetch<CandidateProfile>("/candidate/profile"),
  });

  const profileForm = useForm<z.infer<typeof profileSchema>>({
    resolver: zodResolver(profileSchema),
    defaultValues: {
      headline: "",
      bio: "",
      currentLocation: "",
      countryCode: "",
      careerStage: "",
      highestEducationLevel: "",
      workAuthorizationStatus: "",
    },
  });

  const prefForm = useForm<z.infer<typeof preferencesSchema>>({
    resolver: zodResolver(preferencesSchema),
    defaultValues: {
      preferredJobTitles: "",
      preferredLocations: "",
      preferredWorkArrangements: "",
      preferredEmploymentTypes: "",
      compensationCurrency: "USD",
    },
  });

  const skillForm = useForm<z.infer<typeof skillSchema>>({
    resolver: zodResolver(skillSchema),
    defaultValues: { skillName: "", proficiencyLevel: "INTERMEDIATE" },
  });

  useEffect(() => {
    if (profile) {
      profileForm.reset({
        headline: profile.headline || "",
        bio: profile.bio || "",
        currentLocation: profile.currentLocation || "",
        countryCode: profile.countryCode || "",
        careerStage: profile.careerStage || "",
        highestEducationLevel: profile.highestEducationLevel || "",
        workAuthorizationStatus: profile.workAuthorizationStatus || "",
      });
      prefForm.reset({
        preferredJobTitles: profile.preferences.preferredJobTitles.join(", "),
        preferredLocations: profile.preferences.preferredLocations.join(", "),
        preferredWorkArrangements: profile.preferences.preferredWorkArrangements.join(", "),
        preferredEmploymentTypes: profile.preferences.preferredEmploymentTypes.join(", "),
        compensationCurrency: profile.preferences.compensationCurrency || "USD",
      });
    }
  }, [profile, profileForm, prefForm]);

  const updateProfileMutation = useMutation({
    mutationFn: (values: z.infer<typeof profileSchema>) =>
      apiFetch<CandidateProfile>("/candidate/profile", {
        method: "PUT",
        body: JSON.stringify({
          ...values,
          countryCode: values.countryCode || null,
          careerStage: values.careerStage || null,
          highestEducationLevel: values.highestEducationLevel || null,
        }),
      }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["candidate-profile"] });
      setStatusMessage("Career profile saved.");
    },
  });

  const updatePrefsMutation = useMutation({
    mutationFn: (values: z.infer<typeof preferencesSchema>) =>
      apiFetch("/candidate/preferences", {
        method: "PUT",
        body: JSON.stringify({
          preferredJobTitles: splitCsv(values.preferredJobTitles),
          preferredLocations: splitCsv(values.preferredLocations),
          preferredWorkArrangements: splitCsv(values.preferredWorkArrangements),
          preferredEmploymentTypes: splitCsv(values.preferredEmploymentTypes),
          compensationCurrency: values.compensationCurrency || "USD",
        }),
      }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["candidate-profile"] });
      setStatusMessage("Job preferences saved.");
    },
  });

  const addSkillMutation = useMutation({
    mutationFn: (values: z.infer<typeof skillSchema>) =>
      apiFetch("/candidate/skills", {
        method: "POST",
        body: JSON.stringify(values),
      }),
    onSuccess: () => {
      skillForm.reset({ skillName: "", proficiencyLevel: "INTERMEDIATE" });
      queryClient.invalidateQueries({ queryKey: ["candidate-profile"] });
      setStatusMessage("Skill added to your verified profile.");
    },
  });

  const deleteSkillMutation = useMutation({
    mutationFn: (skillId: string) =>
      apiFetch(`/candidate/skills/${skillId}`, { method: "DELETE" }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["candidate-profile"] });
    },
  });

  if (isLoading || !profile) {
    return (
      <div className="container py-10 max-w-5xl">
        <Card className="bg-white border-slate-200">
          <CardHeader>
            <CardTitle className="text-lg">Loading your career workspace...</CardTitle>
            <CardDescription>Fetching your private profile and preferences.</CardDescription>
          </CardHeader>
        </Card>
      </div>
    );
  }

  const hasBasics = Boolean(profile.headline && profile.careerStage);
  const hasSkills = profile.skills.length > 0;
  const hasPreferences = profile.preferences.preferredJobTitles.length > 0;

  return (
    <div className="container py-10 max-w-5xl space-y-8">
      {/* Header & Onboarding Progress Card */}
      <div className="flex flex-col md:flex-row md:items-end justify-between gap-4">
        <div>
          <p className="text-xs font-medium uppercase tracking-wider text-primary mb-1">
            Candidate Workspace
          </p>
          <h1 className="text-3xl font-heading font-bold tracking-tight text-slate-900">
            {profile.firstName} {profile.lastName}
          </h1>
          <p className="text-sm text-slate-600 mt-0.5">{profile.email}</p>
        </div>
        <Badge
          variant="outline"
          className="w-fit bg-white border-slate-200 text-slate-700 font-medium py-1.5 px-3"
        >
          Profile completeness: <span className="ml-1 font-mono font-semibold text-primary">{profile.profileCompletenessPercentage}%</span>
        </Badge>
      </div>

      {/* Simple 3-Step Onboarding Checklist */}
      <Card className="bg-white border-slate-200 shadow-[0_1px_2px_rgba(15,23,42,0.04)]">
        <CardHeader className="pb-3">
          <div className="flex items-center justify-between gap-4">
            <div>
              <CardTitle className="text-base font-semibold text-slate-900">
                Quick Onboarding Checklist
              </CardTitle>
              <CardDescription className="text-xs">
                Complete these 3 lightweight steps so NexJob can match you accurately when jobs are indexed.
              </CardDescription>
            </div>
            <span className="font-mono text-xs font-semibold text-slate-700">
              {[hasBasics, hasSkills, hasPreferences].filter(Boolean).length} / 3 complete
            </span>
          </div>
          <Progress value={profile.profileCompletenessPercentage} className="h-2 mt-3" />
        </CardHeader>
        <CardContent className="pt-2">
          <div className="grid sm:grid-cols-3 gap-3">
            <button
              type="button"
              onClick={() => setActiveTab("overview")}
              className="flex items-center gap-2.5 rounded-lg border border-slate-200 bg-slate-50/70 hover:bg-slate-100/80 p-3 text-left transition-colors"
            >
              {hasBasics ? (
                <CheckCircle2 className="h-4 w-4 text-emerald-600 shrink-0" />
              ) : (
                <Circle className="h-4 w-4 text-slate-400 shrink-0" />
              )}
              <div>
                <div className="text-xs font-semibold text-slate-900">1. Headline &amp; Stage</div>
                <div className="text-xs text-slate-500">Role focus &amp; background</div>
              </div>
            </button>

            <button
              type="button"
              onClick={() => setActiveTab("skills")}
              className="flex items-center gap-2.5 rounded-lg border border-slate-200 bg-slate-50/70 hover:bg-slate-100/80 p-3 text-left transition-colors"
            >
              {hasSkills ? (
                <CheckCircle2 className="h-4 w-4 text-emerald-600 shrink-0" />
              ) : (
                <Circle className="h-4 w-4 text-slate-400 shrink-0" />
              )}
              <div>
                <div className="text-xs font-semibold text-slate-900">2. Core Skills</div>
                <div className="text-xs text-slate-500">{profile.skills.length} added so far</div>
              </div>
            </button>

            <button
              type="button"
              onClick={() => setActiveTab("preferences")}
              className="flex items-center gap-2.5 rounded-lg border border-slate-200 bg-slate-50/70 hover:bg-slate-100/80 p-3 text-left transition-colors"
            >
              {hasPreferences ? (
                <CheckCircle2 className="h-4 w-4 text-emerald-600 shrink-0" />
              ) : (
                <Circle className="h-4 w-4 text-slate-400 shrink-0" />
              )}
              <div>
                <div className="text-xs font-semibold text-slate-900">3. Job Preferences</div>
                <div className="text-xs text-slate-500">Titles, remote &amp; location</div>
              </div>
            </button>
          </div>
        </CardContent>
      </Card>

      {statusMessage && (
        <div className="p-3.5 rounded-lg bg-emerald-50 border border-emerald-200 text-emerald-800 text-sm flex items-center gap-2">
          <CheckCircle2 className="h-4 w-4 text-emerald-600 shrink-0" />
          <span>{statusMessage}</span>
        </div>
      )}

      <Separator className="bg-slate-200" />

      <Tabs value={activeTab} onValueChange={setActiveTab} className="w-full">
        <TabsList className="grid w-full grid-cols-3 bg-slate-100 p-1 rounded-lg">
          <TabsTrigger value="overview" className="gap-2 data-[state=active]:bg-white data-[state=active]:text-slate-900 data-[state=active]:shadow-sm">
            <Briefcase className="h-4 w-4" />
            Profile Overview
          </TabsTrigger>
          <TabsTrigger value="skills" className="gap-2 data-[state=active]:bg-white data-[state=active]:text-slate-900 data-[state=active]:shadow-sm">
            <Award className="h-4 w-4" />
            Skills ({profile.skills.length})
          </TabsTrigger>
          <TabsTrigger value="preferences" className="gap-2 data-[state=active]:bg-white data-[state=active]:text-slate-900 data-[state=active]:shadow-sm">
            <SlidersHorizontal className="h-4 w-4" />
            Preferences
          </TabsTrigger>
        </TabsList>

        <TabsContent value="overview" className="mt-6">
          <Card className="bg-white border-slate-200 shadow-[0_1px_2px_rgba(15,23,42,0.04)]">
            <CardHeader>
              <CardTitle className="text-lg">Career Profile</CardTitle>
              <CardDescription>
                Structured attributes used for deterministic eligibility and explainable matching.
              </CardDescription>
            </CardHeader>
            <CardContent>
              <Form {...profileForm}>
                <form
                  onSubmit={profileForm.handleSubmit((v) => updateProfileMutation.mutate(v))}
                  className="space-y-5"
                >
                  <FormField
                    control={profileForm.control}
                    name="headline"
                    render={({ field }) => (
                      <FormItem>
                        <FormLabel className="text-slate-700">Professional headline</FormLabel>
                        <FormControl>
                          <Input placeholder="e.g. Fullstack Java & React Engineer" className="bg-white" {...field} />
                        </FormControl>
                        <FormMessage />
                      </FormItem>
                    )}
                  />
                  <div className="grid sm:grid-cols-2 gap-4">
                    <FormField
                      control={profileForm.control}
                      name="careerStage"
                      render={({ field }) => (
                        <FormItem>
                          <FormLabel className="text-slate-700">Career stage</FormLabel>
                          <Select onValueChange={field.onChange} value={field.value}>
                            <FormControl>
                              <SelectTrigger className="bg-white">
                                <SelectValue placeholder="Select career stage" />
                              </SelectTrigger>
                            </FormControl>
                            <SelectContent>
                              <SelectItem value="STUDENT">Student</SelectItem>
                              <SelectItem value="FRESH_GRADUATE">Fresh Graduate</SelectItem>
                              <SelectItem value="ENTRY_LEVEL">Entry Level</SelectItem>
                              <SelectItem value="MID_CAREER">Mid-Career</SelectItem>
                              <SelectItem value="SENIOR_PROFESSIONAL">Senior Professional</SelectItem>
                              <SelectItem value="CAREER_SWITCHER">Career Switcher</SelectItem>
                              <SelectItem value="RETURNING_PROFESSIONAL">Returning Professional</SelectItem>
                            </SelectContent>
                          </Select>
                          <FormMessage />
                        </FormItem>
                      )}
                    />
                    <FormField
                      control={profileForm.control}
                      name="highestEducationLevel"
                      render={({ field }) => (
                        <FormItem>
                          <FormLabel className="text-slate-700">Highest education</FormLabel>
                          <Select onValueChange={field.onChange} value={field.value}>
                            <FormControl>
                              <SelectTrigger className="bg-white">
                                <SelectValue placeholder="Select education level" />
                              </SelectTrigger>
                            </FormControl>
                            <SelectContent>
                              <SelectItem value="HIGH_SCHOOL">High School</SelectItem>
                              <SelectItem value="ASSOCIATE">Associate</SelectItem>
                              <SelectItem value="BACHELOR">Bachelor's Degree</SelectItem>
                              <SelectItem value="MASTER">Master's Degree</SelectItem>
                              <SelectItem value="DOCTORATE">Doctorate</SelectItem>
                              <SelectItem value="BOOTCAMP">Bootcamp / Certificate</SelectItem>
                              <SelectItem value="SELF_TAUGHT">Self-Taught</SelectItem>
                            </SelectContent>
                          </Select>
                          <FormMessage />
                        </FormItem>
                      )}
                    />
                  </div>
                  <div className="grid sm:grid-cols-2 gap-4">
                    <FormField
                      control={profileForm.control}
                      name="currentLocation"
                      render={({ field }) => (
                        <FormItem>
                          <FormLabel className="text-slate-700">Current location</FormLabel>
                          <FormControl>
                            <Input placeholder="e.g. Bengaluru, India" className="bg-white" {...field} />
                          </FormControl>
                          <FormMessage />
                        </FormItem>
                      )}
                    />
                    <FormField
                      control={profileForm.control}
                      name="workAuthorizationStatus"
                      render={({ field }) => (
                        <FormItem>
                          <FormLabel className="text-slate-700">Work authorization</FormLabel>
                          <FormControl>
                            <Input placeholder="e.g. Indian Citizen / US Citizen / H1B" className="bg-white" {...field} />
                          </FormControl>
                          <FormMessage />
                        </FormItem>
                      )}
                    />
                  </div>
                  <FormField
                    control={profileForm.control}
                    name="bio"
                    render={({ field }) => (
                      <FormItem>
                        <FormLabel className="text-slate-700">Summary / Bio</FormLabel>
                        <FormControl>
                          <Textarea
                            rows={4}
                            placeholder="Brief summary of your background and target roles..."
                            className="bg-white"
                            {...field}
                          />
                        </FormControl>
                        <FormMessage />
                      </FormItem>
                    )}
                  />
                  <div className="flex justify-end">
                    <Button type="submit" disabled={updateProfileMutation.isPending}>
                      {updateProfileMutation.isPending ? "Saving..." : "Save profile"}
                    </Button>
                  </div>
                </form>
              </Form>
            </CardContent>
          </Card>
        </TabsContent>

        <TabsContent value="skills" className="mt-6">
          <Card className="bg-white border-slate-200 shadow-[0_1px_2px_rgba(15,23,42,0.04)]">
            <CardHeader>
              <CardTitle className="text-lg">Verified Skills</CardTitle>
              <CardDescription>
                Add your core skills manually, or confirm AI-extracted skills when Resume Intelligence launches in Phase 6.
              </CardDescription>
            </CardHeader>
            <CardContent className="space-y-6">
              <Form {...skillForm}>
                <form
                  onSubmit={skillForm.handleSubmit((v) => addSkillMutation.mutate(v))}
                  className="flex flex-col sm:flex-row gap-3"
                >
                  <FormField
                    control={skillForm.control}
                    name="skillName"
                    render={({ field }) => (
                      <FormItem className="flex-1">
                        <FormControl>
                          <Input placeholder="e.g. Java 21, Spring Boot, React" className="bg-white" {...field} />
                        </FormControl>
                        <FormMessage />
                      </FormItem>
                    )}
                  />
                  <FormField
                    control={skillForm.control}
                    name="proficiencyLevel"
                    render={({ field }) => (
                      <FormItem className="w-full sm:w-44">
                        <Select onValueChange={field.onChange} value={field.value}>
                          <FormControl>
                            <SelectTrigger className="bg-white">
                              <SelectValue />
                            </SelectTrigger>
                          </FormControl>
                          <SelectContent>
                            <SelectItem value="BEGINNER">Beginner</SelectItem>
                            <SelectItem value="INTERMEDIATE">Intermediate</SelectItem>
                            <SelectItem value="ADVANCED">Advanced</SelectItem>
                            <SelectItem value="EXPERT">Expert</SelectItem>
                          </SelectContent>
                        </Select>
                      </FormItem>
                    )}
                  />
                  <Button type="submit" disabled={addSkillMutation.isPending}>
                    <Plus className="h-4 w-4 mr-1.5" />
                    Add skill
                  </Button>
                </form>
              </Form>

              <Separator className="bg-slate-100" />

              <div className="flex flex-wrap gap-2">
                {profile.skills.length === 0 ? (
                  <p className="text-sm text-slate-500">
                    No skills added yet. Add 3–5 core skills above to power job matching.
                  </p>
                ) : (
                  profile.skills.map((skill) => (
                    <Badge
                      key={skill.id}
                      variant="secondary"
                      className="py-1.5 px-3 gap-2 text-sm bg-slate-100 text-slate-800 border border-slate-200 hover:bg-slate-100"
                    >
                      <span className="font-medium">{skill.skillName}</span>
                      {skill.proficiencyLevel && (
                        <span className="text-xs text-slate-500 font-normal">
                          · {skill.proficiencyLevel}
                        </span>
                      )}
                      <button
                        type="button"
                        onClick={() => skill.id && deleteSkillMutation.mutate(skill.id)}
                        className="text-slate-400 hover:text-rose-600 transition-colors ml-0.5"
                        aria-label={`Remove ${skill.skillName}`}
                      >
                        <Trash2 className="h-3.5 w-3.5" />
                      </button>
                    </Badge>
                  ))
                )}
              </div>
            </CardContent>
          </Card>
        </TabsContent>

        <TabsContent value="preferences" className="mt-6">
          <Card className="bg-white border-slate-200 shadow-[0_1px_2px_rgba(15,23,42,0.04)]">
            <CardHeader>
              <CardTitle className="text-lg">Search &amp; Employment Preferences</CardTitle>
              <CardDescription>
                Comma-separated targets used to rank personalized recommendations from the central catalogue.
              </CardDescription>
            </CardHeader>
            <CardContent>
              <Form {...prefForm}>
                <form
                  onSubmit={prefForm.handleSubmit((v) => updatePrefsMutation.mutate(v))}
                  className="space-y-5"
                >
                  <FormField
                    control={prefForm.control}
                    name="preferredJobTitles"
                    render={({ field }) => (
                      <FormItem>
                        <FormLabel className="text-slate-700">Target job titles</FormLabel>
                        <FormControl>
                          <Input placeholder="e.g. Software Engineer, Backend Developer" className="bg-white" {...field} />
                        </FormControl>
                        <FormMessage />
                      </FormItem>
                    )}
                  />
                  <FormField
                    control={prefForm.control}
                    name="preferredLocations"
                    render={({ field }) => (
                      <FormItem>
                        <FormLabel className="text-slate-700">Preferred locations</FormLabel>
                        <FormControl>
                          <Input placeholder="e.g. Remote, Bengaluru, Hyderabad" className="bg-white" {...field} />
                        </FormControl>
                        <FormMessage />
                      </FormItem>
                    )}
                  />
                  <div className="grid sm:grid-cols-2 gap-4">
                    <FormField
                      control={prefForm.control}
                      name="preferredWorkArrangements"
                      render={({ field }) => (
                        <FormItem>
                          <FormLabel className="text-slate-700">Work arrangements</FormLabel>
                          <FormControl>
                            <Input placeholder="REMOTE, HYBRID, ON_SITE" className="bg-white" {...field} />
                          </FormControl>
                          <FormMessage />
                        </FormItem>
                      )}
                    />
                    <FormField
                      control={prefForm.control}
                      name="preferredEmploymentTypes"
                      render={({ field }) => (
                        <FormItem>
                          <FormLabel className="text-slate-700">Employment types</FormLabel>
                          <FormControl>
                            <Input placeholder="FULL_TIME, INTERNSHIP, CONTRACT" className="bg-white" {...field} />
                          </FormControl>
                          <FormMessage />
                        </FormItem>
                      )}
                    />
                  </div>
                  <div className="flex justify-end">
                    <Button type="submit" disabled={updatePrefsMutation.isPending}>
                      {updatePrefsMutation.isPending ? "Saving..." : "Save preferences"}
                    </Button>
                  </div>
                </form>
              </Form>
            </CardContent>
          </Card>
        </TabsContent>
      </Tabs>
    </div>
  );
}

function splitCsv(value?: string): string[] {
  if (!value) return [];
  return value
    .split(",")
    .map((item) => item.trim())
    .filter(Boolean);
}
