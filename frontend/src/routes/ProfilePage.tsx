import { useEffect, useState } from "react";
import { useQuery, useMutation, useQueryClient } from "@tanstack/react-query";
import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import * as z from "zod";
import { Trash2, Plus, CheckCircle2 } from "lucide-react";
import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/components/ui/tabs";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import { Form, FormControl, FormField, FormItem, FormLabel, FormMessage } from "@/components/ui/form";
import { Input } from "@/components/ui/input";
import { Textarea } from "@/components/ui/textarea";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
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
      setStatusMessage("Profile updated successfully.");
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
      setStatusMessage("Preferences updated successfully.");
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
      <div className="container py-8 max-w-4xl">
        <Card>
          <CardHeader>
            <CardTitle>Loading Candidate Workspace...</CardTitle>
          </CardHeader>
        </Card>
      </div>
    );
  }

  return (
    <div className="container py-8 max-w-4xl space-y-6">
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
        <div>
          <h1 className="text-3xl font-bold tracking-tight">
            {profile.firstName} {profile.lastName}
          </h1>
          <p className="text-muted-foreground">{profile.email}</p>
        </div>
        <div className="flex items-center gap-2">
          <Badge variant="outline" className="text-sm py-1 px-3">
            Profile Completeness: {profile.profileCompletenessPercentage}%
          </Badge>
        </div>
      </div>

      {statusMessage && (
        <div className="p-3 rounded-md bg-emerald-950/40 border border-emerald-800 text-emerald-300 text-sm flex items-center gap-2">
          <CheckCircle2 className="h-4 w-4" />
          <span>{statusMessage}</span>
        </div>
      )}

      <Separator />

      <Tabs defaultValue="overview" className="w-full">
        <TabsList className="grid w-full grid-cols-3">
          <TabsTrigger value="overview">Profile Overview</TabsTrigger>
          <TabsTrigger value="skills">Skills ({profile.skills.length})</TabsTrigger>
          <TabsTrigger value="preferences">Job Preferences</TabsTrigger>
        </TabsList>

        <TabsContent value="overview" className="mt-6">
          <Card>
            <CardHeader>
              <CardTitle>Career Profile</CardTitle>
              <CardDescription>
                Structured attributes used for deterministic eligibility and explainable matching.
              </CardDescription>
            </CardHeader>
            <CardContent>
              <Form {...profileForm}>
                <form
                  onSubmit={profileForm.handleSubmit((v) => updateProfileMutation.mutate(v))}
                  className="space-y-4"
                >
                  <FormField
                    control={profileForm.control}
                    name="headline"
                    render={({ field }) => (
                      <FormItem>
                        <FormLabel>Professional Headline</FormLabel>
                        <FormControl>
                          <Input placeholder="e.g. Fullstack Java & React Engineer" {...field} />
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
                          <FormLabel>Career Stage</FormLabel>
                          <Select onValueChange={field.onChange} value={field.value}>
                            <FormControl>
                              <SelectTrigger>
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
                          <FormLabel>Highest Education</FormLabel>
                          <Select onValueChange={field.onChange} value={field.value}>
                            <FormControl>
                              <SelectTrigger>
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
                          <FormLabel>Current Location</FormLabel>
                          <FormControl>
                            <Input placeholder="e.g. Bengaluru, India" {...field} />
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
                          <FormLabel>Work Authorization</FormLabel>
                          <FormControl>
                            <Input placeholder="e.g. Indian Citizen / US Citizen / H1B" {...field} />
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
                        <FormLabel>Summary / Bio</FormLabel>
                        <FormControl>
                          <Textarea
                            rows={4}
                            placeholder="Brief summary of your background and target roles..."
                            {...field}
                          />
                        </FormControl>
                        <FormMessage />
                      </FormItem>
                    )}
                  />
                  <Button type="submit" disabled={updateProfileMutation.isPending}>
                    {updateProfileMutation.isPending ? "Saving..." : "Save Profile"}
                  </Button>
                </form>
              </Form>
            </CardContent>
          </Card>
        </TabsContent>

        <TabsContent value="skills" className="mt-6 space-y-6">
          <Card>
            <CardHeader>
              <CardTitle>Verified Skills</CardTitle>
              <CardDescription>
                Add skills manually or confirm AI-extracted skills in Phase 6.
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
                          <Input placeholder="e.g. Java 21, Spring Boot, React" {...field} />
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
                            <SelectTrigger>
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
                    Add Skill
                  </Button>
                </form>
              </Form>

              <div className="flex flex-wrap gap-2">
                {profile.skills.length === 0 ? (
                  <p className="text-sm text-muted-foreground">No skills added yet.</p>
                ) : (
                  profile.skills.map((skill) => (
                    <Badge key={skill.id} variant="secondary" className="py-1.5 px-3 gap-2 text-sm">
                      <span>{skill.skillName}</span>
                      {skill.proficiencyLevel && (
                        <span className="text-xs text-muted-foreground">({skill.proficiencyLevel})</span>
                      )}
                      <button
                        type="button"
                        onClick={() => skill.id && deleteSkillMutation.mutate(skill.id)}
                        className="text-muted-foreground hover:text-destructive transition-colors"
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
          <Card>
            <CardHeader>
              <CardTitle>Search & Employment Preferences</CardTitle>
              <CardDescription>
                Comma-separated targets used to rank recommendations from the central job catalogue.
              </CardDescription>
            </CardHeader>
            <CardContent>
              <Form {...prefForm}>
                <form
                  onSubmit={prefForm.handleSubmit((v) => updatePrefsMutation.mutate(v))}
                  className="space-y-4"
                >
                  <FormField
                    control={prefForm.control}
                    name="preferredJobTitles"
                    render={({ field }) => (
                      <FormItem>
                        <FormLabel>Target Job Titles</FormLabel>
                        <FormControl>
                          <Input placeholder="e.g. Software Engineer, Backend Developer" {...field} />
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
                        <FormLabel>Preferred Locations</FormLabel>
                        <FormControl>
                          <Input placeholder="e.g. Remote, Bengaluru, Hyderabad" {...field} />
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
                          <FormLabel>Work Arrangements</FormLabel>
                          <FormControl>
                            <Input placeholder="REMOTE, HYBRID, ON_SITE" {...field} />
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
                          <FormLabel>Employment Types</FormLabel>
                          <FormControl>
                            <Input placeholder="FULL_TIME, INTERNSHIP, CONTRACT" {...field} />
                          </FormControl>
                          <FormMessage />
                        </FormItem>
                      )}
                    />
                  </div>
                  <Button type="submit" disabled={updatePrefsMutation.isPending}>
                    {updatePrefsMutation.isPending ? "Saving..." : "Save Preferences"}
                  </Button>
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
