import { Card, CardContent, CardFooter, CardHeader } from "@/components/ui/card";
import { Skeleton } from "@/components/ui/skeleton";

export function JobCardSkeleton() {
  return (
    <Card className="bg-white border-[#E2DFD7] rounded-2xl shadow-none">
      <CardHeader className="pb-3">
        <div className="flex items-start justify-between gap-3">
          <div className="flex items-center gap-3 flex-1">
            <Skeleton className="h-10 w-10 rounded-xl bg-[#EFEBE2]" />
            <div className="space-y-2 flex-1">
              <Skeleton className="h-3 w-20 rounded-md bg-[#EFEBE2]" />
              <Skeleton className="h-4 w-3/4 rounded-md bg-[#EFEBE2]" />
            </div>
          </div>
          <Skeleton className="h-7 w-7 rounded-lg bg-[#EFEBE2]" />
        </div>
      </CardHeader>

      <CardContent className="pb-3 space-y-3">
        <div className="flex gap-2">
          <Skeleton className="h-5 w-16 rounded-full bg-[#EFEBE2]" />
          <Skeleton className="h-5 w-20 rounded-full bg-[#EEF6FF]" />
        </div>
        <div className="space-y-1.5">
          <Skeleton className="h-3 w-full rounded-md bg-[#FAF8F4]" />
          <Skeleton className="h-3 w-5/6 rounded-md bg-[#FAF8F4]" />
        </div>
      </CardContent>

      <CardFooter className="pt-3 border-t border-[#EFEBE2] flex items-center justify-between">
        <Skeleton className="h-3.5 w-24 rounded-md bg-[#EFEBE2]" />
        <Skeleton className="h-3 w-12 rounded-md bg-[#FAF8F4]" />
      </CardFooter>
    </Card>
  );
}
