import { NextResponse } from 'next/server'
import { accounts, logTransaction, formatCurrency } from '@/lib/bank'

export async function GET(request: Request) {
  const { searchParams } = new URL(request.url)
  const accountId = searchParams.get('accountId')

  if (!accountId) {
    logTransaction({
      type: 'balance',
      accountId: '',
      result: 'Error: Please enter account ID',
      success: false,
    })
    return NextResponse.json(
      {
        error: 'Error: Please enter account ID',
        success: false,
      },
      { status: 400 }
    )
  }

  const account = accounts.get(accountId)

  if (!account) {
    logTransaction({
      type: 'balance',
      accountId,
      result: `Error: Account '${accountId}' not found`,
      success: false,
    })
    return NextResponse.json(
      {
        error: `Error: Account '${accountId}' not found`,
        success: false,
      },
      { status: 404 }
    )
  }

  logTransaction({
    type: 'balance',
    accountId,
    result: `Balance for account ${accountId} (${
      account.name
    }): ${formatCurrency(account.balance)}`,
    success: true,
  })

  return NextResponse.json({
    success: true,
    balance: account.balance,
    accountId: account.id,
    name: account.name,
    message: `Current Balance: ${formatCurrency(account.balance)}`,
  })
}
