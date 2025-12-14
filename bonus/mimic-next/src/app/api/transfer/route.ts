import { NextResponse } from 'next/server'
import { accounts, logTransaction, formatCurrency } from '@/lib/bank'

export async function POST(request: Request) {
  const body = await request.json()
  const { fromAccount, toAccount, amount } = body

  if (!fromAccount || !toAccount) {
    logTransaction({
      type: 'transfer',
      accountId: fromAccount || '',
      toAccount: toAccount || '',
      amount,
      result: 'Error: Please enter sender and receiver account numbers',
      success: false,
    })
    return NextResponse.json(
      {
        error: 'Error: Please enter sender and receiver account numbers',
        success: false,
      },
      { status: 400 }
    )
  }

  if (!amount || amount <= 0) {
    logTransaction({
      type: 'transfer',
      accountId: fromAccount,
      toAccount,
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

  if (fromAccount === toAccount) {
    const message = 'Error: Cannot transfer to the same account'
    logTransaction({
      type: 'transfer',
      accountId: fromAccount,
      toAccount,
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

  const sourceAccount = accounts.get(fromAccount)
  const destAccount = accounts.get(toAccount)

  if (!sourceAccount) {
    const message = `Error: Sender account '${fromAccount}' not found`
    logTransaction({
      type: 'transfer',
      accountId: fromAccount,
      toAccount,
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

  if (!destAccount) {
    const message = `Error: Receiver account '${toAccount}' not found`
    logTransaction({
      type: 'transfer',
      accountId: fromAccount,
      toAccount,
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

  if (sourceAccount.balance < amount) {
    const message = `Error: Insufficient balance in sender account. Balance: ${formatCurrency(
      sourceAccount.balance
    )}, Requested amount: ${formatCurrency(amount)}`
    logTransaction({
      type: 'transfer',
      accountId: fromAccount,
      toAccount,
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

  const oldFromBalance = sourceAccount.balance
  const oldToBalance = destAccount.balance

  sourceAccount.balance -= amount
  destAccount.balance += amount

  const message = `Success: Transferred ${formatCurrency(
    amount
  )} from ${fromAccount} (${sourceAccount.name}) to ${toAccount} (${
    destAccount.name
  }). New Balance (${fromAccount}): ${formatCurrency(sourceAccount.balance)}`

  logTransaction({
    type: 'transfer',
    accountId: fromAccount,
    toAccount,
    amount,
    result: message,
    success: true,
  })

  return NextResponse.json({
    success: true,
    fromBalance: sourceAccount.balance,
    toBalance: destAccount.balance,
    message,
  })
}
