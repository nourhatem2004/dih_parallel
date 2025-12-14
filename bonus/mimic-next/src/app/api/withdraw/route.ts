import { NextResponse } from 'next/server'
import { accounts, logTransaction, formatCurrency } from '@/lib/bank'

export async function POST(request: Request) {
  const body = await request.json()
  const { accountId, amount } = body

  if (!accountId) {
    logTransaction({
      type: 'withdraw',
      accountId: '',
      amount,
      result: 'Error: Please enter account number',
      success: false,
    })
    return NextResponse.json(
      {
        error: 'Error: Please enter account number',
        success: false,
      },
      { status: 400 }
    )
  }

  if (!amount || amount <= 0) {
    logTransaction({
      type: 'withdraw',
      accountId,
      amount,
      result: 'Error: Amount must be positive',
      success: false,
    })
    return NextResponse.json(
      {
        error: 'Error: Amount must be positive',
        success: false,
      },
      { status: 400 }
    )
  }

  const account = accounts.get(accountId)

  if (!account) {
    const message = `Error: Account '${accountId}' not found`
    logTransaction({
      type: 'withdraw',
      accountId,
      amount,
      result: message,
      success: false,
    })
    return NextResponse.json(
      {
        error: message,
        success: false,
      },
      { status: 404 }
    )
  }

  if (account.balance < amount) {
    const message = `Error: Insufficient balance. Current balance: ${formatCurrency(
      account.balance
    )}, Requested amount: ${formatCurrency(amount)}`
    logTransaction({
      type: 'withdraw',
      accountId,
      amount,
      result: message,
      success: false,
    })
    return NextResponse.json(
      {
        error: message,
        success: false,
      },
      { status: 400 }
    )
  }

  const oldBalance = account.balance
  account.balance -= amount

  const message = `Success: Withdrew ${formatCurrency(
    amount
  )} from account ${accountId} (${account.name}). New Balance: ${formatCurrency(
    account.balance
  )}`

  logTransaction({
    type: 'withdraw',
    accountId,
    amount,
    result: message,
    success: true,
  })

  return NextResponse.json({
    success: true,
    balance: account.balance,
    message,
  })
}
