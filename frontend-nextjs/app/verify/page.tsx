"use client";

import AppShell from "@/components/AppShell";
import PageHeader from "@/components/PageHeader";
import { api } from "@/lib/api";
import { VerifyResponse } from "@/lib/types";
import { BadgeCheck, CalendarDays, CheckCircle2, Fingerprint, SearchCheck, ShieldAlert, UserRound } from "lucide-react";
import { FormEvent, useState } from "react";

export default function VerifyPage() {
  const [uid, setUid] = useState("");
  const [result, setResult] = useState<VerifyResponse | null>(null);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  async function submit(e: FormEvent) {
    e.preventDefault();
    if (!uid.trim()) return;
    setError("");
    setResult(null);
    setLoading(true);
    try {
      setResult(await api.verify(uid.trim()));
    } catch (err) {
      setError(err instanceof Error ? err.message : "Không thể xác minh chứng chỉ");
    } finally {
      setLoading(false);
    }
  }

  return (
    <AppShell>
      <PageHeader
        eyebrow="Trust explorer"
        title="Xác minh chứng chỉ"
        description="Đối chiếu tức thì tính nguyên vẹn, trạng thái và nguồn phát hành của một chứng chỉ."
        icon={SearchCheck}
      />

      <section className="relative overflow-hidden rounded-[24px] bg-[#102b2a] px-5 py-9 text-white md:px-10 md:py-12">
        <div className="subtle-grid absolute inset-0 opacity-60" />
        <div className="absolute -right-20 -top-20 h-64 w-64 rounded-full bg-[#16776f]/40 blur-[90px]" />
        <div className="relative mx-auto max-w-3xl text-center">
          <span className="mx-auto grid h-12 w-12 place-items-center rounded-2xl bg-white/10 text-[#8fd0c4]"><Fingerprint className="h-6 w-6" /></span>
          <h2 className="mt-5 text-2xl font-medium tracking-[-0.035em] md:text-3xl">Kiểm tra tính xác thực</h2>
          <p className="mx-auto mt-2 max-w-xl text-xs leading-5 text-white/50">Nhập mã UID in trên chứng chỉ hoặc quét QR để truy xuất bản ghi đã được bảo vệ.</p>
          <form onSubmit={submit} className="mx-auto mt-7 flex max-w-2xl flex-col gap-2 rounded-2xl bg-white p-2 shadow-2xl sm:flex-row">
            <input
              className="min-h-12 flex-1 bg-transparent px-3 text-sm text-[#14201f] outline-none placeholder:text-[#9ca5a2]"
              placeholder="Ví dụ: EDU-2026-AB12CD34"
              value={uid}
              onChange={e => setUid(e.target.value)}
            />
            <button className="btn-primary min-h-12 gap-2 !bg-[#e7763d] hover:!bg-[#d96732]" disabled={loading || !uid.trim()}>
              <SearchCheck className="h-4 w-4" /> {loading ? "Đang kiểm tra..." : "Xác minh"}
            </button>
          </form>
          {error && <p className="mx-auto mt-4 max-w-2xl rounded-xl border border-red-300/20 bg-red-400/10 p-3 text-xs text-red-100">{error}</p>}
        </div>
      </section>

      {!result && (
        <div className="mt-5 grid gap-4 md:grid-cols-3">
          {[
            [Fingerprint, "Toàn vẹn dữ liệu", "Đối chiếu dấu vân tay SHA-256 để phát hiện chỉnh sửa."],
            [BadgeCheck, "Nguồn phát hành", "Xác nhận tổ chức đã cấp và danh tính người sở hữu."],
            [ShieldAlert, "Trạng thái tức thì", "Kiểm tra chứng chỉ hợp lệ, hết hạn hay đã bị thu hồi."],
          ].map(([Icon, title, copy]) => {
            const FeatureIcon = Icon as typeof Fingerprint;
            return (
              <div key={String(title)} className="card !p-5">
                <FeatureIcon className="h-5 w-5 text-[#16776f]" strokeWidth={1.7} />
                <h3 className="mt-5 text-sm font-semibold">{String(title)}</h3>
                <p className="mt-2 text-[11px] leading-5 text-[#7d8784]">{String(copy)}</p>
              </div>
            );
          })}
        </div>
      )}

      {result && <VerificationResultCard result={result} />}
    </AppShell>
  );
}

function VerificationResultCard({ result }: { result: VerifyResponse }) {
  const valid = result.result === "VALID";
  return (
    <section className="mt-5 overflow-hidden rounded-[20px] border border-[#dfe3dc] bg-white">
      <div className={`flex flex-col gap-4 border-b p-5 md:flex-row md:items-center md:justify-between md:p-6 ${valid ? "border-emerald-200 bg-emerald-50" : "border-red-200 bg-red-50"}`}>
        <div className="flex items-start gap-4">
          <span className={`grid h-11 w-11 shrink-0 place-items-center rounded-full ${valid ? "bg-emerald-600 text-white" : "bg-red-600 text-white"}`}>
            {valid ? <CheckCircle2 className="h-5 w-5" /> : <ShieldAlert className="h-5 w-5" />}
          </span>
          <div>
            <p className={`text-[10px] font-bold uppercase tracking-[0.15em] ${valid ? "text-emerald-700" : "text-red-700"}`}>{result.result}</p>
            <h2 className="mt-1 text-xl font-semibold">{valid ? "Chứng chỉ hợp lệ" : "Chứng chỉ không hợp lệ"}</h2>
            <p className="mt-1 text-xs text-[#66706d]">{result.message}</p>
          </div>
        </div>
        <span className="text-[10px] text-[#7d8784]">Kiểm tra lúc {new Date(result.verifiedAt).toLocaleString("vi-VN")}</span>
      </div>

      {result.title && (
        <div className="p-5 md:p-6">
          <div className="grid gap-3 md:grid-cols-2 lg:grid-cols-3">
            <Info icon={BadgeCheck} label="Certificate UID" value={result.certificateUid} />
            <Info icon={UserRound} label="Người sở hữu" value={result.studentName || ""} />
            <Info icon={CalendarDays} label="Ngày phát hành" value={result.issuedDate || ""} />
            <Info icon={BadgeCheck} label="Chứng chỉ" value={result.title} />
            <Info icon={BadgeCheck} label="Khóa học" value={result.courseName || ""} />
            <Info icon={BadgeCheck} label="Tổ chức phát hành" value={result.issuerName || ""} />
          </div>
        </div>
      )}
    </section>
  );
}

function Info({ icon: Icon, label, value }: { icon: typeof BadgeCheck; label: string; value: string }) {
  return (
    <div className="rounded-xl bg-[#f7f8f5] p-4">
      <div className="flex items-center gap-2"><Icon className="h-3.5 w-3.5 text-[#16776f]" /><p className="text-[9px] font-bold uppercase tracking-[0.13em] text-[#89918e]">{label}</p></div>
      <p className="mt-2 text-xs font-semibold leading-5">{value}</p>
    </div>
  );
}
