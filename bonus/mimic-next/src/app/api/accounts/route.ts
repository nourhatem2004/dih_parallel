import { NextResponse } from 'next/server'
import { accounts } from '@/lib/bank'

export async function GET() {
  const accountList = Array.from(accounts.values()).map((account) => ({
    id: account.id,
    name: account.name,
    balance: account.balance,
  }))

  return NextResponse.json({
    success: true,
    accounts: accountList,
  })
}
