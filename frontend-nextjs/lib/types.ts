export type Role = "ADMIN" | "ISSUER" | "STUDENT" | "VERIFIER";
export type CertificateStatus = "ACTIVE" | "REVOKED" | "TAMPERED" | "EXPIRED";
export type VerificationResult = "VALID" | "REVOKED" | "TAMPERED" | "EXPIRED" | "NOT_FOUND";

export interface LoginResponse {
  token: string;
  userId: number;
  fullName: string;
  email: string;
  role: Role;
  walletAddress?: string;
}

export interface SetupStatus {
  initialized: boolean;
}

export interface InitializeRequest {
  fullName: string;
  email: string;
  password: string;
  walletAddress?: string;
  setupToken?: string;
}

export interface RegisterRequest {
  fullName: string;
  email: string;
  password: string;
  walletAddress?: string;
}

export interface Student {
  id: number;
  studentCode: string;
  fullName: string;
  email: string;
  major?: string;
  walletAddress?: string;
}

export interface UserAccount {
  id: number;
  fullName: string;
  email: string;
  role: Role;
  walletAddress?: string;
  enabled: boolean;
  createdAt: string;
}

export interface CreateUserRequest {
  fullName: string;
  email: string;
  password: string;
  role: Role;
  walletAddress?: string;
}

export interface CreateStudentRequest {
  studentCode: string;
  fullName: string;
  email: string;
  major?: string;
  walletAddress?: string;
}

export interface VerificationLog {
  id: number;
  certificateUid: string;
  result: VerificationResult;
  verifierIp?: string;
  verifiedAt: string;
}

export interface Certificate {
  id: number;
  certificateUid: string;
  title: string;
  courseName: string;
  description?: string;
  grade?: string;
  issuedDate: string;
  expiresDate?: string;
  status: CertificateStatus;
  certificateHash: string;
  ipfsCid?: string;
  metadataUri?: string;
  qrVerifyUrl: string;
  blockchainTxHash?: string;
  tokenId?: number;
  student: Student;
  issuerName: string;
  createdAt: string;
}

export interface PublicCertificate {
  certificateUid: string;
  title: string;
  courseName: string;
  grade?: string;
  issuedDate: string;
  expiresDate?: string;
  status: CertificateStatus;
  studentName: string;
  studentCode: string;
  issuerName: string;
}

export interface VerifyResponse {
  certificateUid: string;
  studentName?: string;
  title?: string;
  courseName?: string;
  issuerName?: string;
  issuedDate?: string;
  expiresDate?: string;
  result: VerificationResult;
  message: string;
  verifiedAt: string;
}

export interface CertificatePage {
  items: Certificate[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  last: boolean;
}

export interface StudentPage {
  items: Student[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  last: boolean;
}

export interface CertificateFilters {
  query?: string;
  status?: CertificateStatus | "";
  student?: string;
  issuedFrom?: string;
  issuedTo?: string;
}

export interface DashboardStats {
  totalCertificates: number;
  activeCertificates: number;
  revokedCertificates: number;
  todayIssued: number;
  totalStudents: number;
  totalVerifications: number;
}
