# NexJob — Design System & Brand Kit (`DESIGN.md`)
**Document Identifier:** `DESIGN.md`  
**Status:** Mandatory UI & Visual Design Specification  
**Theme Policy:** **Light Mode Only** (Stone + Baby Blue + Sage Green + Indigo Dusk)  
**Component Policy:** **100% Official `shadcn/ui` Primitives** (`@/components/ui/*` via official `shadcn` CLI; zero external UI libraries or unofficial component registries)

---

## 1. Visual Direction & Layout Inspiration

NexJob blends:
1. **Your Saved Palette Swatches (`Stone`, `Baby Blue`, `Sage Green`, `Indigo Dusk`, `Amber Glow`):** Warm, calm editorial Light Mode surfaces with AAA text contrast and soft pastel status pills.
2. **Structured Job Marketplace Layout (Inspired by your reference UI + `interndoor.com`):**
   - **Top Search Band:** Clean, inline multi-field search (`Role / Keyword`, `Location`, `Compensation`, `Sort`, `Search Jobs` primary CTA).
   - **Left Filter Sidebar (`w-64`):** Collapsible filter groups (`Job Type`, `Experience`, `Work Type`) with live facet counts, quick reset, and a compact **Job Alert** card.
   - **Right Feed Area:** Result count header + **Grid / List toggle** + clean white job cards (`Company monogram`, `Title`, `Bookmark/Save`, pastel `Job Type` & `Level` pills, 2-line description, `Compensation / Match %` + `Freshness` footer).

---

## 2. Color System & Light-Mode Tokens

| Role | Palette Source | Hex Equivalent | Usage |
| :--- | :--- | :--- | :--- |
| **Page Canvas** | **Stone 50** | `#FAF8F4` | Warm, glare-free Light Mode canvas |
| **Card Surface** | **Pure White** | `#FFFFFF` | Job cards, sidebar filter card, auth panels |
| **Hairline Border** | **Stone 200** | `#DAD6CD` / `#E2DFD7` | Crisp 1px borders without heavy shadows |
| **Primary Ink** | **Stone 900** | `#27241D` | Headings, job titles, primary text |
| **Muted Ink** | **Stone 600** | `#6F6B63` | Subtitles, descriptions, timestamps |
| **Primary CTA** | **Baby Blue 600** | `#2563EB` | Primary buttons (*Search Jobs*, *Save*, *Sign in*) |
| **Eligible / Verified** | **Sage Green** | `#52924F` on `#F4FBF2` | *Eligible* badges, verified skills, online status |
| **Seniority / Level** | **Indigo Dusk / Baby Blue** | `#6159D5` on `#F5F5FF` | *Mid Level*, *Entry Level*, *AI Copilot* pills |
| **Highlight / Alert** | **Amber Glow** | `#D97706` on `#FFF9EB` | *Uncertain* eligibility, closing-soon tags |

---

## 3. Typography & Type Scale

- **Headings (`font-heading`):** **Plus Jakarta Sans** (`600`, `700`, `800`)
- **UI & Body (`font-sans`):** **Inter** (`400`, `500`, `600`)
- **Telemetry & Counts (`font-mono`):** **JetBrains Mono** (`400`, `500`)

---

## 4. Reusable Component Architecture (`frontend/src/components/`)

Every domain component composes **only** official `shadcn/ui` primitives from `@/components/ui/`:
- `jobs/JobFeedCard.tsx`: Reusable job card supporting both **Grid** and **List** layouts, company monogram, pastel level/type badges, bookmark/save button, and match/eligibility slot.
- `jobs/FeedFilterSidebar.tsx`: Faceted checkbox filter sidebar (`Job Type`, `Experience`, `Work Type`) with live counts, reset action, and Job Alert card.
- `jobs/JobSearchBand.tsx`: Clean top search bar with keyword, location, sort select, and primary search button.
- `common/EmptyState.tsx`: Consistent empty state for zero-result searches or unpopulated tabs.
- `auth/GoogleSignInButton.tsx`: Official Google Sign-In button integrated with `/api/v1/auth/google`.
