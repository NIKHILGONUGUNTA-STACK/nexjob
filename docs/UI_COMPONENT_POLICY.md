# NexJob — Frontend Architecture & Strict shadcn/ui Component Policy
**Document Identifier:** `docs/UI_COMPONENT_POLICY.md`  
**Status:** Mandatory Repository Protocol  
**Phase:** Phase 0 (Product & Engineering Foundation)  
**Classification:** `[CONFIRMED REQUIREMENT]`

---

## 1. Prime Mandate & Non-Negotiable Policy

> **NON-NEGOTIABLE ARCHITECTURAL RULE:**  
> **All frontend UI primitives in NexJob must come exclusively from official `shadcn/ui` components installed through the official `shadcn` CLI into `@/components/ui/`.**  
> - Official Website: https://ui.shadcn.com/  
> - Official Documentation: https://ui.shadcn.com/docs

### 1.1 The shadcn/ui Ownership Model
`shadcn/ui` is not a traditional black-box npm component library dependency. Instead, components are generated as clean, accessible, open-source React source code directly copied into the repository under `@/components/ui/`.

Once installed, **the code is owned by the NexJob codebase**. Developers and AI agents may adjust Tailwind styles or accessibility props on these components, but the underlying base primitives must originate from official shadcn CLI installation commands.

---

## 2. Absolute Prohibitions Matrix

Any pull request, commit, or agent-generated code containing any of the following will be **immediately rejected**:

| Category | Forbidden Technology / Practice | Rationale for Absolute Prohibition |
| :--- | :--- | :--- |
| **Material UI** | ❌ `@mui/material`, `@mui/icons-material`, Emotion, `@emotion/styled` | Heavy CSS-in-JS runtime, massive bundle overhead, conflicting styling engine, visual mismatch with design system. |
| **Ant Design** | ❌ `antd`, `@ant-design/*` | Monolithic CSS bundle, non-standard Tailwind integration, rigid visual styling. |
| **Chakra UI** | ❌ `@chakra-ui/react` | Runtime CSS-in-JS performance penalty, conflicting layout paradigms. |
| **Mantine** | ❌ `@mantine/core`, `@mantine/hooks` | Redundant hooks and component ecosystem conflicting with React Query and Tailwind. |
| **Bootstrap** | ❌ `bootstrap`, `react-bootstrap` | Obsolete utility classes, conflicting reset styles, poor design token integration. |
| **Unofficial Registries** | ❌ `shadcn.io`, third-party ad-hoc registries | Security risks, unvetted dependencies, lack of long-term maintenance, visual inconsistency. |
| **Ad-Hoc Custom Primitives** | ❌ Hand-rolled raw `<button>`, `<input>`, `<dialog>`, or home-grown modals | Bypasses accessibility standards (ARIA, keyboard navigation, focus traps), breaks consistency. |

---

## 3. Official CLI Installation Standard

All UI primitives must be installed using the official CLI:
```bash
# Core primitives installation command
npx shadcn@latest add button card dialog dropdown-menu input label badge tabs table tooltip avatar sheet select separator skeleton scroll-area toast form
```

### 3.1 Components Configuration (`components.json`)
The frontend root must maintain an official `components.json` configuration file:
```json
{
  "$schema": "https://ui.shadcn.com/schema.json",
  "style": "default",
  "rsc": false,
  "tsx": true,
  "tailwind": {
    "config": "tailwind.config.ts",
    "css": "src/index.css",
    "baseColor": "slate",
    "cssVariables": true,
    "prefix": ""
  },
  "aliases": {
    "components": "@/components",
    "utils": "@/lib/utils",
    "ui": "@/components/ui",
    "lib": "@/lib",
    "hooks": "@/hooks"
  }
}
```

---

## 4. Form Handling & Validation Standard

All forms across the NexJob frontend must strictly integrate **`react-hook-form`** with declarative **`zod`** schemas, rendered using official shadcn `Form` components:

```tsx
// Example: Official shadcn Form + Zod Composition
import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import * as z from "zod";
import { Form, FormControl, FormField, FormItem, FormLabel, FormMessage } from "@/components/ui/form";
import { Input } from "@/components/ui/input";
import { Button } from "@/components/ui/button";

const searchFilterSchema = z.object({
  query: z.string().max(100),
  location: z.string().optional(),
});

type SearchFilterValues = z.infer<typeof searchFilterSchema>;

export function JobSearchForm({ onSearch }: { onSearch: (values: SearchFilterValues) => void }) {
  const form = useForm<SearchFilterValues>({
    resolver: zodResolver(searchFilterSchema),
    defaultValues: { query: "", location: "" },
  });

  return (
    <Form {...form}>
      <form onSubmit={form.handleSubmit(onSearch)} className="flex gap-4">
        <FormField
          control={form.control}
          name="query"
          render={({ field }) => (
            <FormItem className="flex-1">
              <FormLabel>Job Title or Keyword</FormLabel>
              <FormControl>
                <Input placeholder="e.g. Software Engineer" {...field} />
              </FormControl>
              <FormMessage />
            </FormItem>
          )}
        />
        <Button type="submit" className="self-end">Search</Button>
      </form>
    </Form>
  );
}
```

---

## 5. Component Composition Patterns

Custom business widgets and complex views must be built by **composing official primitives**:

```mermaid
graph TD
    PRIMITIVES["Official shadcn/ui Primitives (@/components/ui/*)<br/>(Card, Button, Badge, Dialog, Sheet, Table, Tabs)"]
    
    subgraph ComposedWidgets["Composed Domain Components (@/components/*)"]
        W1["JobCard (@/components/jobs/JobCard.tsx)"]
        W2["FilterSidebar (@/components/jobs/FilterSidebar.tsx)"]
        W3["KanbanColumn (@/components/applications/KanbanColumn.tsx)"]
        W4["ResumeReviewCard (@/components/candidate/ResumeReviewCard.tsx)"]
        W5["DiffViewer (@/components/agent/DiffViewer.tsx)"]
    end

    subgraph Views["Page Views (@/routes/*)"]
        V1["MarketplacePage (/jobs)"]
        V2["ApplicationTrackerPage (/workspace/applications)"]
        V3["CandidateProfilePage (/profile)"]
    end

    PRIMITIVES --> ComposedWidgets
    ComposedWidgets --> Views
```

---

## 6. Design Tokens, Theming & Typography

### 6.1 CSS Variables & Palette
NexJob uses a modern, high-contrast, accessible slate palette configured via CSS variables:
- **`--background` / `--foreground`**: Deep slate dark mode (`hsl(222.2, 84%, 4.9%)`) and clean light mode (`hsl(0, 0%, 100%)`).
- **`--primary`**: Enterprise sapphire/indigo (`hsl(221.2, 83.2%, 53.3%)`), signaling security and authority.
- **`--accent`**: Vibrant teal (`hsl(173.4, 80.4%, 40%)`) for recommendations, AI highlights, and match scores.
- **`--destructive`**: Accessible rose (`hsl(0, 84.2%, 60.2%)`) for rejections, withdrawals, and deletes.

### 6.2 Typography Standards
- **Primary Body Font**: Inter or Geist Sans (`font-sans`).
- **Code & Provenance Font**: JetBrains Mono (`font-mono`) for hashes, IDs, and raw snippets.

---

## 7. Gap Resolution Protocol

If a required UI element is not immediately available in official `shadcn/ui`:
1. **First, attempt composition**: Combine existing official primitives (e.g., an expandable accordian list created using `Collapsible` + `Card`).
2. **Second, inspect Radix UI**: Because shadcn is built on Radix UI primitives, check if an unstyled Radix primitive can be styled with Tailwind following shadcn conventions.
3. **If an external widget is strictly necessary**:
   - Document the requirement in an Architectural Decision Record (`ADR`).
   - Explain why composition is impossible.
   - **Obtain explicit user/architect approval before installing any package.**
