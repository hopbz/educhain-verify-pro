"use client";

import AppShell from "@/components/AppShell";
import PageHeader from "@/components/PageHeader";
import { api } from "@/lib/api";
import { Certificate } from "@/lib/types";
import { QRCodeCanvas } from "qrcode.react";
import { ArrowUpRight, BadgeCheck, CheckCircle2, FilePlus2, Fingerprint, QrCode, UserRound } from "lucide-react";
import { FormEvent, useState } from "react";

export default function IssuePage() {
  const today = new Date().toISOString().slice(0, 10);
  const [loading, setLoading] = useState(false);
  const [issued, setIssued] = useState<Certificate | null>(null);
  const [error, setError] = useState("");
  const [issuedDate, setIssuedDate] = useState(today);

  async function submit(e: FormEvent<HTMLFormElement>) {
    e.preventDefault();
    setLoading(true);
    setError("");
    setIssued(null);
    const form = new FormData(e.currentTarget);
    const payload = Object.fromEntries(Array.from(form.entries()).map(([key, value]) => [key, value === "" ? null : value]));
    try {
      const result = await api.issue(payload);
      setIssued(result);
      e.currentTarget.reset();
      setIssuedDate(today);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Không thể cấp chứng chỉ");
    } finally {
      setLoading(false);
    }
  }

  return (
    <AppShell>
      <PageHeader
        eyebrow="Phát hành"
        title="Cấp chứng chỉ mới"
        description="Xác nhận thông tin người học và khóa học trước khi ghi nhận chứng chỉ lên hệ thống."
        icon={FilePlus2}
      />

      <div className="grid gap-5 xl:grid-cols-[minmax(0,1fr)_360px]">
        <form onSubmit={submit} className="space-y-5">
          <section className="card">
            <SectionHeading icon={UserRound} title="Thông tin người học" copy="Danh tính sẽ được gắn cố định với chứng chỉ sau khi phát hành." />
            <div className="mt-6 grid gap-4 md:grid-cols-2">
              <Field label="Mã sinh viên"><input name="studentCode" className="input" maxLength={40} placeholder="VD: SV2026001" required /></Field>
              <Field label="Họ và tên"><input name="studentName" className="input" maxLength={120} placeholder="Nguyễn Văn An" required /></Field>
              <Field label="Email"><input name="studentEmail" type="email" className="input" maxLength={160} placeholder="student@university.edu.vn" required /></Field>
              <Field label="Chuyên ngành"><input name="studentMajor" className="input" maxLength={120} placeholder="Công nghệ thông tin" /></Field>
              <Field label="Địa chỉ ví" wide><input name="studentWalletAddress" className="input font-mono text-xs" pattern="0x[0-9a-fA-F]{40}" placeholder="0x..." /></Field>
            </div>
          </section>

          <section className="card">
            <SectionHeading icon={BadgeCheck} title="Nội dung chứng chỉ" copy="Thông tin công khai được dùng trong quá trình xác minh." />
            <div className="mt-6 grid gap-4 md:grid-cols-2">
              <Field label="Tên chứng chỉ"><input name="title" className="input" maxLength={180} placeholder="Tên chứng chỉ" required /></Field>
              <Field label="Khóa học"><input name="courseName" className="input" maxLength={180} placeholder="Tên khóa học hoặc chương trình" required /></Field>
              <Field label="Điểm / Xếp loại"><input name="grade" className="input" maxLength={30} placeholder="Xuất sắc" /></Field>
              <Field label="Ngày cấp"><input name="issuedDate" type="date" className="input" max={today} value={issuedDate} onChange={event => setIssuedDate(event.target.value)} required /></Field>
              <Field label="Ngày hết hạn"><input name="expiresDate" type="date" className="input" min={issuedDate} /></Field>
              <Field label="Mô tả" wide><textarea name="description" className="input min-h-28 resize-y" maxLength={5000} placeholder="Mô tả nội dung và phạm vi chứng nhận..." /></Field>
            </div>
          </section>

          {error && <p className="rounded-xl border border-red-200 bg-red-50 p-4 text-sm font-medium text-red-700">{error}</p>}
          <div className="flex flex-col-reverse gap-3 sm:flex-row sm:justify-end">
            <button type="reset" className="btn-secondary">Đặt lại</button>
            <button className="btn-primary min-w-48 gap-2" disabled={loading}>
              {loading ? "Đang phát hành..." : "Phát hành chứng chỉ"} {!loading && <ArrowUpRight className="h-4 w-4" />}
            </button>
          </div>
        </form>

        <aside className="h-fit space-y-5 xl:sticky xl:top-24">
          <section className="card">
            <p className="label">Bản xem trước</p>
            {!issued ? (
              <div className="py-10 text-center">
                <div className="mx-auto grid h-16 w-16 place-items-center rounded-2xl bg-[#edf2ef] text-[#6f7c78]">
                  <QrCode className="h-7 w-7" strokeWidth={1.5} />
                </div>
                <p className="mt-5 text-sm font-semibold">Chưa có chứng chỉ</p>
                <p className="mx-auto mt-2 max-w-[240px] text-xs leading-5 text-[#7d8784]">QR và dấu vân tay sẽ xuất hiện ngay sau khi phát hành thành công.</p>
              </div>
            ) : (
              <div className="mt-5">
                <div className="rounded-2xl bg-[#f6f8f4] p-5">
                  <div className="mx-auto w-fit rounded-xl bg-white p-3 shadow-sm"><QRCodeCanvas value={issued.qrVerifyUrl} size={180} /></div>
                </div>
                <div className="mt-5 flex items-center gap-2 text-xs font-semibold text-emerald-700">
                  <CheckCircle2 className="h-4 w-4" /> Phát hành thành công
                </div>
                <p className="mt-4 text-[10px] font-bold uppercase tracking-[0.14em] text-[#89918e]">Certificate UID</p>
                <p className="mt-1 text-sm font-semibold">{issued.certificateUid}</p>
                <p className="mt-4 text-[10px] font-bold uppercase tracking-[0.14em] text-[#89918e]">Dấu vân tay SHA-256</p>
                <p className="mt-2 break-all rounded-xl bg-[#f4f5f0] p-3 font-mono text-[9px] leading-4 text-[#66706d]">{issued.certificateHash}</p>
                <a className="btn-primary mt-5 w-full gap-2" href={issued.qrVerifyUrl} target="_blank">
                  Mở trang xác minh <ArrowUpRight className="h-4 w-4" />
                </a>
              </div>
            )}
          </section>

          <section className="rounded-[20px] bg-[#102b2a] p-5 text-white">
            <div className="flex items-center gap-3">
              <Fingerprint className="h-5 w-5 text-[#8fd0c4]" />
              <p className="text-sm font-semibold">Dữ liệu được bảo vệ</p>
            </div>
            <p className="mt-3 text-[11px] leading-5 text-white/50">Thông tin sẽ được tạo dấu vân tay SHA-256 trước khi ghi nhận. Mọi thay đổi về sau đều có thể phát hiện.</p>
          </section>
        </aside>
      </div>
    </AppShell>
  );
}

function SectionHeading({ icon: Icon, title, copy }: { icon: typeof UserRound; title: string; copy: string }) {
  return (
    <div className="flex items-start gap-3 border-b border-[#e6e9e3] pb-5">
      <span className="grid h-9 w-9 shrink-0 place-items-center rounded-xl bg-[#d9eee9] text-[#16776f]"><Icon className="h-4 w-4" /></span>
      <div><h2 className="text-sm font-semibold">{title}</h2><p className="mt-1 text-[11px] text-[#7d8784]">{copy}</p></div>
    </div>
  );
}

function Field({ label, wide, children }: { label: string; wide?: boolean; children: React.ReactNode }) {
  return <label className={wide ? "md:col-span-2" : ""}><span className="mb-2 block text-xs font-semibold text-[#45514e]">{label}</span>{children}</label>;
}
