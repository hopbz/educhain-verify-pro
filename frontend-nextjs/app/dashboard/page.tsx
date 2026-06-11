"use client";

import AppShell from "@/components/AppShell";
import PageHeader from "@/components/PageHeader";
import StatCard from "@/components/StatCard";
import { api } from "@/lib/api";
import { DashboardStats, VerificationLog } from "@/lib/types";
import {
  ArrowUpRight,
  BadgeCheck,
  CalendarPlus,
  CheckCircle2,
  FileCheck2,
  Fingerprint,
  History,
  Plus,
  QrCode,
  ShieldAlert,
  Users,
} from "lucide-react";
import Link from "next/link";
import { useEffect, useState } from "react";

export default function DashboardPage() {
  const [stats, setStats] = useState<DashboardStats | null>(null);
  const [logs, setLogs] = useState<VerificationLog[]>([]);
  useEffect(() => {
    Promise.all([api.stats(), api.verificationLogs()])
      .then(([statsData, logData]) => {
        setStats(statsData);
        setLogs(logData);
      })
      .catch(console.error);
  }, []);
  const s = stats || {
    totalCertificates: 0,
    activeCertificates: 0,
    revokedCertificates: 0,
    todayIssued: 0,
    totalStudents: 0,
    totalVerifications: 0,
  };
  const validityRate = s.totalCertificates ? Math.round((s.activeCertificates / s.totalCertificates) * 100) : 100;

  return (
    <AppShell>
      <PageHeader
        eyebrow="Tổng quan"
        title="Trung tâm điều hành"
        description="Theo dõi hoạt động phát hành và độ tin cậy của hệ thống chứng chỉ trong một nơi."
        action={
          <Link href="/issue" className="btn-primary gap-2">
            <Plus className="h-4 w-4" /> Cấp chứng chỉ
          </Link>
        }
      />

      <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
        <StatCard label="Tổng chứng chỉ" value={s.totalCertificates} icon={BadgeCheck} detail={`${s.todayIssued} chứng chỉ cấp hôm nay`} accent="navy" />
        <StatCard label="Đang hợp lệ" value={s.activeCertificates} icon={CheckCircle2} detail={`${validityRate}% trên tổng số chứng chỉ`} accent="teal" />
        <StatCard label="Sinh viên" value={s.totalStudents} icon={Users} detail="Danh tính đã được ghi nhận" accent="orange" />
        <StatCard label="Lượt xác minh" value={s.totalVerifications} icon={QrCode} detail="Yêu cầu xác minh đã xử lý" accent="navy" />
      </div>

      <div className="mt-5 grid gap-5 xl:grid-cols-[1.45fr_.75fr]">
        <section className="card">
          <div className="flex items-start justify-between gap-4">
            <div>
              <p className="label">Luồng phát hành</p>
              <h2 className="mt-2 text-xl font-semibold tracking-[-0.025em]">Từ dữ liệu đến chứng chỉ tin cậy</h2>
            </div>
            <span className="rounded-lg bg-[#d9eee9] px-2.5 py-1.5 text-[10px] font-bold text-[#16776f]">AUTOMATED</span>
          </div>

          <div className="mt-8 grid gap-3 md:grid-cols-4">
            {[
              [FileCheck2, "01", "Xác thực dữ liệu", "Kiểm tra thông tin người học"],
              [Fingerprint, "02", "Tạo dấu vân tay", "Băm SHA-256 bất biến"],
              [BadgeCheck, "03", "Ghi nhận on-chain", "Định danh và trạng thái"],
              [QrCode, "04", "Phát hành QR", "Sẵn sàng xác minh công khai"],
            ].map(([Icon, step, title, copy], index) => {
              const StepIcon = Icon as typeof FileCheck2;
              return (
                <div key={String(step)} className="relative rounded-2xl border border-[#e2e5df] bg-[#fafbf8] p-4">
                  {index < 3 && <div className="absolute -right-3 top-8 z-10 hidden h-px w-3 bg-[#cbd2cd] md:block" />}
                  <div className="flex items-center justify-between">
                    <StepIcon className="h-5 w-5 text-[#16776f]" strokeWidth={1.7} />
                    <span className="text-[10px] font-bold text-[#a1a9a6]">{String(step)}</span>
                  </div>
                  <p className="mt-6 text-xs font-semibold text-[#253331]">{String(title)}</p>
                  <p className="mt-1 text-[10px] leading-4 text-[#7d8784]">{String(copy)}</p>
                </div>
              );
            })}
          </div>
        </section>

        <section className="overflow-hidden rounded-[20px] bg-[#102b2a] p-6 text-white shadow-[0_16px_40px_rgba(16,43,42,0.12)]">
          <div className="flex items-center justify-between">
            <p className="text-[11px] font-bold uppercase tracking-[0.16em] text-white/45">System trust</p>
            <ShieldAlert className="h-5 w-5 text-[#8fd0c4]" strokeWidth={1.7} />
          </div>
          <p className="mt-7 text-5xl font-medium tracking-[-0.055em]">{validityRate}%</p>
          <p className="mt-2 text-xs text-white/50">Tỷ lệ chứng chỉ đang hợp lệ</p>
          <div className="mt-7 h-1.5 overflow-hidden rounded-full bg-white/10">
            <div className="h-full rounded-full bg-[#8fd0c4]" style={{ width: `${validityRate}%` }} />
          </div>
          <div className="mt-7 flex items-center justify-between border-t border-white/10 pt-4">
            <span className="text-xs text-white/50">{s.revokedCertificates} đã thu hồi</span>
            <Link href="/certificates" className="flex items-center gap-1 text-xs font-semibold text-white">
              Xem registry <ArrowUpRight className="h-3.5 w-3.5" />
            </Link>
          </div>
        </section>
      </div>

      <div className="mt-5 grid gap-5 lg:grid-cols-2">
        <section className="card interactive-card !p-0">
          <div className="flex items-center justify-between border-b border-[#e4e7e1] px-5 py-4">
            <div>
              <p className="text-sm font-semibold">Tín hiệu hoạt động</p>
              <p className="mt-0.5 text-[11px] text-[#89918e]">Các chỉ số quan trọng trong ngày</p>
            </div>
            <CalendarPlus className="h-5 w-5 text-[#16776f]" strokeWidth={1.7} />
          </div>
          <div className="grid grid-cols-2 divide-x divide-[#e4e7e1]">
            <div className="p-5">
              <p className="text-2xl font-semibold tracking-[-0.04em]">{s.todayIssued}</p>
              <p className="mt-1 text-xs text-[#7d8784]">Phát hành hôm nay</p>
            </div>
            <div className="p-5">
              <p className="text-2xl font-semibold tracking-[-0.04em]">{s.totalVerifications}</p>
              <p className="mt-1 text-xs text-[#7d8784]">Lượt kiểm tra danh tính</p>
            </div>
          </div>
        </section>

        <section className="card interactive-card !p-0">
          <div className="flex items-center justify-between border-b border-[#e4e7e1] px-5 py-4">
            <div>
              <p className="text-sm font-semibold">Xác minh gần đây</p>
              <p className="mt-0.5 text-[11px] text-[#89918e]">Lịch sử kiểm tra chứng chỉ mới nhất</p>
            </div>
            <History className="h-5 w-5 text-[#e7763d]" strokeWidth={1.7} />
          </div>
          <div className="divide-y divide-[#e8eae5]">
            {logs.slice(0, 3).map((log, index) => (
              <div key={log.id} className="row-reveal flex items-center justify-between gap-3 px-5 py-3.5" style={{ "--row-index": index } as React.CSSProperties}>
                <div className="min-w-0">
                  <p className="truncate font-mono text-[11px] font-semibold text-[#374441]">{log.certificateUid}</p>
                  <p className="mt-1 text-[10px] text-[#89918e]">{new Date(log.verifiedAt).toLocaleString("vi-VN")}</p>
                </div>
                <span className={`rounded-full px-2.5 py-1 text-[9px] font-bold ${log.result === "VALID" ? "bg-emerald-50 text-emerald-700" : "bg-red-50 text-red-700"}`}>{log.result}</span>
              </div>
            ))}
            {logs.length === 0 && <p className="p-5 text-xs leading-5 text-[#66706d]">Chưa có lượt xác minh nào. Lịch sử sẽ xuất hiện sau khi quét QR hoặc tra cứu UID.</p>}
          </div>
        </section>
      </div>
    </AppShell>
  );
}
