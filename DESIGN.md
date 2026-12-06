# NexJob — Design System & Brand Kit (`DESIGN.md`)
**Document Identifier:** `DESIGN.md`  
**Status:** Mandatory UI & Visual Design Specification  
**Theme Policy:** **Light Mode Only** (High-contrast editorial SaaS aesthetic)  
**Component Policy:** **100% Official `shadcn/ui` Primitives** (`@/components/ui/*` via official `shadcn` CLI; zero external UI libraries or unofficial component registries)

---

## 1. Brand Identity & Visual Direction

**NexJob** is an enterprise-grade **Agentic Career Intelligence SaaS**. Its visual language must feel **calm, trustworthy, crisp, and editorial**—closer to **Linear, Stripe, and Vercel** than a cluttered job board.

### Core Design Principles:
1. **Light Mode Only:** Crisp pure white (`#FFFFFF`) cards resting on ultra-subtle cool alabaster (`#F8FAFC`) canvas surfaces, separated by 1px hairline borders (`#E2E8F0`) rather than heavy drop shadows.
2. **Clarity Over Density:** Generous whitespace, clear visual hierarchy, and scannable metadata badges so candidates can process eligibility and match scores in under 2 seconds.
3. **Calm Precision:** Deep ink-slate typography (`#0F172A`) paired with a focused **Cobalt Indigo** primary action color (`#2563EB`) and **Emerald** (`#059669`) / **Amber** (`#D97706`) semantic indicators for eligibility and profile completeness.
4. **Simple, Frictionless Onboarding:** New candidates go from registration to a usable profile in **3 simple steps** without overwhelming multi-page forms.
5. **Strict Official `shadcn/ui` Composition:** Every button, input, card, badge, tab, select, and form control originates from `npx shadcn@latest add ...` in `@/components/ui/`.

---

## 2. Color System & Light-Mode Tokens

All tokens are defined as HSL CSS variables in [`frontend/src/index.css`](file:///c:/Users/nikhi/nexjob/frontend/src/index.css) with **no `.dark` class**.

| Token | Hex Equivalent | HSL Value | Usage |
| :--- | :--- | :--- | :--- |
| `--background` | `#F8FAFC` | `210 40% 98%` | Page canvas background (soft cool alabaster) |
| `--foreground` | `#0F172A` | `222.2 84% 4.9%` | Primary headings and body copy |
| `--card` | `#FFFFFF` | `0 0% 100%` | Elevated surface cards, auth panels, workspace tabs |
| `--card-foreground` | `#0F172A` | `222.2 84% 4.9%` | Text inside cards |
| `--primary` | `#2563EB` | `221.2 83.2% 53.3%` | Primary CTAs, active indicators, brand mark |
| `--primary-foreground` | `#FFFFFF` | `210 40% 98%` | Text on primary buttons |
| `--secondary` | `#F1F5F9` | `210 40% 96.1%` | Secondary buttons, subtle pill badges |
| `--secondary-foreground` | `#1E293B` | `222.2 47.4% 11.2%` | Text on secondary surfaces |
| `--muted` | `#F1F5F9` | `210 40% 96.1%` | Subtle wells, code/status containers |
| `--muted-foreground` | `#64748B` | `215.4 16.3% 46.9%` | Helper text, subtitles, timestamps |
| `--accent` | `#EFF6FF` | `214 95% 93%` | Hover highlights, active tab/nav tint |
| `--accent-foreground` | `#1D4ED8` | `224 76% 48%` | Active accent text |
| `--destructive` | `#DC2626` | `0 84.2% 60.2%` | Validation errors, delete actions |
| `--border` | `#E2E8F0` | `214.3 31.8% 91.4%` | Hairline 1px borders |
| `--input` | `#CBD5E1` | `214.3 31.8% 85%` | Input field borders |
| `--ring` | `#2563EB` | `221.2 83.2% 53.3%` | Focus ring |
| `--radius` | `0.625rem` (`10px`) | — | Clean, modern SaaS corner radius |

### Semantic Status Palette (Tailwind Utilities):
- **Eligible / Verified / Healthy:** `bg-emerald-50 text-emerald-700 border-emerald-200`
- **Uncertain / Pending Review:** `bg-amber-50 text-amber-700 border-amber-200`
- **Ineligible / Error:** `bg-rose-50 text-rose-700 border-rose-200`
- **AI / Agentic Insight:** `bg-indigo-50 text-indigo-700 border-indigo-200`

---

## 3. Typography & Type Scale

NexJob uses a **3-slot typography system** loaded via Google Fonts in [`frontend/index.html`](file:///c:/Users/nikhi/nexjob/frontend/index.html) and mapped in [`frontend/tailwind.config.ts`](file:///c:/Users/nikhi/nexjob/frontend/tailwind.config.ts):

| Slot | Font Family | Weights | Usage |
| :--- | :--- | :--- | :--- |
| **Display / Headings** (`font-heading`) | **Plus Jakarta Sans** | `600`, `700`, `800` | Page titles, hero headlines, section headers (`tracking-tight`) |
| **Body / UI** (`font-sans`) | **Inter** | `400`, `500`, `600` | Form labels, descriptions, cards, navigation, buttons |
| **Code / Telemetry** (`font-mono`) | **JetBrains Mono** | `400`, `500` | API paths, health probes, provenance IDs, tabular numbers |

### Type Scale Rules:
- **Hero Headline:** `text-3xl sm:text-4xl font-heading font-bold tracking-tight text-slate-900`
- **Page Title:** `text-2xl font-heading font-bold tracking-tight text-slate-900`
- **Card Title:** `text-lg font-heading font-semibold text-slate-900`
- **Body Copy:** `text-sm leading-relaxed text-slate-600`
- **Micro Metadata / Labels:** `text-xs font-medium uppercase tracking-wider text-slate-500`

---

## 4. Layout Grid, Spacing & Elevation

- **Max Container Width:** `max-w-6xl` (`1152px`) for workspace & landing views; `max-w-md` (`448px`) for focused auth cards.
- **Navigation Bar:** Sticky `h-16` white header (`bg-white/90 backdrop-blur border-b border-slate-200`) with brand mark on the left, clean centered/left navigation links, and clear CTA / user pill on the right.
- **Surface Elevation:** Rely on crisp `border border-slate-200 bg-white` with subtle `shadow-[0_1px_2px_rgba(15,23,42,0.04)]`—avoid heavy blurred shadows.
- **Spacing Rhythm:** Consistent `4px` base grid (`gap-4`, `gap-6`, `p-6`, `py-10`).

---

## 5. Simple User Onboarding Flow (Phase 2 → Phase 7 Alignment)

Onboarding must feel effortless and progressive, never a wall of 20 inputs:

```mermaid
flowchart LR
    S1["1. Quick Account<br/>(Name, Email, Password)"] --> S2["2. 3-Step Profile Setup<br/>(Career Stage & Headline -> Skills -> Preferences)"]
    S2 --> S3["3. Ready for Marketplace<br/>(Browse Jobs & Matching in Phases 5-7)"]
```

1. **Step 1 — Create Account (`/register`):** Minimal 4-field card (`First Name`, `Last Name`, `Email`, `Password`) with clear inline Zod validation and instant redirect into the guided workspace.
2. **Step 2 — Guided Onboarding Checklist (`/profile`):**
   - A clean **Profile Completeness Progress Bar** at the top of `/profile` showing exact next steps (`Headline & Stage`, `Top Skills`, `Job Preferences`).
   - Organized into clean, scannable `Tabs` (`Overview`, `Skills`, `Preferences`) with sensible defaults and zero clutter.
3. **Step 3 — Live System & Future Phases:**
   - The Home page (`/`) acts as a clean **NexJob Platform Overview & Live Status Hub**—showing how **System A (Autonomous Background Discovery)** and **System B (Your Career OS)** work together, with a live backend/Python status indicator and direct entry to Sign In / Workspace.
