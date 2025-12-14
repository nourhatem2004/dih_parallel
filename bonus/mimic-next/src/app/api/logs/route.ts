import { NextResponse } from 'next/server'
import { transactionLog } from '@/lib/bank'

export async function GET() {
  // Return last 50 transactions
  const recentLogs = transactionLog.slice(-50).reverse()

  return NextResponse.json({
    success: true,
    logs: recentLogs,
    total: transactionLog.length,
  })
}
