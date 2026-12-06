import type { ReactNode } from "react";
import { Card, CardContent } from "@/components/ui/card";

interface EmptyStateProps {
  icon?: ReactNode;
  title: string;
  description: string;
  action?: ReactNode;
}

export function EmptyState({ icon, title, description, action }: EmptyStateProps) {
  return (
    <Card className="bg-white border-[#E2DFD7] shadow-none">
      <CardContent className="py-12 px-6 flex flex-col items-center text-center space-y-3">
        {icon && (
          <div className="h-11 w-11 rounded-xl bg-[#FAF8F4] border border-[#E2DFD7] flex items-center justify-center text-[#6F6B63]">
            {icon}
          </div>
        )}
        <div className="space-y-1 max-w-sm">
          <h3 className="text-base font-heading font-semibold text-[#27241D]">{title}</h3>
          <p className="text-sm text-[#6F6B63]">{description}</p>
        </div>
        {action && <div className="pt-2">{action}</div>}
      </CardContent>
    </Card>
  );
}
