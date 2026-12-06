import { useState } from "react";
import { RotateCcw, BellRing, ChevronDown, ChevronUp } from "lucide-react";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Checkbox } from "@/components/ui/checkbox";
import { Label } from "@/components/ui/label";
import { Button } from "@/components/ui/button";
import { Separator } from "@/components/ui/separator";

export interface FacetOption {
  value: string;
  label: string;
  count: number;
}

export interface FilterState {
  employmentTypes: string[];
  seniorityLevels: string[];
  workArrangements: string[];
  postedWithin: string[];
}

interface FeedFilterSidebarProps {
  filters: FilterState;
  employmentOptions: FacetOption[];
  experienceOptions: FacetOption[];
  workModeOptions: FacetOption[];
  postedOptions: FacetOption[];
  onToggleFilter: (group: keyof FilterState, value: string) => void;
  onReset: () => void;
}

export function FeedFilterSidebar({
  filters,
  employmentOptions,
  experienceOptions,
  workModeOptions,
  postedOptions,
  onToggleFilter,
  onReset,
}: FeedFilterSidebarProps) {
  return (
    <aside className="w-full lg:w-64 shrink-0 space-y-4">
      <Card className="bg-white border-[#E2DFD7] rounded-2xl shadow-[0_1px_3px_rgba(39,36,29,0.03)]">
        <CardHeader className="pb-3 flex flex-row items-center justify-between space-y-0">
          <CardTitle className="text-sm font-heading font-semibold text-[#27241D]">
            Filter
          </CardTitle>
          <Button
            type="button"
            variant="ghost"
            size="sm"
            onClick={onReset}
            className="h-7 px-2.5 rounded-full text-xs text-[#6F6B63] hover:text-[#27241D]"
          >
            <RotateCcw className="h-3.5 w-3.5 mr-1" />
            Reset
          </Button>
        </CardHeader>

        <CardContent className="space-y-4 pt-1">
          <CollapsibleFilterGroup
            title="Job Type"
            options={employmentOptions}
            selected={filters.employmentTypes}
            onToggle={(val) => onToggleFilter("employmentTypes", val)}
          />

          <Separator className="bg-[#EFEBE2]" />

          <CollapsibleFilterGroup
            title="Experience Level"
            options={experienceOptions}
            selected={filters.seniorityLevels}
            onToggle={(val) => onToggleFilter("seniorityLevels", val)}
          />

          <Separator className="bg-[#EFEBE2]" />

          <CollapsibleFilterGroup
            title="Work Mode"
            options={workModeOptions}
            selected={filters.workArrangements}
            onToggle={(val) => onToggleFilter("workArrangements", val)}
          />

          <Separator className="bg-[#EFEBE2]" />

          <CollapsibleFilterGroup
            title="Posted Within"
            options={postedOptions}
            selected={filters.postedWithin}
            onToggle={(val) => onToggleFilter("postedWithin", val)}
          />
        </CardContent>
      </Card>

      {/* Job Alert Card */}
      <Card className="bg-gradient-to-b from-[#EEF6FF] to-[#F5F5FF] border-[#D9D8FF] rounded-2xl shadow-none">
        <CardContent className="p-5 text-center space-y-3">
          <div className="mx-auto flex h-10 w-10 items-center justify-center rounded-2xl bg-white text-primary border border-[#BFDBFE] shadow-xs">
            <BellRing className="h-5 w-5" />
          </div>
          <div className="space-y-1">
            <h4 className="text-sm font-heading font-semibold text-[#27241D]">
              Never Miss a Great Role
            </h4>
            <p className="text-xs text-[#56524B] leading-relaxed">
              Get notified when new verified jobs match your profile &amp; filters.
            </p>
          </div>
          <Button variant="default" size="sm" className="w-full rounded-xl text-xs h-9 font-medium">
            Create Job Alert
          </Button>
        </CardContent>
      </Card>
    </aside>
  );
}

function CollapsibleFilterGroup({
  title,
  options,
  selected,
  onToggle,
}: {
  title: string;
  options: FacetOption[];
  selected: string[];
  onToggle: (value: string) => void;
}) {
  const [open, setOpen] = useState(true);

  return (
    <div className="space-y-2.5">
      <button
        type="button"
        onClick={() => setOpen((prev) => !prev)}
        className="w-full flex items-center justify-between text-xs font-semibold text-[#27241D] hover:text-primary transition-colors"
      >
        <span>{title}</span>
        {open ? (
          <ChevronUp className="h-3.5 w-3.5 text-[#89867E]" />
        ) : (
          <ChevronDown className="h-3.5 w-3.5 text-[#89867E]" />
        )}
      </button>

      {open && (
        <div className="space-y-2 pt-0.5">
          {options.map((opt) => {
            const id = `${title}-${opt.value}`;
            const checked = selected.includes(opt.value);
            return (
              <div key={opt.value} className="flex items-center justify-between gap-2">
                <div className="flex items-center gap-2.5">
                  <Checkbox
                    id={id}
                    checked={checked}
                    onCheckedChange={() => onToggle(opt.value)}
                    className="rounded-[5px]"
                  />
                  <Label
                    htmlFor={id}
                    className="text-xs font-normal text-[#3D3A33] cursor-pointer"
                  >
                    {opt.label}
                  </Label>
                </div>
                <span className="text-[11px] font-mono text-[#89867E]">{opt.count}</span>
              </div>
            );
          })}
        </div>
      )}
    </div>
  );
}
