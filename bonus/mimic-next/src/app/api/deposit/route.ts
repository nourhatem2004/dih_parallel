import { NextResponse } from 'next/server'
import { accounts, logTransaction, formatCurrency } from '@/lib/bank'

export async function POST(request: Request) {
  const body = await request.json()
  const { accountId, amount } = body

  if (!accountId) {
    logTransaction({
      type: 'deposit',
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
      type: 'deposit',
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

  let account = accounts.get(accountId)

  if (!account) {
    // Create new account with a generic name
    account = {
      id: accountId,
      name: 'New Account',
      balance: amount,
    }
    accounts.set(accountId, account)

    const message = `Success: New account created. Deposited ${formatCurrency(
      amount
    )}. New Balance: ${formatCurrency(amount)}`

    logTransaction({
      type: 'deposit',
      accountId,
      amount,
      result: message,
      success: true,
    })

    return NextResponse.json({
      success: true,
      balance: account.balance,
      message,
      isNewAccount: true,
    })
  }

  const oldBalance = account.balance
  account.balance += amount

  const message = `Success: Deposited ${formatCurrency(
    amount
  )} to account ${accountId} (${account.name}). New Balance: ${formatCurrency(
    account.balance
  )}`

  logTransaction({
    type: 'deposit',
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
