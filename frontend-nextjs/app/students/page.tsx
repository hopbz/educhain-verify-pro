"use client";

import AppShell from "@/components/AppShell";
import PageHeader from "@/components/PageHeader";
import { api } from "@/lib/api";
import { CreateStudentRequest, Student } from "@/lib/types";
import { Plus, Search, UserRound, Users, WalletCards, X } from "lucide-react";
import { FormEvent, useEffect, useMemo, useState } from "react";

const emptyForm: CreateStudentRequest = {
  studentCode: "",
  fullName: "",
  email: "",
  major: "",
  walletAddress: "",
};

function initials(name: string) {
  return name.split(" ").slice(-2).map(part => part[0]).join("").toUpperCase();
}

export default function StudentsPage() {
  const [students, setStudents] = useState<Student[]>([]);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(1);
  const [totalElements, setTotalElements] = useState(0);
  const [query, setQuery] = useState("");
  const [open, setOpen] = useState(false);
  const [form, setForm] = useState<CreateStudentRequest>(emptyForm);
  const [error, setError] = useState("");
  const [saving, setSaving] = useState(false);

  async function load(targetPage = page) {
    try {
      const response = await api.students(targetPage);
      setStudents(response.items);
      setPage(response.page);
      setTotalPages(response.totalPages);
      setTotalElements(response.totalElements);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Không thể tải sinh viên");
    }
  }

  useEffect(() => {
    let active = true;
    api.students(0)
      .then(data => {
        if (!active) return;
        setStudents(data.items);
        setPage(data.page);
        setTotalPages(data.totalPages);
        setTotalElements(data.totalElements);
      })
      .catch(err => { if (active) setError(err instanceof Error ? err.message : "Không thể tải sinh viên"); });
    return () => { active = false; };
  }, []);

  const filtered = useMemo(() => {
    const keyword = query.toLowerCase().trim();
    return keyword
      ? students.filter(student => [student.fullName, student.studentCode, student.email].some(value => value.toLowerCase().includes(keyword)))
      : students;
  }, [students, query]);

  async function submit(event: FormEvent) {
    event.preventDefault();
    setSaving(true);
    setError("");
    try {
      await api.createStudent({
        ...form,
        major: form.major || undefined,
        walletAddress: form.walletAddress || undefined,
      });
      setForm(emptyForm);
      setOpen(false);
      await load();
    } catch (err) {
      setError(err instanceof Error ? err.message : "Không thể tạo hồ sơ sinh viên");
    } finally {
      setSaving(false);
    }
  }

  return (
    <AppShell>
      <PageHeader
        eyebrow="Danh tính học tập"
        title="Hồ sơ sinh viên"
        description="Quản lý danh tính người học được liên kết với chứng chỉ và địa chỉ ví blockchain."
        icon={Users}
        action={
          <div className="flex flex-col gap-2 sm:flex-row">
            <div className="relative min-w-[240px]">
              <Search className="absolute left-3.5 top-1/2 h-4 w-4 -translate-y-1/2 text-[#89918e]" />
              <input className="input pl-10" placeholder="Tìm sinh viên..." value={query} onChange={e => setQuery(e.target.value)} />
            </div>
            <button className="btn-primary gap-2" onClick={() => setOpen(true)}><Plus className="h-4 w-4" /> Thêm sinh viên</button>
          </div>
        }
      />

      {error && <p className="mb-5 rounded-xl border border-red-200 bg-red-50 p-4 text-sm text-red-700">{error}</p>}

      <div className="mb-4 grid gap-4 sm:grid-cols-2">
        <div className="card interactive-card flex items-center gap-4 !p-4">
          <span className="grid h-11 w-11 place-items-center rounded-xl bg-[#d9eee9] text-[#16776f]"><UserRound className="h-5 w-5" /></span>
          <div><p className="text-2xl font-semibold tracking-[-0.04em]">{totalElements}</p><p className="text-[11px] text-[#7d8784]">Danh tính đã đăng ký</p></div>
        </div>
        <div className="card interactive-card flex items-center gap-4 !p-4">
          <span className="grid h-11 w-11 place-items-center rounded-xl bg-[#fbe5d9] text-[#c45726]"><WalletCards className="h-5 w-5" /></span>
          <div><p className="text-2xl font-semibold tracking-[-0.04em]">{students.filter(student => student.walletAddress).length}</p><p className="text-[11px] text-[#7d8784]">Đã liên kết ví</p></div>
        </div>
      </div>

      <div className="card-flat overflow-hidden">
        <div className="overflow-x-auto">
          <table className="w-full min-w-[820px] text-left">
            <thead className="border-b border-[#e2e5df] bg-[#fafbf8]">
              <tr className="text-[10px] font-bold uppercase tracking-[0.13em] text-[#89918e]">
                <th className="px-5 py-4">Sinh viên</th>
                <th className="px-5 py-4">Mã định danh</th>
                <th className="px-5 py-4">Chuyên ngành</th>
                <th className="px-5 py-4">Địa chỉ ví</th>
                <th className="px-5 py-4">Trạng thái</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-[#e8eae5]">
              {filtered.map((student, index) => (
                <tr key={student.id} className="row-reveal transition-colors hover:bg-[#fafbf8]" style={{ "--row-index": index } as React.CSSProperties}>
                  <td className="px-5 py-4">
                    <div className="flex items-center gap-3">
                      <span className="grid h-9 w-9 place-items-center rounded-full bg-[#e5ece9] text-[10px] font-bold text-[#36514e]">{initials(student.fullName)}</span>
                      <div><p className="text-xs font-semibold text-[#253331]">{student.fullName}</p><p className="mt-0.5 text-[10px] text-[#89918e]">{student.email}</p></div>
                    </div>
                  </td>
                  <td className="px-5 py-4 text-xs font-semibold">{student.studentCode}</td>
                  <td className="px-5 py-4 text-xs text-[#66706d]">{student.major || "Chưa cập nhật"}</td>
                  <td className="max-w-[240px] px-5 py-4"><p className="truncate font-mono text-[10px] text-[#66706d]" title={student.walletAddress}>{student.walletAddress || "Chưa liên kết"}</p></td>
                  <td className="px-5 py-4"><span className="inline-flex items-center gap-1.5 rounded-full bg-emerald-50 px-2.5 py-1 text-[10px] font-semibold text-emerald-700"><span className="h-1.5 w-1.5 rounded-full bg-emerald-500" /> Đã xác thực</span></td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
        {filtered.length === 0 && <div className="p-12 text-center text-xs text-[#7d8784]">Không tìm thấy sinh viên phù hợp.</div>}
      </div>

      {totalPages > 1 && (
        <div className="mt-5 flex items-center justify-center gap-3">
          <button className="btn-secondary !px-4 !py-2 text-xs" disabled={page === 0} onClick={() => load(page - 1)}>Trang trước</button>
          <span className="text-xs text-[#66706d]">Trang {page + 1} / {totalPages}</span>
          <button className="btn-secondary !px-4 !py-2 text-xs" disabled={page + 1 >= totalPages} onClick={() => load(page + 1)}>Trang sau</button>
        </div>
      )}

      {open && (
        <div className="modal-backdrop fixed inset-0 z-[60] grid place-items-center bg-[#071817]/60 p-4 backdrop-blur-sm">
          <form onSubmit={submit} className="modal-panel w-full max-w-2xl rounded-[22px] bg-white p-6 shadow-2xl">
            <div className="flex items-start justify-between">
              <div><p className="label text-[#16776f]">Hồ sơ mới</p><h2 className="mt-2 text-xl font-semibold">Thêm sinh viên</h2><p className="mt-1 text-xs text-[#7d8784]">Thông tin này sẽ được dùng khi phát hành chứng chỉ.</p></div>
              <button type="button" className="rounded-lg p-2 text-[#89918e] hover:bg-[#f2f4f0]" onClick={() => setOpen(false)}><X className="h-4 w-4" /></button>
            </div>
            <div className="mt-6 grid gap-4 sm:grid-cols-2">
              <Field label="Mã sinh viên"><input className="input" required value={form.studentCode} onChange={e => setForm({ ...form, studentCode: e.target.value })} placeholder="SV2026004" /></Field>
              <Field label="Họ và tên"><input className="input" required value={form.fullName} onChange={e => setForm({ ...form, fullName: e.target.value })} /></Field>
              <Field label="Email"><input className="input" type="email" required value={form.email} onChange={e => setForm({ ...form, email: e.target.value })} /></Field>
              <Field label="Chuyên ngành"><input className="input" value={form.major} onChange={e => setForm({ ...form, major: e.target.value })} /></Field>
            </div>
            <Field label="Địa chỉ ví blockchain (không bắt buộc)" className="mt-4"><input className="input font-mono text-xs" pattern="0x[0-9a-fA-F]{40}" value={form.walletAddress} onChange={e => setForm({ ...form, walletAddress: e.target.value })} placeholder="0x..." /></Field>
            <div className="mt-6 flex justify-end gap-2"><button type="button" className="btn-secondary" onClick={() => setOpen(false)}>Hủy</button><button className="btn-primary" disabled={saving}>{saving ? "Đang lưu..." : "Lưu hồ sơ"}</button></div>
          </form>
        </div>
      )}
    </AppShell>
  );
}

function Field({ label, className = "", children }: { label: string; className?: string; children: React.ReactNode }) {
  return <label className={className}><span className="mb-2 block text-xs font-semibold text-[#374441]">{label}</span>{children}</label>;
}
