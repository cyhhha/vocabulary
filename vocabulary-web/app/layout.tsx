import type { Metadata } from "next";
import "./globals.css";

export const metadata: Metadata = {
  title: "英语单词学习",
};

export default function RootLayout({
  children,
}: Readonly<{
  children: React.ReactNode;
}>) {
  return (
    <html lang="zh-CN">
      <body>{children}</body>
    </html>
  );
}
