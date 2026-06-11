"use client";

import { FormEvent, useEffect, useState } from "react";
import { useRouter } from "next/navigation";
import { api, setSession } from "@/lib/api";
import {
  ArrowRight,
  BadgeCheck,
  Blocks,
  Check,
  LoaderCircle,
  Eye,
  EyeOff,
  LockKeyhole,
  ScanLine,
  ShieldCheck,
  UserPlus,
} from "lucide-react";

export default function LoginPage() {
  const router = useRouter();
  const [mode, setMode] = useState<"loading" | "setup" | "login" | "register">("loading");
  const [fullName, setFullName] = useState("");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [confirmPassword, setConfirmPassword] = useState("");
  const [walletAddress, setWalletAddress] = useState("");
  const [setupToken, setSetupToken] = useState("");
  const [showPassword, setShowPassword] = useState(false);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    api.setupStatus()
      .then(status => setMode(status.initialized ? "login" : "setup"))
      .catch(() => {
        setError("Không thể kết nối đến máy chủ.");
        setMode("login");
      });
  }, []);

  async function submit(e: FormEvent) {
    e.preventDefault();
    setError("");
    setLoading(true);
    try {
      if ((mode === "setup" || mode === "register") && password !== confirmPassword) {
        throw new Error("Mật khẩu xác nhận không khớp.");
      }
      const session = mode === "setup"
        ? await api.initialize({ fullName, email, password, walletAddress: walletAddress || undefined, setupToken: setupToken || undefined })
        : mode === "register"
          ? await api.register({ fullName, email, password, walletAddress: walletAddress || undefined })
          : await api.login(email, password);
      setSession(session);
      router.push(session.role === "VERIFIER" || session.role === "STUDENT" ? "/verify" : "/dashboard");
    } catch (err) {
      setError(err instanceof Error ? err.message : mode === "register" ? "Đăng ký thất bại" : "Đăng nhập thất bại");
    } finally {
      setLoading(false);
    }
  }

  function switchMode(nextMode: "login" | "register") {
    setMode(nextMode);
    setError("");
    setPassword("");
    setConfirmPassword("");
  }

  return (
    <main className="min-h-screen bg-[#f4f5f0] lg:grid lg:grid-cols-[1.06fr_.94fr]">
      <section className="subtle-grid relative hidden min-h-screen overflow-hidden bg-[#102b2a] px-12 py-10 text-white lg:flex lg:flex-col xl:px-16 xl:py-12">
        <div className="absolute -right-24 top-24 h-72 w-72 rounded-full bg-[#16776f]/35 blur-[100px]" />
        <div className="absolute -bottom-20 left-10 h-64 w-64 rounded-full bg-[#e7763d]/20 blur-[100px]" />

        <div className="relative flex items-center gap-3">
          <span className="grid h-11 w-11 place-items-center rounded-xl bg-[#d9eee9] text-[#102b2a]">
            <ShieldCheck className="h-6 w-6" />
          </span>
          <span>
            <span className="block text-base font-semibold tracking-[-0.02em]">EduChain</span>
            <span className="block text-xs text-white/45">Credential Network</span>
          </span>
        </div>

        <div className="relative my-auto max-w-2xl py-16">
          <div className="mb-8 inline-flex items-center gap-2 rounded-full border border-white/10 bg-white/[0.06] px-3 py-1.5 text-[11px] font-medium text-white/65">
            <span className="status-dot !h-1.5 !w-1.5" /> Hạ tầng xác thực đang hoạt động
          </div>
          <h1 className="max-w-xl text-5xl font-medium leading-[1.08] tracking-[-0.05em] xl:text-[64px]">
            Niềm tin số cho mọi thành tựu học tập.
          </h1>
          <p className="mt-7 max-w-lg text-[16px] leading-7 text-white/55">
            Phát hành, quản lý và xác minh chứng chỉ trên một nền tảng bảo mật, minh bạch và không thể chỉnh sửa.
          </p>

          <div className="mt-12 grid max-w-xl grid-cols-3 gap-3">
            {[
              [Blocks, "Blockchain", "Dữ liệu bất biến"],
              [BadgeCheck, "Chứng thực", "Nguồn cấp rõ ràng"],
              [ScanLine, "QR Verify", "Xác minh tức thì"],
            ].map(([Icon, title, copy]) => {
              const ItemIcon = Icon as typeof Blocks;
              return (
                <div key={String(title)} className="rounded-2xl border border-white/10 bg-white/[0.045] p-4 backdrop-blur-sm">
                  <ItemIcon className="mb-6 h-5 w-5 text-[#8fd0c4]" strokeWidth={1.7} />
                  <p className="text-xs font-semibold">{String(title)}</p>
                  <p className="mt-1 text-[10px] text-white/40">{String(copy)}</p>
                </div>
              );
            })}
          </div>
        </div>

        <div className="relative flex items-center justify-between text-[10px] text-white/30">
          <span>© 2026 EduChain Network</span>
          <span>Blockchain-secured credentials</span>
        </div>
      </section>

      <section className="flex min-h-screen items-center justify-center px-5 py-10 sm:px-8">
        <div className="w-full max-w-[430px]">
          <div className="mb-10 flex items-center gap-3 lg:hidden">
            <span className="grid h-10 w-10 place-items-center rounded-xl bg-[#102b2a] text-white"><ShieldCheck className="h-5 w-5" /></span>
            <span className="font-semibold">EduChain</span>
          </div>

          <div className="mb-8">
            <div className="mb-6 grid h-11 w-11 place-items-center rounded-xl border border-[#dfe3dc] bg-white text-[#102b2a] shadow-sm">
              {mode === "register" ? <UserPlus className="h-5 w-5" strokeWidth={1.8} /> : <LockKeyhole className="h-5 w-5" strokeWidth={1.8} />}
            </div>
            <p className="label">{mode === "setup" ? "Khởi tạo hệ thống" : mode === "register" ? "Tài khoản người học" : "Credential workspace"}</p>
            <h2 className="mt-3 text-[32px] font-semibold tracking-[-0.04em] text-[#14201f]">
              {mode === "setup" ? "Tạo quản trị viên" : mode === "register" ? "Đăng ký tài khoản" : "Chào mừng trở lại"}
            </h2>
            <p className="mt-2 text-sm leading-6 text-[#66706d]">
              {mode === "setup"
                ? "Thiết lập tài khoản đầu tiên để bắt đầu vận hành EduChain."
                : mode === "register"
                  ? "Tạo tài khoản người học để tra cứu và xác minh chứng chỉ."
                  : "Đăng nhập để quản lý và phát hành chứng chỉ số."}
            </p>
          </div>

          {mode === "loading" ? (
            <div className="flex items-center justify-center gap-3 rounded-2xl border border-[#dfe3dc] bg-white p-8 text-sm text-[#66706d]">
              <LoaderCircle className="h-5 w-5 animate-spin text-[#16776f]" /> Đang kiểm tra hệ thống...
            </div>
          ) : <form onSubmit={submit} className="space-y-5">
            {(mode === "setup" || mode === "register") && (
              <div>
                <label className="mb-2 block text-xs font-semibold text-[#374441]">Họ và tên</label>
                <input className="input" value={fullName} onChange={e => setFullName(e.target.value)} autoComplete="name" required />
              </div>
            )}
            <div>
              <label className="mb-2 block text-xs font-semibold text-[#374441]">Email</label>
              <input className="input" type="email" value={email} onChange={e => setEmail(e.target.value)} autoComplete="email" />
            </div>
            <div>
              <div className="mb-2 flex items-center justify-between">
                <label className="text-xs font-semibold text-[#374441]">Mật khẩu</label>
                {(mode === "setup" || mode === "register") && <span className="text-[11px] text-[#16776f]">Tối thiểu 8 ký tự</span>}
              </div>
              <div className="relative">
                <input
                  className="input pr-11"
                  type={showPassword ? "text" : "password"}
                  value={password}
                  onChange={e => setPassword(e.target.value)}
                  autoComplete={mode === "register" ? "new-password" : "current-password"}
                  minLength={mode === "setup" || mode === "register" ? 8 : undefined}
                  required
                />
                <button
                  type="button"
                  className="absolute right-3 top-1/2 -translate-y-1/2 p-1 text-[#7d8784] hover:text-[#102b2a]"
                  onClick={() => setShowPassword(value => !value)}
                  aria-label={showPassword ? "Ẩn mật khẩu" : "Hiện mật khẩu"}
                >
                  {showPassword ? <EyeOff className="h-4 w-4" /> : <Eye className="h-4 w-4" />}
                </button>
              </div>
            </div>
            {(mode === "setup" || mode === "register") && (
              <>
                <div>
                  <label className="mb-2 block text-xs font-semibold text-[#374441]">Xác nhận mật khẩu</label>
                  <input className="input" type="password" value={confirmPassword} onChange={e => setConfirmPassword(e.target.value)} minLength={8} required />
                </div>
                <div>
                  <label className="mb-2 block text-xs font-semibold text-[#374441]">Địa chỉ ví <span className="font-normal text-[#89918e]">(không bắt buộc)</span></label>
                  <input className="input font-mono text-xs" value={walletAddress} onChange={e => setWalletAddress(e.target.value)} placeholder="0x..." />
                </div>
                {mode === "setup" && <div>
                  <label className="mb-2 block text-xs font-semibold text-[#374441]">Setup token <span className="font-normal text-[#89918e]">(nếu máy chủ yêu cầu)</span></label>
                  <input className="input font-mono text-xs" type="password" value={setupToken} onChange={e => setSetupToken(e.target.value)} autoComplete="off" />
                </div>}
              </>
            )}

            {error && <p className="rounded-xl border border-red-200 bg-red-50 p-3 text-xs font-medium text-red-700">{error}</p>}

            <button className="btn-primary group w-full gap-2" disabled={loading}>
              {loading
                ? mode === "setup" ? "Đang khởi tạo..." : mode === "register" ? "Đang đăng ký..." : "Đang đăng nhập..."
                : mode === "setup" ? "Khởi tạo và tiếp tục" : mode === "register" ? "Đăng ký tài khoản" : "Đăng nhập"}
              {!loading && <ArrowRight className="h-4 w-4 transition group-hover:translate-x-0.5" />}
            </button>
            {mode === "login" && (
              <p className="text-center text-xs text-[#7d8784]">
                Chưa có tài khoản?{" "}
                <button type="button" className="font-semibold text-[#16776f] hover:underline" onClick={() => switchMode("register")}>
                  Đăng ký ngay
                </button>
              </p>
            )}
            {mode === "register" && (
              <p className="text-center text-xs text-[#7d8784]">
                Đã có tài khoản?{" "}
                <button type="button" className="font-semibold text-[#16776f] hover:underline" onClick={() => switchMode("login")}>
                  Quay lại đăng nhập
                </button>
              </p>
            )}
          </form>}

          {mode !== "loading" && mode !== "register" && <div className="interactive-card mt-7 rounded-2xl border border-[#dfe3dc] bg-white p-4">
            <div className="flex items-start gap-3">
              <span className="mt-0.5 grid h-7 w-7 shrink-0 place-items-center rounded-full bg-[#d9eee9] text-[#16776f]"><Check className="h-3.5 w-3.5" /></span>
              <div>
                <p className="text-xs font-semibold text-[#253331]">{mode === "setup" ? "Database đang trống" : "Truy cập được bảo vệ"}</p>
                <p className="mt-1 text-[11px] leading-5 text-[#7d8784]">
                  {mode === "setup" ? "Tài khoản này sẽ có quyền quản trị cao nhất." : "Tài khoản demo: admin@educhain.local hoặc issuer@educhain.local, mật khẩu 123456."}
                </p>
              </div>
            </div>
          </div>}

          <p className="mt-8 text-center text-[10px] leading-5 text-[#929a97]">
            Bằng việc đăng nhập, bạn đồng ý tuân thủ chính sách bảo mật của hệ thống.
          </p>
        </div>
      </section>
    </main>
  );
}
