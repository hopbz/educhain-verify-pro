"use client";

import { api } from "@/lib/api";
import { VerifyResponse } from "@/lib/types";
import { BadgeCheck, CalendarDays, CheckCircle2, GraduationCap, LoaderCircle, ShieldAlert, ShieldCheck } from "lucide-react";
import { useParams } from "next/navigation";
import { useEffect, useState } from "react";

export default function PublicVerifyByUidPage() {
  const params = useParams<{ uid: string }>();
  const [result, setResult] = useState<VerifyResponse | null>(null);
  const [failed, setFailed] = useState(false);
  useEffect(() => {
    if (params.uid) api.verify(params.uid).then(setResult).catch(() => setFailed(true));
  }, [params.uid]);

  const valid = result?.result === "VALID";
  return (
    <main className="min-h-screen bg-[#f4f5f0]">
      <header className="border-b border-[#dfe3dc] bg-white">
        <div className="mx-auto flex max-w-5xl items-center justify-between px-5 py-4">
          <div className="flex items-center gap-3">
            <span className="grid h-9 w-9 place-items-center rounded-xl bg-[#102b2a] text-white"><ShieldCheck className="h-4 w-4" /></span>
            <div><p className="text-sm font-semibold">EduChain</p><p className="text-[9px] uppercase tracking-[0.13em] text-[#89918e]">Public verification</p></div>
          </div>
          <div className="flex items-center gap-2 text-[10px] text-[#66706d]"><span className="status-dot" /> Secure connection</div>
        </div>
      </header>

      <div className="mx-auto max-w-4xl px-5 py-10 md:py-16">
        {!result && !failed ? (
          <div className="card py-20 text-center">
            <LoaderCircle className="mx-auto h-7 w-7 animate-spin text-[#16776f]" />
            <h1 className="mt-5 text-xl font-semibold">Đang xác minh bản ghi</h1>
            <p className="mt-2 text-xs text-[#7d8784]">Hệ thống đang đối chiếu dữ liệu chứng chỉ.</p>
          </div>
        ) : failed ? (
          <StatusPanel valid={false} title="Không thể xác minh" copy="Bản ghi không tồn tại hoặc dịch vụ tạm thời không khả dụng." />
        ) : result && (
          <>
            <StatusPanel valid={Boolean(valid)} title={valid ? "Chứng chỉ hợp lệ" : "Chứng chỉ không hợp lệ"} copy={result.message} />
            {result.title && (
              <section className="mt-5 overflow-hidden rounded-[20px] border border-[#dfe3dc] bg-white">
                <div className="border-b border-[#e4e7e1] px-5 py-4 md:px-6">
                  <p className="label">Credential details</p>
                  <h2 className="mt-2 text-lg font-semibold">{result.title}</h2>
                </div>
                <div className="grid gap-px bg-[#e4e7e1] sm:grid-cols-2">
                  <Info icon={BadgeCheck} label="Certificate UID" value={result.certificateUid} />
                  <Info icon={GraduationCap} label="Người sở hữu" value={result.studentName || ""} />
                  <Info icon={BadgeCheck} label="Khóa học" value={result.courseName || ""} />
                  <Info icon={CalendarDays} label="Ngày phát hành" value={result.issuedDate || ""} />
                </div>
              </section>
            )}
          </>
        )}
        <p className="mt-8 text-center text-[10px] leading-5 text-[#929a97]">Kết quả được truy xuất trực tiếp từ EduChain Credential Network.</p>
      </div>
    </main>
  );
}

function StatusPanel({ valid, title, copy }: { valid: boolean; title: string; copy: string }) {
  return (
    <section className={`overflow-hidden rounded-[24px] border p-7 text-center md:p-10 ${valid ? "border-emerald-200 bg-emerald-50" : "border-red-200 bg-red-50"}`}>
      <span className={`mx-auto grid h-14 w-14 place-items-center rounded-full text-white ${valid ? "bg-emerald-600" : "bg-red-600"}`}>
        {valid ? <CheckCircle2 className="h-7 w-7" /> : <ShieldAlert className="h-7 w-7" />}
      </span>
      <p className={`mt-5 text-[10px] font-bold uppercase tracking-[0.16em] ${valid ? "text-emerald-700" : "text-red-700"}`}>{valid ? "Verified credential" : "Verification failed"}</p>
      <h1 className="mt-2 text-3xl font-semibold tracking-[-0.04em]">{title}</h1>
      <p className="mx-auto mt-3 max-w-lg text-xs leading-5 text-[#66706d]">{copy}</p>
    </section>
  );
}

function Info({ icon: Icon, label, value }: { icon: typeof BadgeCheck; label: string; value: string }) {
  return <div className="bg-white p-5 md:p-6"><Icon className="h-4 w-4 text-[#16776f]" /><p className="mt-4 text-[9px] font-bold uppercase tracking-[0.13em] text-[#89918e]">{label}</p><p className="mt-1.5 text-sm font-semibold">{value}</p></div>;
}
