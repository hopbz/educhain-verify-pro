import { LucideIcon } from "lucide-react";

export default function PageHeader({
  eyebrow,
  title,
  description,
  icon: Icon,
  action,
}: {
  eyebrow: string;
  title: string;
  description: string;
  icon?: LucideIcon;
  action?: React.ReactNode;
}) {
  return (
    <div className="mb-7 flex flex-col gap-5 md:flex-row md:items-end md:justify-between">
      <div>
        <div className="mb-3 flex items-center gap-2">
          {Icon && <Icon className="h-4 w-4 text-[#16776f]" strokeWidth={1.9} />}
          <p className="label text-[#16776f]">{eyebrow}</p>
        </div>
        <h1 className="page-title">{title}</h1>
        <p className="page-copy">{description}</p>
      </div>
      {action && <div className="shrink-0">{action}</div>}
    </div>
  );
}
