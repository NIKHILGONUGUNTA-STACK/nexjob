import { Card, CardContent, CardFooter, CardHeader } from "@/components/ui/card";
import { Skeleton } from "@/components/ui/skeleton";

export function JobCardSkeleton() {
  return (
    <Card className="bg-white/90 backdrop-blur-sm border border-stone-300/70 rounded-2xl shadow-[0_2px_12px_rgba(28,25,23,0.04)] flex flex-col justify-between">
      <div>
        <CardHeader className="pb-2.5">
          <div className="flex items-start justify-between gap-3">
            <div className="flex items-center gap-3 flex-1">
              <Skeleton className="h-10 w-10 rounded-xl bg-stone-200/80" />
              <div className="space-y-2 flex-1">
                <Skeleton className="h-3 w-24 rounded-md bg-stone-200/70" />
                <Skeleton className="h-4 w-4/5 rounded-md bg-stone-200/90" />
              </div>
            </div>
            <Skeleton className="h-8 w-8 rounded-xl bg-stone-100 border border-stone-200/80" />
          </div>
        </CardHeader>

        <CardContent className="pb-3 space-y-3">
          <div className="flex flex-wrap gap-1.5">
            <Skeleton className="h-5 w-16 rounded-full bg-stone-200/70" />
            <Skeleton className="h-5 w-16 rounded-full bg-stone-200/60" />
            <Skeleton className="h-5 w-20 rounded-full bg-stone-200/60" />
          </div>
          <div className="flex gap-1.5">
            <Skeleton className="h-5 w-14 rounded-md bg-stone-100" />
            <Skeleton className="h-5 w-16 rounded-md bg-stone-100" />
            <Skeleton className="h-5 w-12 rounded-md bg-stone-100" />
          </div>
          <div className="space-y-1.5">
            <Skeleton className="h-3 w-full rounded-md bg-stone-100" />
            <Skeleton className="h-3 w-5/6 rounded-md bg-stone-100" />
          </div>
          <div className="flex items-center gap-4">
            <Skeleton className="h-3 w-28 rounded-md bg-stone-100" />
            <Skeleton className="h-3 w-20 rounded-md bg-stone-100" />
          </div>
        </CardContent>
      </div>

      <CardFooter className="pt-3 border-t border-stone-200/70 bg-stone-50/40 rounded-b-2xl flex items-center justify-between">
        <Skeleton className="h-3 w-20 rounded-md bg-stone-200/70" />
        <Skeleton className="h-8 w-20 rounded-xl bg-stone-300/70" />
      </CardFooter>
    </Card>
  );
}
