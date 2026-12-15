import { useEffect, useRef } from "react";
import { useQuery } from "@tanstack/react-query";
import { apiFetch } from "@/lib/api-client";
import type { JobFacetsResponse } from "@/types/api";

export function AuthShowcasePanel() {
  const panelRef = useRef<HTMLElement>(null);
  const canvasRef = useRef<HTMLCanvasElement>(null);

  const { data: facets } = useQuery({
    queryKey: ["job-facets"],
    queryFn: () => apiFetch<JobFacetsResponse>("/jobs/facets"),
    staleTime: 60000,
  });

  const openCount = facets?.totalActive
    ? `${facets.totalActive.toLocaleString()}+ open roles`
    : "6,900+ open roles";

  useEffect(() => {
    const panel = panelRef.current;
    const canvas = canvasRef.current;
    if (!panel || !canvas) return;
    const ctx = canvas.getContext("2d");
    if (!ctx) return;

    const prefersReduced =
      typeof window !== "undefined" &&
      window.matchMedia("(prefers-reduced-motion: reduce)").matches;

    let width = 0;
    let height = 0;
    let dpr = 1;
    let rafId = 0;
    const spacing = 24;
    const pointer = { x: -9999, y: -9999, active: false };
    const ripples: Array<{ x: number; y: number; radius: number; alpha: number }> = [];

    const resizeCanvas = () => {
      dpr = Math.min(window.devicePixelRatio || 1, 2);
      const rect = panel.getBoundingClientRect();
      width = rect.width;
      height = rect.height;
      canvas.width = Math.max(1, Math.floor(width * dpr));
      canvas.height = Math.max(1, Math.floor(height * dpr));
      ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
    };

    resizeCanvas();
    const ro = typeof ResizeObserver !== "undefined" ? new ResizeObserver(resizeCanvas) : null;
    ro?.observe(panel);

    const onMouseMove = (e: MouseEvent) => {
      const rect = panel.getBoundingClientRect();
      pointer.x = e.clientX - rect.left;
      pointer.y = e.clientY - rect.top;
      pointer.active = true;
    };
    const onMouseLeave = () => {
      pointer.active = false;
    };
    const onClick = (e: MouseEvent) => {
      const rect = panel.getBoundingClientRect();
      ripples.push({
        x: e.clientX - rect.left,
        y: e.clientY - rect.top,
        radius: 0,
        alpha: 1,
      });
    };

    if (!prefersReduced) {
      panel.addEventListener("mousemove", onMouseMove);
      panel.addEventListener("mouseleave", onMouseLeave);
      panel.addEventListener("click", onClick);
    }

    const draw = (now: number) => {
      ctx.clearRect(0, 0, width, height);

      for (let i = ripples.length - 1; i >= 0; i--) {
        ripples[i].radius += 5.5;
        ripples[i].alpha *= 0.96;
        if (ripples[i].alpha < 0.03) ripples.splice(i, 1);
      }

      const cols = Math.ceil(width / spacing) + 1;
      const rows = Math.ceil(height / spacing) + 1;

      for (let r = 0; r < rows; r++) {
        for (let c = 0; c < cols; c++) {
          const bx = c * spacing;
          const by = r * spacing;
          let dx = 0;
          let dy = 0;
          let boost = 0;

          if (pointer.active) {
            const vx = bx - pointer.x;
            const vy = by - pointer.y;
            const dist = Math.hypot(vx, vy);
            const maxDist = 150;
            if (dist < maxDist && dist > 0.001) {
              const force = 1 - dist / maxDist;
              const wave = Math.sin(dist * 0.06 - now * 0.006) * force;
              dx += (vx / dist) * (force * 6 + wave * 3);
              dy += (vy / dist) * (force * 6 + wave * 3);
              boost = Math.max(boost, force);
            }
          }

          for (let k = 0; k < ripples.length; k++) {
            const rp = ripples[k];
            const vx = bx - rp.x;
            const vy = by - rp.y;
            const dist = Math.hypot(vx, vy);
            const band = Math.abs(dist - rp.radius);
            if (band < 48 && dist > 0.001) {
              const strength = (1 - band / 48) * rp.alpha;
              dx += (vx / dist) * strength * 10;
              dy += (vy / dist) * strength * 10;
              boost = Math.max(boost, strength);
            }
          }

          const radius = 1.2 + boost * 1.8;
          const alpha = 0.16 + boost * 0.52;
          ctx.fillStyle = `rgba(29, 78, 216, ${alpha.toFixed(3)})`;
          ctx.beginPath();
          ctx.arc(bx + dx, by + dy, radius, 0, Math.PI * 2);
          ctx.fill();
        }
      }

      if (!prefersReduced) {
        rafId = requestAnimationFrame(draw);
      }
    };

    rafId = requestAnimationFrame(draw);

    return () => {
      cancelAnimationFrame(rafId);
      ro?.disconnect();
      panel.removeEventListener("mousemove", onMouseMove);
      panel.removeEventListener("mouseleave", onMouseLeave);
      panel.removeEventListener("click", onClick);
    };
  }, []);

  return (
    <aside
      ref={panelRef}
      className="relative overflow-hidden lg:col-span-6 bg-[#F3F2FE] lg:border-l border-[#C4C5D7] flex flex-col justify-center px-6 py-6 sm:px-10"
    >
      {/* Interactive Mouse-Reactive Dot-Matrix Water Ripple Canvas */}
      <canvas
        ref={canvasRef}
        className="absolute inset-0 w-full h-full pointer-events-none"
        aria-hidden="true"
      />

      <div className="relative w-full max-w-md mx-auto flex flex-col gap-4">
        {/* Top Live Status Eyebrow */}
        <div className="flex items-center justify-between gap-2">
          <div className="inline-flex items-center gap-2 rounded-full border border-[#C4C5D7] bg-white px-3 py-1">
            <span className="inline-block h-2 w-2 rounded-full bg-[#15803D]" aria-hidden="true" />
            <span className="text-xs font-semibold text-[#1A1B23]">{openCount}</span>
            <span className="text-[#C4C5D7]" aria-hidden="true">·</span>
            <span className="font-mono text-[11px] text-[#434655] tabular-nums">Updated every 30m</span>
          </div>
        </div>

        {/* Editorial Headline */}
        <div className="flex flex-col gap-1.5">
          <h2 className="font-heading text-2xl sm:text-3xl font-normal tracking-tight text-[#1A1B23] text-balance">
            Find your next role in one place
          </h2>
          <p className="text-sm text-[#434655] text-pretty max-w-prose">
            Curated internships and full-time openings from company career pages, startups, and global teams.
          </p>
        </div>

        {/* Seamless 2D Illustration (Exact Stitch Artwork, No Card / No Border) */}
        <div className="w-full py-0.5 mix-blend-multiply">
          <img
            src="/auth-illustration.png"
            alt="Minimal 2D editorial illustration of curated career openings across engineering companies"
            className="w-full max-h-[260px] object-contain mx-auto block"
          />
        </div>

        {/* Bottom Professional Coverage Details */}
        <div className="border-t border-[#C4C5D7] pt-4 grid grid-cols-3 gap-3">
          <div className="flex flex-col gap-0.5">
            <span className="text-sm font-semibold text-[#1A1B23]">Career Pages</span>
            <span className="text-[11px] text-[#434655]">Startups &amp; MNCs</span>
          </div>
          <div className="flex flex-col gap-0.5">
            <span className="text-sm font-semibold text-[#1A1B23]">All Tracks</span>
            <span className="text-[11px] text-[#434655]">Intern &amp; Full-time</span>
          </div>
          <div className="flex flex-col gap-0.5">
            <span className="text-sm font-semibold text-[#1A1B23]">Direct Apply</span>
            <span className="text-[11px] text-[#434655]">Verified sources</span>
          </div>
        </div>
      </div>
    </aside>
  );
}
