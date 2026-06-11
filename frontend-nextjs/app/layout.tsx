import type { Metadata } from "next";
import "./globals.css";

export const metadata: Metadata = {
  title: "EduChain Verify",
  description: "Blockchain-based digital certificate verification system"
};

export default function RootLayout({ children }: Readonly<{ children: React.ReactNode }>) {
  return (
    <html lang="vi">
      <body>{children}</body>
    </html>
  );
}
