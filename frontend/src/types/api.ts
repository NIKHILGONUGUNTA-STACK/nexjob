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

export interface CompanyRegistryItem {
  id: string;
  name: string;
  slug: string;
  websiteUrl: string | null;
  careersUrl: string | null;
  logoUrl: string | null;
  industry: string | null;
  category: string;
  companyType: string;
  companyStage: string;
  headquarters: string | null;
  hiringCities: string | null;
  priority: string;
  active: boolean;
}

export interface JobSourceItem {
  id: string;
  companyId: string | null;
  companyName: string;
  companyLogoUrl: string | null;
  name: string;
  sourceType: string;
  atsProvider: string | null;
  atsCompanySlug: string | null;
  boardUrl: string | null;
  enabled: boolean;
  syncIntervalMinutes: number;
  syncStatus: string;
  lastSyncedAt: string | null;
  lastSuccessfulSyncAt: string | null;
  consecutiveFailureCount: number;
  lastErrorMessage: string | null;
  activeJobCount: number;
}

export interface SyncResult {
  jobSourceId: string;
  sourceName: string;
  status: string;
  fetchedCount: number;
  insertedCount: number;
  updatedCount: number;
  expiredCount: number;
  errorMessage: string | null;
}

export interface HarvestedJobListing {
  id: string;
  companyName: string;
  companyLogoUrl: string | null;
  companyCategory: string;
  title: string;
  location: string;
  workArrangement: string;
  employmentType: string;
  experienceLabel: string;
  salaryLabel: string;
  skills: string[];
  descriptionRaw: string;
  externalUrl: string;
  firstSeenAt: string;
  lastSeenAt: string;
}

export interface CanonicalJobListing {
  id: string;
  companyName: string;
  companyLogoUrl: string | null;
  companyCategory: string;
  title: string;
  location: string;
  workArrangement: string;
  employmentType: string;
  seniorityLevel: string;
  experienceLabel: string;
  salaryLabel: string;
  skills: string[];
  requirements: string[];
  descriptionClean: string;
  applyUrl: string;
  listingStatus: string;
  enrichmentSource: string;
  hiringTrack: string;
  programStatus: string | null;
  tentativeWindow: string | null;
  sourceCount: number;
  lastSeenAt: string;
}

export interface PagedJobsResponse {
  items: CanonicalJobListing[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  hasNext: boolean;
  hasPrevious: boolean;
}

export interface JobFacetsResponse {
  totalActive: number;
  internshipCount: number;
  fullTimeCount: number;
  offCampusCount: number;
  companies: string[];
  cities: string[];
}
