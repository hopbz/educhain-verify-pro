import { LucideIcon } from "lucide-react";

const accents = {
  teal: "bg-[#d9eee9] text-[#16776f]",
  orange: "bg-[#fbe5d9] text-[#c45726]",
  navy: "bg-[#e1e8e6] text-[#102b2a]",
  red: "bg-[#f9e1df] text-[#bd4b43]",
};

export default function StatCard({
  label,
  value,
  icon: Icon,
  detail,
  accent = "teal",
}: {
  label: string;
  value: number | string;
  icon: LucideIcon;
  detail?: string;
  accent?: keyof typeof accents;
}) {
  return (
    <div className="card interactive-card group !p-5">
      <div className="flex items-start justify-between">
        <div>
          <p className="text-xs font-medium text-[#66706d]">{label}</p>
          <p className="mt-2 text-[32px] font-semibold leading-none tracking-[-0.04em] text-[#14201f]">{value}</p>
        </div>
        <div className={`grid h-10 w-10 place-items-center rounded-xl transition-transform duration-300 group-hover:rotate-3 group-hover:scale-105 ${accents[accent]}`}>
          <Icon className="h-[18px] w-[18px]" strokeWidth={1.9} />
        </div>
      </div>
      <p className="mt-4 text-[11px] text-[#89918e]">{detail || "Cập nhật theo thời gian thực"}</p>
    </div>
  );
}
