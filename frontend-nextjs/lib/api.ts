import {
  Certificate,
  CertificateFilters,
  CertificatePage,
  CreateStudentRequest,
  CreateUserRequest,
  DashboardStats,
  InitializeRequest,
  LoginResponse,
  RegisterRequest,
  SetupStatus,
  Student,
  StudentPage,
  UserAccount,
  VerificationLog,
  VerifyResponse,
} from "./types";

const API_BASE = process.env.NEXT_PUBLIC_API_BASE_URL || "http://localhost:8080";

export class ApiError extends Error {
  constructor(public status: number, message: string) {
    super(message);
  }
}

export function getToken() {
  if (typeof window === "undefined") return null;
  return localStorage.getItem("educhain_token");
}

export function setSession(session: LoginResponse) {
  localStorage.setItem("educhain_token", session.token);
  localStorage.setItem("educhain_user", JSON.stringify(session));
}

export function getSession(): LoginResponse | null {
  if (typeof window === "undefined") return null;
  const raw = localStorage.getItem("educhain_user");
  return raw ? JSON.parse(raw) : null;
}

export function clearSession() {
  localStorage.removeItem("educhain_token");
  localStorage.removeItem("educhain_user");
}

async function request<T>(path: string, options: RequestInit = {}, auth = true): Promise<T> {
  const headers: Record<string, string> = { "Content-Type": "application/json" };
  if (options.headers) Object.assign(headers, options.headers as Record<string, string>);
  const token = getToken();
  if (auth && token) headers.Authorization = `Bearer ${token}`;
  const response = await fetch(`${API_BASE}${path}`, { ...options, headers, cache: "no-store" });
  if (!response.ok) {
    if (response.status === 401 && auth && typeof window !== "undefined") {
      clearSession();
      window.location.assign("/");
    }
    const error = await response.json().catch(() => ({ message: response.statusText }));
    const fallback = response.status === 403
      ? "Bạn không có quyền thực hiện thao tác này."
      : response.status >= 500
        ? "Hệ thống đang gặp lỗi, vui lòng thử lại sau."
        : "Yêu cầu không thành công.";
    throw new ApiError(response.status, error.message || fallback);
  }
  return response.json();
}

export const api = {
  setupStatus: () => request<SetupStatus>("/api/setup/status", {}, false),
  initialize: ({ setupToken, ...payload }: InitializeRequest) => request<LoginResponse>("/api/setup/initialize", {
    method: "POST",
    headers: setupToken ? { "X-Setup-Token": setupToken } : undefined,
    body: JSON.stringify(payload),
  }, false),
  login: (email: string, password: string) => request<LoginResponse>("/api/auth/login", { method: "POST", body: JSON.stringify({ email, password }) }, false),
  register: (payload: RegisterRequest) => request<LoginResponse>("/api/auth/register", {
    method: "POST",
    body: JSON.stringify(payload),
  }, false),
  stats: () => request<DashboardStats>("/api/certificates/stats"),
  students: (page = 0, size = 20) => request<StudentPage>(`/api/students?page=${page}&size=${size}`),
  createStudent: (payload: CreateStudentRequest) => request<Student>("/api/students", { method: "POST", body: JSON.stringify(payload) }),
  users: () => request<UserAccount[]>("/api/users"),
  createUser: (payload: CreateUserRequest) => request<UserAccount>("/api/users", { method: "POST", body: JSON.stringify(payload) }),
  verificationLogs: () => request<VerificationLog[]>("/api/verifications"),
  certificates: (page = 0, size = 20, filters: CertificateFilters = {}) => {
    const params = new URLSearchParams({ page: String(page), size: String(size) });
    Object.entries(filters).forEach(([key, value]) => {
      if (value) params.set(key, value);
    });
    return request<CertificatePage>(`/api/certificates?${params.toString()}`);
  },
  issue: (payload: Record<string, unknown>) => request<Certificate>("/api/certificates/issue", { method: "POST", body: JSON.stringify(payload) }),
  revoke: (uid: string, reason: string) => request<Certificate>(`/api/certificates/${uid}/revoke`, { method: "PATCH", body: JSON.stringify({ reason }) }),
  verify: (uid: string) => request<VerifyResponse>(`/api/public/verify/${uid}`, {}, false),
};
