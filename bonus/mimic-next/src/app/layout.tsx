import './globals.css'

export const metadata = {
  title: 'Bank System - SecureBank Portal',
  description: 'Simple banking system using Next.js',
}

export default function RootLayout({
  children,
}: {
  children: React.ReactNode
}) {
  return (
    <html lang="en">
      <body>{children}</body>
    </html>
  )
}
