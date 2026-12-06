import { Search, MapPin } from "lucide-react";
import { Input } from "@/components/ui/input";
import { Button } from "@/components/ui/button";
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/components/ui/select";

interface JobSearchBandProps {
  query: string;
  location: string;
  sortBy: string;
  onQueryChange: (value: string) => void;
  onLocationChange: (value: string) => void;
  onSortChange: (value: string) => void;
  onSearch?: () => void;
}

export function JobSearchBand({
  query,
  location,
  sortBy,
  onQueryChange,
  onLocationChange,
  onSortChange,
  onSearch,
}: JobSearchBandProps) {
  return (
    <div className="border-b border-[#E2DFD7] bg-white">
      <div className="container max-w-6xl py-7 space-y-5">
        <div className="flex flex-col sm:flex-row sm:items-end justify-between gap-2">
          <div>
            <h1 className="text-2xl sm:text-3xl font-heading font-bold tracking-tight text-[#27241D]">
              Find Your Next Career Opportunity
            </h1>
            <p className="text-sm text-[#6F6B63] mt-1">
              Centralized, verified roles indexed continuously in the background.
            </p>
          </div>
        </div>

        <form
          onSubmit={(e) => {
            e.preventDefault();
            onSearch?.();
          }}
          className="grid grid-cols-1 md:grid-cols-12 gap-2.5 p-2 rounded-xl border border-[#DAD6CD] bg-[#FAF8F4]"
        >
          <div className="md:col-span-5 relative">
            <Search className="h-4 w-4 text-[#89867E] absolute left-3 top-1/2 -translate-y-1/2" />
            <Input
              value={query}
              onChange={(e) => onQueryChange(e.target.value)}
              placeholder="Role, skill, or company..."
              className="pl-9 h-10 bg-white border-[#DAD6CD]"
            />
          </div>

          <div className="md:col-span-3 relative">
            <MapPin className="h-4 w-4 text-[#89867E] absolute left-3 top-1/2 -translate-y-1/2" />
            <Input
              value={location}
              onChange={(e) => onLocationChange(e.target.value)}
              placeholder="Location or Remote"
              className="pl-9 h-10 bg-white border-[#DAD6CD]"
            />
          </div>

          <div className="md:col-span-2">
            <Select value={sortBy} onValueChange={onSortChange}>
              <SelectTrigger className="h-10 bg-white border-[#DAD6CD]">
                <SelectValue placeholder="Sort by" />
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="latest">Sort: Latest</SelectItem>
                <SelectItem value="match">Sort: Best Match</SelectItem>
              </SelectContent>
            </Select>
          </div>

          <div className="md:col-span-2">
            <Button type="submit" className="w-full h-10 font-medium">
              Search Jobs
            </Button>
          </div>
        </form>
      </div>
    </div>
  );
}
