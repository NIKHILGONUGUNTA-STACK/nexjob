import { RotateCcw, BellRing } from "lucide-react";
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
}

interface FeedFilterSidebarProps {
  filters: FilterState;
  employmentOptions: FacetOption[];
  experienceOptions: FacetOption[];
  workModeOptions: FacetOption[];
  onToggleFilter: (group: keyof FilterState, value: string) => void;
  onReset: () => void;
}

export function FeedFilterSidebar({
  filters,
  employmentOptions,
  experienceOptions,
  workModeOptions,
  onToggleFilter,
  onReset,
}: FeedFilterSidebarProps) {
  return (
    <aside className="w-full lg:w-64 shrink-0 space-y-4">
      <Card className="bg-white border-[#E2DFD7] shadow-[0_1px_2px_rgba(39,36,29,0.04)]">
        <CardHeader className="pb-3 flex flex-row items-center justify-between space-y-0">
          <CardTitle className="text-sm font-heading font-semibold text-[#27241D]">
            Filter
          </CardTitle>
          <Button
            type="button"
            variant="ghost"
            size="sm"
            onClick={onReset}
            className="h-7 px-2 text-xs text-[#6F6B63] hover:text-[#27241D]"
          >
            <RotateCcw className="h-3.5 w-3.5 mr-1" />
            Reset
          </Button>
        </CardHeader>

        <CardContent className="space-y-5">
          <FilterGroup
            title="Job Type"
            options={employmentOptions}
            selected={filters.employmentTypes}
            onToggle={(val) => onToggleFilter("employmentTypes", val)}
          />

          <Separator className="bg-[#EFEBE2]" />

          <FilterGroup
            title="Experience"
            options={experienceOptions}
            selected={filters.seniorityLevels}
            onToggle={(val) => onToggleFilter("seniorityLevels", val)}
          />

          <Separator className="bg-[#EFEBE2]" />

          <FilterGroup
            title="Work Type"
            options={workModeOptions}
            selected={filters.workArrangements}
            onToggle={(val) => onToggleFilter("workArrangements", val)}
          />
        </CardContent>
      </Card>

      {/* Job Alert Card */}
      <Card className="bg-[#FAF8F4] border-[#DAD6CD] shadow-none">
        <CardContent className="p-4 text-center space-y-3">
          <div className="mx-auto flex h-10 w-10 items-center justify-center rounded-xl bg-[#EEF6FF] text-primary border border-[#BFDBFE]">
            <BellRing className="h-5 w-5" />
          </div>
          <div className="space-y-1">
            <h4 className="text-sm font-heading font-semibold text-[#27241D]">
              Never Miss a Great Role
            </h4>
            <p className="text-xs text-[#6F6B63] leading-relaxed">
              Get notified when new verified jobs match your profile &amp; filters.
            </p>
          </div>
          <Button variant="default" size="sm" className="w-full text-xs h-8">
            Enable Job Alerts
          </Button>
        </CardContent>
      </Card>
    </aside>
  );
}

function FilterGroup({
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
  return (
    <div className="space-y-2.5">
      <h4 className="text-xs font-semibold text-[#27241D]">{title}</h4>
      <div className="space-y-2">
        {options.map((opt) => {
          const id = `${title}-${opt.value}`;
          const checked = selected.includes(opt.value);
          return (
            <div key={opt.value} className="flex items-center justify-between gap-2">
              <div className="flex items-center gap-2">
                <Checkbox
                  id={id}
                  checked={checked}
                  onCheckedChange={() => onToggle(opt.value)}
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
    </div>
  );
}
