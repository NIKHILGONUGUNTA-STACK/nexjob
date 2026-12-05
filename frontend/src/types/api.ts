export interface UserSummary {
  id: string;
  email: string;
  firstName: string;
  lastName: string;
  roles: string[];
}

export interface AuthResponse {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
  expiresInSeconds: number;
  user: UserSummary;
}

export interface CandidatePreference {
  preferredJobTitles: string[];
  preferredLocations: string[];
  preferredWorkArrangements: string[];
  preferredEmploymentTypes: string[];
  minimumCompensation: number | null;
  compensationCurrency: string;
  openToRelocation: boolean;
}

export interface EducationItem {
  id?: string;
  institutionName: string;
  degree: string;
  fieldOfStudy?: string | null;
  startYear?: number | null;
  endYear?: number | null;
  gradeOrCgpa?: string | null;
  verifiedByUser?: boolean;
}

export interface ExperienceItem {
  id?: string;
  companyName: string;
  jobTitle: string;
  location?: string | null;
  startDate: string;
  endDate?: string | null;
  current: boolean;
  description?: string | null;
  verifiedByUser?: boolean;
}

export interface SkillItem {
  id?: string;
  skillName: string;
  proficiencyLevel?: string | null;
  yearsOfExperience?: number | null;
  verifiedByUser?: boolean;
}

export interface CandidateProfile {
  id: string;
  userId: string;
  email: string;
  firstName: string;
  lastName: string;
  headline: string | null;
  bio: string | null;
  currentLocation: string | null;
  countryCode: string | null;
  careerStage: string | null;
  totalExperienceMonths: number;
  highestEducationLevel: string | null;
  workAuthorizationStatus: string | null;
  requiresVisaSponsorship: boolean | null;
  profileCompletenessPercentage: number;
  preferences: CandidatePreference;
  educations: EducationItem[];
  experiences: ExperienceItem[];
  skills: SkillItem[];
  updatedAt: string;
}
