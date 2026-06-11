"use client";

import AppShell from "@/components/AppShell";
import PageHeader from "@/components/PageHeader";
import { api } from "@/lib/api";
import { Certificate } from "@/lib/types";
import { QRCodeCanvas } from "qrcode.react";
import { ArrowUpRight, BadgeCheck, CalendarDays, FileSearch, Fingerprint, Search, ShieldX, X } from "lucide-react";
import { useEffect, useState } from "react";

const statusStyle = {
  ACTIVE: "bg-emerald-50 text-emerald-700 border-emerald-200",
  REVOKED: "bg-red-50 text-red-700 border-red-200",
  TAMPERED: "bg-amber-50 text-amber-700 border-amber-200",
  EXPIRED: "bg-slate-100 text-slate-600 border-slate-200",
};

const statusLabel = { ACTIVE: "Hợp lệ", REVOKED: "Đã thu hồi", TAMPERED: "Dữ liệu thay đổi", EXPIRED: "Hết hạn" };

export default function CertificatesPage() {
  const [items, setItems] = useState<Certificate[]>([]);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(1);
  const [totalElements, setTotalElements] = useState(0);
  const [query, setQuery] = useState("");
  const [status, setStatus] = useState("");
  const [student, setStudent] = useState("");
  const [issuedFrom, setIssuedFrom] = useState("");
  const [issuedTo, setIssuedTo] = useState("");
  const [error, setError] = useState("");
  const [revokeTarget, setRevokeTarget] = useState<Certificate | null>(null);
  const [reason, setReason] = useState("");
  const [revoking, setRevoking] = useState(false);

  async function load(targetPage = page) {
    try {
      const response = await api.certificates(targetPage, 20, {
        query,
        status: status as "" | Certificate["status"],
        student,
        issuedFrom,
        issuedTo,
      });
      setItems(response.items);
      setPage(response.page);
      setTotalPages(response.totalPages);
      setTotalElements(response.totalElements);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Không thể tải chứng chỉ");
    }
  }
  useEffect(() => {
    let active = true;
    const timer = window.setTimeout(() => api.certificates(0, 20, {
      query,
      status: status as "" | Certificate["status"],
      student,
      issuedFrom,
      issuedTo,
    })
      .then(response => {
        if (!active) return;
        setItems(response.items);
        setPage(response.page);
        setTotalPages(response.totalPages);
        setTotalElements(response.totalElements);
      })
      .catch(err => { if (active) setError(err instanceof Error ? err.message : "Không thể tải chứng chỉ"); }), 300);
    return () => {
      active = false;
      window.clearTimeout(timer);
    };
  }, [query, status, student, issuedFrom, issuedTo]);

  async function revoke() {
    if (!revokeTarget || !reason.trim()) return;
    setRevoking(true);
    try {
      await api.revoke(revokeTarget.certificateUid, reason.trim());
      setRevokeTarget(null);
      setReason("");
      await load();
    } catch (err) {
      setError(err instanceof Error ? err.message : "Không thể thu hồi chứng chỉ");
    } finally {
      setRevoking(false);
    }
  }

  return (
    <AppShell>
      <PageHeader
        eyebrow="Credential registry"
        title="Sổ đăng ký chứng chỉ"
        description="Tra cứu nguồn gốc, trạng thái và dữ liệu xác thực của toàn bộ chứng chỉ đã phát hành."
        icon={BadgeCheck}
        action={
          <div className="relative min-w-[260px]">
            <Search className="absolute left-3.5 top-1/2 h-4 w-4 -translate-y-1/2 text-[#89918e]" />
            <input className="input pl-10" placeholder="Tìm UID, tên, mã sinh viên..." value={query} onChange={e => setQuery(e.target.value)} />
          </div>
        }
      />

      {error && <p className="mb-5 rounded-xl border border-red-200 bg-red-50 p-4 text-sm text-red-700">{error}</p>}

      <div className="mb-5 grid gap-3 rounded-2xl border border-[#dfe3dc] bg-white p-4 sm:grid-cols-2 xl:grid-cols-4">
        <select className="input" value={status} onChange={e => setStatus(e.target.value)}>
          <option value="">Tất cả trạng thái</option>
          <option value="ACTIVE">Đang hợp lệ</option>
          <option value="REVOKED">Đã thu hồi</option>
        </select>
        <input className="input" placeholder="Tên hoặc mã sinh viên" value={student} onChange={e => setStudent(e.target.value)} />
        <input className="input" type="date" aria-label="Từ ngày cấp" value={issuedFrom} onChange={e => setIssuedFrom(e.target.value)} />
        <input className="input" type="date" aria-label="Đến ngày cấp" min={issuedFrom || undefined} value={issuedTo} onChange={e => setIssuedTo(e.target.value)} />
      </div>

      <div className="mb-4 flex items-center justify-between">
        <p className="text-xs text-[#7d8784]"><span className="font-semibold text-[#253331]">{totalElements}</span> chứng chỉ trong hệ thống</p>
        <p className="hidden text-[11px] text-[#9aa29f] sm:block">Dữ liệu đồng bộ theo thời gian thực</p>
      </div>

      {totalPages > 1 && (
        <div className="mt-5 flex items-center justify-center gap-3">
          <button className="btn-secondary !px-4 !py-2 text-xs" disabled={page === 0} onClick={() => load(page - 1)}>Trang trước</button>
          <span className="text-xs text-[#66706d]">Trang {page + 1} / {totalPages}</span>
          <button className="btn-secondary !px-4 !py-2 text-xs" disabled={page + 1 >= totalPages} onClick={() => load(page + 1)}>Trang sau</button>
        </div>
      )}

      <div className="space-y-4">
        {items.map(cert => (
          <article key={cert.id} className="card interactive-card !p-0">
            <div className="grid lg:grid-cols-[150px_minmax(0,1fr)_190px]">
              <div className="flex items-center justify-center border-b border-[#e4e7e1] bg-[#fafbf8] p-5 lg:border-b-0 lg:border-r">
                <div className="rounded-xl bg-white p-3 shadow-sm"><QRCodeCanvas value={cert.qrVerifyUrl} size={104} /></div>
              </div>
              <div className="min-w-0 p-5 md:p-6">
                <div className="flex flex-wrap items-center gap-2">
                  <span className={`rounded-full border px-2.5 py-1 text-[10px] font-bold ${statusStyle[cert.status]}`}>{statusLabel[cert.status]}</span>
                  <span className="rounded-full bg-[#f0f2ee] px-2.5 py-1 text-[10px] font-semibold text-[#66706d]">Token #{cert.tokenId || "Pending"}</span>
                </div>
                <h2 className="mt-4 text-xl font-semibold tracking-[-0.025em]">{cert.title}</h2>
                <p className="mt-1.5 text-xs text-[#66706d]">{cert.student.fullName} · {cert.student.studentCode} · {cert.courseName}</p>
                <div className="mt-5 grid gap-3 sm:grid-cols-2">
                  <DataLine icon={Fingerprint} label="Dấu vân tay" value={cert.certificateHash} mono />
                  <DataLine icon={CalendarDays} label="Ngày phát hành" value={cert.issuedDate} />
                </div>
                <p className="mt-4 mono-truncate font-mono text-[10px] text-[#929a97]" title={cert.metadataUri}>Metadata: {cert.metadataUri || "Local storage"}</p>
              </div>
              <div className="flex flex-row gap-2 border-t border-[#e4e7e1] p-5 lg:flex-col lg:justify-center lg:border-l lg:border-t-0">
                <a className="btn-primary flex-1 gap-2 lg:flex-none" target="_blank" href={cert.qrVerifyUrl}>
                  Xác minh <ArrowUpRight className="h-4 w-4" />
                </a>
                {cert.status !== "REVOKED" && (
                  <button onClick={() => setRevokeTarget(cert)} className="btn-secondary flex-1 gap-2 !border-red-200 !text-red-700 hover:!bg-red-50 lg:flex-none">
                    <ShieldX className="h-4 w-4" /> Thu hồi
                  </button>
                )}
              </div>
            </div>
          </article>
        ))}

        {items.length === 0 && (
          <div className="card py-16 text-center">
            <FileSearch className="mx-auto h-8 w-8 text-[#9ca5a2]" strokeWidth={1.5} />
            <h2 className="mt-4 text-sm font-semibold">Không tìm thấy chứng chỉ</h2>
            <p className="mt-2 text-xs text-[#7d8784]">{items.length ? "Thử tìm bằng UID hoặc tên người học khác." : "Chứng chỉ mới sẽ xuất hiện tại đây sau khi được phát hành."}</p>
          </div>
        )}
      </div>

      {revokeTarget && (
        <div className="modal-backdrop fixed inset-0 z-[60] grid place-items-center bg-[#071817]/60 p-4 backdrop-blur-sm">
          <div className="modal-panel w-full max-w-md rounded-[20px] bg-white p-6 shadow-2xl">
            <div className="flex items-start justify-between">
              <div>
                <p className="label text-red-600">Thao tác quan trọng</p>
                <h2 className="mt-2 text-xl font-semibold">Thu hồi chứng chỉ</h2>
              </div>
              <button className="rounded-lg p-2 text-[#89918e] hover:bg-[#f2f4f0]" onClick={() => setRevokeTarget(null)}><X className="h-4 w-4" /></button>
            </div>
            <p className="mt-4 text-xs leading-5 text-[#66706d]">Chứng chỉ <strong>{revokeTarget.certificateUid}</strong> sẽ chuyển sang trạng thái đã thu hồi và không còn được công nhận là hợp lệ.</p>
            <label className="mt-5 block">
              <span className="mb-2 block text-xs font-semibold">Lý do thu hồi</span>
              <textarea className="input min-h-24 resize-none" placeholder="Nhập lý do cụ thể..." value={reason} onChange={e => setReason(e.target.value)} />
            </label>
            <div className="mt-5 flex justify-end gap-2">
              <button className="btn-secondary" onClick={() => setRevokeTarget(null)}>Hủy</button>
              <button className="inline-flex items-center justify-center rounded-xl bg-red-600 px-5 py-3 text-sm font-semibold text-white disabled:opacity-50" disabled={!reason.trim() || revoking} onClick={revoke}>{revoking ? "Đang thu hồi..." : "Xác nhận thu hồi"}</button>
            </div>
          </div>
        </div>
      )}
    </AppShell>
  );
}

function DataLine({ icon: Icon, label, value, mono }: { icon: typeof Fingerprint; label: string; value: string; mono?: boolean }) {
  return (
    <div className="flex min-w-0 items-center gap-3 rounded-xl bg-[#f7f8f5] p-3">
      <Icon className="h-4 w-4 shrink-0 text-[#16776f]" strokeWidth={1.7} />
      <div className="min-w-0"><p className="text-[9px] font-bold uppercase tracking-wider text-[#929a97]">{label}</p><p className={`mt-1 truncate text-xs text-[#374441] ${mono ? "font-mono text-[9px]" : "font-medium"}`}>{value}</p></div>
    </div>
  );
}
