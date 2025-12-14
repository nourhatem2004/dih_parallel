// In-memory storage for bank accounts with Arabic names
export interface BankAccount {
  id: string
  name: string
  balance: number
}

export const accounts: Map<string, BankAccount> = new Map([
  ['ACC001', { id: 'ACC001', name: 'Ahmed', balance: 1000.0 }],
  ['ACC002', { id: 'ACC002', name: 'Yasmina', balance: 2500.5 }],
  ['ACC003', { id: 'ACC003', name: 'Omar', balance: 500.75 }],
  ['ACC004', { id: 'ACC004', name: 'Linah', balance: 10000.0 }],
  ['ACC005', { id: 'ACC005', name: 'Kareem', balance: 750.25 }],
])

export interface Transaction {
  timestamp: string
  type: 'balance' | 'deposit' | 'withdraw' | 'transfer'
  accountId: string
  amount?: number
  toAccount?: string
  result: string
  success: boolean
}

export const transactionLog: Transaction[] = []

export function logTransaction(transaction: Omit<Transaction, 'timestamp'>) {
  const log: Transaction = {
    ...transaction,
    timestamp: new Date().toISOString(),
  }
  transactionLog.push(log)
  console.log(log.result)
  return log
}

export function formatCurrency(amount: number): string {
  return `$${amount.toFixed(2)}`
}
