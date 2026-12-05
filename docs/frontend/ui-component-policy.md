# NexJob — Frontend Architecture & Strict shadcn/ui Component Policy
**Document Version:** 1.0.0  
**Status:** Approved Architectural Blueprint  
**Classification:** Core Frontend Specification

---

## 1. Strict UI Component Policy (NON-NEGOTIABLE)

Our frontend architecture enforces a strict, uncompromising component policy:

> **CORE MANDATE**:  
> **All UI primitives must be installed and rendered exclusively from the official `shadcn/ui` component library using the official shadcn CLI.**  
> - Official Site: https://ui.shadcn.com/  
> - Official Docs: https://ui.shadcn.com/docs

### 1.1 Prohibited Practices & Libraries
The following are **strictly forbidden** in the NexJob codebase:
- ❌ **No Material UI (`@mui/*`)**
- ❌ **No Ant Design (`antd`)**
- ❌ **No Chakra UI (`@chakra-ui/*`)**
- ❌ **No Mantine (`@mantine/*`)**
- ❌ **No Bootstrap or React Bootstrap**
- ❌ **No third-party replacement registries or unofficial forks (e.g., `shadcn.io` is prohibited)**
- ❌ **No manual reinvention of base primitives** (e.g., do NOT hand-craft custom button elements, ad-hoc modal overlays, home-grown dropdowns, or custom tooltips).

### 1.2 Official Component Installation Standard
Components must be added via the official shadcn CLI into `@/components/ui/`:
```bash
# Example CLI addition of required primitives
npx shadcn@latest add button card dialog dropdown-menu input label badge tabs table tooltip avatar sheet select separator skeleton scroll-area toast
```

### 1.3 Composition Over Reinvention
Application-specific views (e.g., `JobCard`, `ApplicationKanbanBoard`, `ResumeViewer`, `MatchScoreWidget`) are constructed by **composing official shadcn/ui primitives**. Custom business components may apply domain logic and layout styles, but all underlying buttons, modals, badges, inputs, and popovers must be official shadcn components.

---

## 2. Design System: Tokens, Themes & Typography

NexJob implements a modern, accessible, professional design system leveraging Tailwind CSS CSS variables configured for both Light and Dark themes.

```mermaid
graph TD
    TOKENS["Design Tokens (CSS Variables: hsl(...) colors, radii)"]
    TAILWIND["Tailwind CSS Config (tailwind.config.ts)"]
    SHADCN["Official shadcn/ui Primitives (@/components/ui/*)"]
    FEATURE["Feature Components (JobCard, FilterSidebar, KanbanColumn)"]
    VIEW["Page Views (Marketplace, ApplicationTracker, CareerAgent)"]

    TOKENS --> TAILWIND
    TAILWIND --> SHADCN
    SHADCN --> FEATURE
    FEATURE --> VIEW
```

### 2.1 Color Palette & Semantic Roles
- **Background & Foreground**: Crisp neutral slate surfaces with high-contrast text (`--background`, `--foreground`).
- **Primary**: Deep enterprise indigo/sapphire (`--primary`, `--primary-foreground`), communicating authority, precision, and trust.
- **Secondary & Muted**: Subtle zinc/slate tones for secondary cards, borders, and inactive states.
- **Accent**: Modern teal/cyan highlights for intelligent recommendations and AI features.
- **Destructive**: Clear rose/red for deletion and rejection actions.
- **Success / Warning**: Semantic greens and ambers for application statuses (`OFFER`, `INTERVIEW`, `ASSESSMENT`).

### 2.2 Typography & Spacing
- **Font Family**: Inter or Geist Sans for UI text; JetBrains Mono for technical snippets and provenance hashes.
- **Consistent Spacing Scale**: Strict adherence to the 4px Tailwind grid (`p-2`, `p-4`, `p-6`, `gap-4`).

---

## 3. Frontend Architecture & Directory Layout

```
frontend/
|-- public/
|-- src/
|   |-- assets/
|   |-- components/
|   |   |-- ui/                   # Official shadcn/ui primitives ONLY
|   |   |   |-- button.tsx
|   |   |   |-- card.tsx
|   |   |   |-- dialog.tsx
|   |   |   |-- input.tsx
|   |   |   |-- ...
|   |   |-- common/               # Shared domain widgets (Navbar, Footer, ErrorBoundary)
|   |   |-- jobs/                 # Job marketplace components (JobCard, FilterBar, JobDetailsModal)
|   |   |-- candidate/            # Candidate profile & resume review components
|   |   |-- applications/         # Application kanban, timeline, and tracker components
|   |   |-- agent/                # Interactive Career Agent chat and proposal diff widgets
|   |-- hooks/                    # Custom React hooks (useAuth, useJobs, useAgentTask)
|   |-- lib/
|   |   |-- utils.ts              # shadcn `cn()` helper (clsx + tailwind-merge)
|   |   |-- api-client.ts         # Axios / Fetch client with JWT interceptors
|   |-- routes/                   # React Router route definitions
|   |-- stores/                   # State management (Zustand or React Query)
|   |-- types/                    # TypeScript interfaces matching backend DTOs
|   |-- App.tsx
|   |-- main.tsx
|   |-- index.css                 # Tailwind directives + CSS variables
|-- components.json               # Official shadcn configuration
|-- tailwind.config.ts
|-- tsconfig.json
|-- vite.config.ts
|-- package.json
```

---

## 4. State Management & API Communication

1. **Server State (TanStack Query / React Query)**:
   All server-side queries (job listings, profile data, applications) are managed via React Query. This provides automatic caching, background revalidation, stale-time governance, and optimistic updates.
2. **Client State (Zustand)**:
   Lightweight Zustand stores handle client-only states: active UI filters, theme toggles, and modal visibility.
3. **Type-Safe API Contracts**:
   TypeScript interfaces in `src/types/` match backend Spring Boot DTOs and Python Pydantic models with 100% fidelity.
