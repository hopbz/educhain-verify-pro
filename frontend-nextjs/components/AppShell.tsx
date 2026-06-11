"use client";

import Link from "next/link";
import { usePathname, useRouter } from "next/navigation";
import { clearSession, getSession } from "@/lib/api";
import {
  BadgeCheck,
  FilePlus2,
  Gauge,
  LogOut,
  Menu,
  QrCode,
  ShieldCheck,
  UserCog,
  Users,
  X,
} from "lucide-react";
import clsx from "clsx";
import { useEffect, useMemo, useState, useSyncExternalStore } from "react";

const links = [
  { href: "/dashboard", label: "Tổng quan", icon: Gauge, roles: ["ADMIN", "ISSUER"] },
  { href: "/issue", label: "Cấp chứng chỉ", icon: FilePlus2, roles: ["ADMIN", "ISSUER"] },
  { href: "/certificates", label: "Chứng chỉ", icon: BadgeCheck, roles: ["ADMIN", "ISSUER"] },
  { href: "/students", label: "Sinh viên", icon: Users, roles: ["ADMIN", "ISSUER"] },
  { href: "/users", label: "Tài khoản", icon: UserCog, roles: ["ADMIN"] },
  { href: "/verify", label: "Xác minh", icon: QrCode, roles: ["ADMIN", "ISSUER", "VERIFIER", "STUDENT"] },
];

const subscribeToSession = () => () => {};
const getSessionSnapshot = () => localStorage.getItem("educhain_user");
const getServerSessionSnapshot = () => null;

function initials(name?: string) {
  if (!name) return "DU";
  return name.split(" ").slice(-2).map(part => part[0]).join("").toUpperCase();
}

export default function AppShell({ children }: { children: React.ReactNode }) {
  const pathname = usePathname();
  const router = useRouter();
  const [open, setOpen] = useState(false);
  const sessionSnapshot = useSyncExternalStore(subscribeToSession, getSessionSnapshot, getServerSessionSnapshot);
  const session = useMemo(
    () => sessionSnapshot ? JSON.parse(sessionSnapshot) as ReturnType<typeof getSession> : null,
    [sessionSnapshot]
  );
  useEffect(() => {
    if (!getSession()) router.replace("/");
  }, [router]);

  function logout() {
    clearSession();
    router.push("/");
  }

  const sidebar = (
    <aside className="flex h-full flex-col bg-[#102b2a] px-4 py-5 text-white">
      <div className="flex items-center justify-between px-2">
        <Link href="/dashboard" className="flex items-center gap-3" onClick={() => setOpen(false)}>
          <span className="grid h-10 w-10 place-items-center rounded-xl bg-[#d9eee9] text-[#102b2a]">
            <ShieldCheck className="h-5 w-5" strokeWidth={2.2} />
          </span>
          <span>
            <span className="block text-[15px] font-semibold tracking-[-0.02em]">EduChain</span>
            <span className="block text-[11px] text-white/50">Credential Network</span>
          </span>
        </Link>
        <button className="rounded-lg p-2 text-white/60 lg:hidden" onClick={() => setOpen(false)} aria-label="Đóng menu">
          <X className="h-5 w-5" />
        </button>
      </div>

      <div className="mt-8 px-3 text-[10px] font-semibold uppercase tracking-[0.18em] text-white/35">Workspace</div>
      <nav className="mt-3 space-y-1">
        {links.filter(item => !session?.role || item.roles.includes(session.role)).map(item => {
          const Icon = item.icon;
          const active = pathname === item.href || (item.href !== "/dashboard" && pathname.startsWith(item.href));
          return (
            <Link
              key={item.href}
              href={item.href}
              onClick={() => setOpen(false)}
              className={clsx(
                "group flex items-center gap-3 rounded-xl px-3 py-2.5 text-sm font-medium transition-all duration-300",
                active ? "bg-white text-[#102b2a]" : "text-white/65 hover:bg-white/8 hover:text-white"
              )}
            >
              <Icon className="h-[18px] w-[18px] transition-transform duration-300 group-hover:scale-110" strokeWidth={1.8} />
              {item.label}
            </Link>
          );
        })}
      </nav>

      <div className="mt-auto">
        <div className="mb-3 rounded-2xl border border-white/10 bg-white/[0.05] p-3">
          <div className="mb-3 flex items-center gap-3">
            <span className="grid h-9 w-9 shrink-0 place-items-center rounded-full bg-[#e7763d] text-xs font-bold">
              {initials(session?.fullName)}
            </span>
            <span className="min-w-0">
              <span className="block truncate text-xs font-semibold">{session?.fullName || "Tài khoản"}</span>
              <span className="block truncate text-[11px] text-white/45">{session?.email || "Chưa đăng nhập"}</span>
            </span>
          </div>
          <div className="flex items-center justify-between border-t border-white/10 pt-2.5">
            <span className="rounded-md bg-white/10 px-2 py-1 text-[9px] font-bold tracking-[0.12em] text-white/70">
              {session?.role || "ISSUER"}
            </span>
            <button onClick={logout} className="flex items-center gap-1.5 text-[11px] font-medium text-white/45 hover:text-white">
              <LogOut className="h-3.5 w-3.5" /> Đăng xuất
            </button>
          </div>
        </div>
        <div className="flex items-center gap-2 px-3 text-[10px] text-white/35">
          <span className="status-dot !h-1.5 !w-1.5" /> All systems operational
        </div>
      </div>
    </aside>
  );

  return (
    <div className="min-h-screen bg-[#f4f5f0] lg:grid lg:grid-cols-[248px_1fr]">
      <div className="fixed inset-y-0 left-0 z-40 hidden w-[248px] lg:block">{sidebar}</div>
      {open && (
        <div className="fixed inset-0 z-50 lg:hidden">
          <button className="absolute inset-0 bg-[#071817]/60 backdrop-blur-sm" onClick={() => setOpen(false)} aria-label="Đóng menu" />
          <div className="relative h-full w-[280px]">{sidebar}</div>
        </div>
      )}
      <div className="lg:col-start-2">
        <header className="sticky top-0 z-30 flex h-16 items-center justify-between border-b border-[#dfe3dc] bg-[#f4f5f0]/90 px-4 backdrop-blur-xl md:px-8 lg:px-10">
          <button className="rounded-lg border border-[#dfe3dc] bg-white p-2 lg:hidden" onClick={() => setOpen(true)} aria-label="Mở menu">
            <Menu className="h-5 w-5" />
          </button>
          <div className="hidden items-center gap-2 text-xs text-[#66706d] lg:flex">
            <span className="status-dot" />
            Mạng lưới xác thực đang hoạt động
          </div>
          <div className="flex items-center gap-3">
            <span className="hidden text-right sm:block">
              <span className="block text-xs font-semibold text-[#253331]">{session?.fullName || "Tài khoản"}</span>
              <span className="block text-[10px] text-[#7d8784]">{session?.role || "USER"}</span>
            </span>
            <span className="grid h-9 w-9 place-items-center rounded-full bg-[#102b2a] text-[11px] font-bold text-white">
              {initials(session?.fullName)}
            </span>
          </div>
        </header>
        <main className="mx-auto w-full max-w-[1440px] px-4 py-6 md:px-8 md:py-8 lg:px-10 lg:py-10">
          <div key={pathname} className="page-enter">{children}</div>
        </main>
      </div>
    </div>
  );
}
