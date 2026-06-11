"use client";

import AppShell from "@/components/AppShell";
import PageHeader from "@/components/PageHeader";
import { api } from "@/lib/api";
import { CreateUserRequest, Role, UserAccount } from "@/lib/types";
import { KeyRound, Plus, Search, ShieldCheck, UserCog, X } from "lucide-react";
import { FormEvent, useEffect, useMemo, useState } from "react";

const roleLabels: Record<Role, string> = {
  ADMIN: "Quản trị viên",
  ISSUER: "Đơn vị cấp",
  STUDENT: "Sinh viên",
  VERIFIER: "Đơn vị xác minh",
};

const roleStyles: Record<Role, string> = {
  ADMIN: "bg-[#e1e8e6] text-[#102b2a]",
  ISSUER: "bg-[#d9eee9] text-[#16776f]",
  STUDENT: "bg-[#fbe5d9] text-[#b94e21]",
  VERIFIER: "bg-[#e8e8f8] text-[#5554a6]",
};

const emptyForm: CreateUserRequest = {
  fullName: "",
  email: "",
  password: "",
  role: "ISSUER",
  walletAddress: "",
};

function initials(name: string) {
  return name.split(" ").slice(-2).map(part => part[0]).join("").toUpperCase();
}

export default function UsersPage() {
  const [users, setUsers] = useState<UserAccount[]>([]);
  const [query, setQuery] = useState("");
  const [open, setOpen] = useState(false);
  const [form, setForm] = useState<CreateUserRequest>(emptyForm);
  const [error, setError] = useState("");
  const [saving, setSaving] = useState(false);

  async function load() {
    try {
      setUsers(await api.users());
    } catch (err) {
      setError(err instanceof Error ? err.message : "Không thể tải tài khoản");
    }
  }

  useEffect(() => {
    let active = true;
    api.users()
      .then(data => { if (active) setUsers(data); })
      .catch(err => { if (active) setError(err instanceof Error ? err.message : "Không thể tải tài khoản"); });
    return () => { active = false; };
  }, []);

  const filtered = useMemo(() => {
    const keyword = query.trim().toLowerCase();
    return keyword
      ? users.filter(user => [user.fullName, user.email, user.role].some(value => value.toLowerCase().includes(keyword)))
      : users;
  }, [query, users]);

  async function submit(event: FormEvent) {
    event.preventDefault();
    setSaving(true);
    setError("");
    try {
      await api.createUser({ ...form, walletAddress: form.walletAddress || undefined });
      setForm(emptyForm);
      setOpen(false);
      await load();
    } catch (err) {
      setError(err instanceof Error ? err.message : "Không thể tạo tài khoản");
    } finally {
      setSaving(false);
    }
  }

  return (
    <AppShell>
      <PageHeader
        eyebrow="Phân quyền hệ thống"
        title="Tài khoản & vai trò"
        description="Quản lý người dùng theo bốn vai trò vận hành được mô tả trong Chương 3."
        icon={UserCog}
        action={<button className="btn-primary gap-2" onClick={() => setOpen(true)}><Plus className="h-4 w-4" /> Thêm tài khoản</button>}
      />

      {error && <p className="mb-5 rounded-xl border border-red-200 bg-red-50 p-4 text-sm text-red-700">{error}</p>}

      <div className="mb-4 grid gap-4 sm:grid-cols-[1fr_auto]">
        <div className="relative max-w-md">
          <Search className="absolute left-3.5 top-1/2 h-4 w-4 -translate-y-1/2 text-[#89918e]" />
          <input className="input pl-10" placeholder="Tìm theo tên, email hoặc vai trò..." value={query} onChange={event => setQuery(event.target.value)} />
        </div>
        <div className="flex items-center gap-2 text-xs text-[#66706d]"><ShieldCheck className="h-4 w-4 text-[#16776f]" /> {users.length} tài khoản đang hoạt động</div>
      </div>

      <div className="card-flat overflow-hidden">
        <div className="overflow-x-auto">
          <table className="w-full min-w-[760px] text-left">
            <thead className="border-b border-[#e2e5df] bg-[#fafbf8]">
              <tr className="text-[10px] font-bold uppercase tracking-[0.13em] text-[#89918e]">
                <th className="px-5 py-4">Người dùng</th>
                <th className="px-5 py-4">Vai trò</th>
                <th className="px-5 py-4">Ví blockchain</th>
                <th className="px-5 py-4">Trạng thái</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-[#e8eae5]">
              {filtered.map((user, index) => (
                <tr key={user.id} className="row-reveal transition-colors hover:bg-[#fafbf8]" style={{ "--row-index": index } as React.CSSProperties}>
                  <td className="px-5 py-4">
                    <div className="flex items-center gap-3">
                      <span className="grid h-9 w-9 place-items-center rounded-full bg-[#102b2a] text-[10px] font-bold text-white">{initials(user.fullName)}</span>
                      <div><p className="text-xs font-semibold">{user.fullName}</p><p className="mt-0.5 text-[10px] text-[#89918e]">{user.email}</p></div>
                    </div>
                  </td>
                  <td className="px-5 py-4"><span className={`rounded-full px-2.5 py-1 text-[10px] font-bold ${roleStyles[user.role]}`}>{roleLabels[user.role]}</span></td>
                  <td className="max-w-[250px] px-5 py-4 font-mono text-[10px] text-[#66706d]"><p className="truncate">{user.walletAddress || "Chưa liên kết"}</p></td>
                  <td className="px-5 py-4"><span className="inline-flex items-center gap-1.5 text-[10px] font-semibold text-emerald-700"><span className="h-1.5 w-1.5 rounded-full bg-emerald-500" /> Hoạt động</span></td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>

      {open && (
        <div className="modal-backdrop fixed inset-0 z-[60] grid place-items-center bg-[#071817]/60 p-4 backdrop-blur-sm">
          <form onSubmit={submit} className="modal-panel w-full max-w-lg rounded-[22px] bg-white p-6 shadow-2xl">
            <div className="flex items-start justify-between">
              <div><p className="label text-[#16776f]">Tài khoản mới</p><h2 className="mt-2 text-xl font-semibold">Cấp quyền truy cập</h2></div>
              <button type="button" className="rounded-lg p-2 text-[#89918e] hover:bg-[#f2f4f0]" onClick={() => setOpen(false)}><X className="h-4 w-4" /></button>
            </div>
            <div className="mt-6 grid gap-4 sm:grid-cols-2">
              <Field label="Họ và tên"><input className="input" required value={form.fullName} onChange={e => setForm({ ...form, fullName: e.target.value })} /></Field>
              <Field label="Email"><input className="input" type="email" required value={form.email} onChange={e => setForm({ ...form, email: e.target.value })} /></Field>
              <Field label="Vai trò">
                <select className="input" value={form.role} onChange={e => setForm({ ...form, role: e.target.value as Role })}>
                  {Object.entries(roleLabels).map(([value, label]) => <option key={value} value={value}>{label}</option>)}
                </select>
              </Field>
              <Field label="Mật khẩu">
                <div className="relative"><KeyRound className="absolute left-3.5 top-1/2 h-4 w-4 -translate-y-1/2 text-[#89918e]" /><input className="input pl-10" type="password" minLength={8} required value={form.password} onChange={e => setForm({ ...form, password: e.target.value })} /></div>
              </Field>
            </div>
            <Field label="Địa chỉ ví (không bắt buộc)" className="mt-4"><input className="input font-mono text-xs" placeholder="0x..." value={form.walletAddress} onChange={e => setForm({ ...form, walletAddress: e.target.value })} /></Field>
            <div className="mt-6 flex justify-end gap-2"><button type="button" className="btn-secondary" onClick={() => setOpen(false)}>Hủy</button><button className="btn-primary" disabled={saving}>{saving ? "Đang tạo..." : "Tạo tài khoản"}</button></div>
          </form>
        </div>
      )}
    </AppShell>
  );
}

function Field({ label, className = "", children }: { label: string; className?: string; children: React.ReactNode }) {
  return <label className={className}><span className="mb-2 block text-xs font-semibold text-[#374441]">{label}</span>{children}</label>;
}
