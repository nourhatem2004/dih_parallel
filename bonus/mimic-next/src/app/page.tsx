'use client'

import { useState, useEffect } from 'react'

interface Account {
  id: string
  name: string
  balance: number
}

interface Log {
  timestamp: string
  type: string
  accountId: string
  amount?: number
  toAccount?: string
  result: string
  success: boolean
}

export default function Home() {
  const [isLoggedIn, setIsLoggedIn] = useState(false)
  const [loginName, setLoginName] = useState('')
  const [loginPassword, setLoginPassword] = useState('')
  const [loginError, setLoginError] = useState('')
  const [currentUser, setCurrentUser] = useState<Account | null>(null)

  const [accountId, setAccountId] = useState('')
  const [amount, setAmount] = useState('')
  const [toAccount, setToAccount] = useState('')
  const [result, setResult] = useState('')
  const [resultType, setResultType] = useState<'success' | 'error' | 'info'>(
    'info'
  )
  const [accounts, setAccounts] = useState<Account[]>([])
  const [logs, setLogs] = useState<Log[]>([])
  const [loading, setLoading] = useState(false)

  useEffect(() => {
    if (isLoggedIn) {
      loadAccounts()
      loadLogs()
      const interval = setInterval(() => {
        loadLogs()
      }, 5000)
      return () => clearInterval(interval)
    }
  }, [isLoggedIn])

  const loadAccounts = async () => {
    try {
      const response = await fetch('/api/accounts')
      const data = await response.json()
      if (data.success) {
        setAccounts(data.accounts)
      }
    } catch (error) {
      console.error('Error loading accounts:', error)
    }
  }

  const loadLogs = async () => {
    try {
      const response = await fetch('/api/logs')
      const data = await response.json()
      if (data.success) {
        setLogs(data.logs)
      }
    } catch (error) {
      console.error('Error loading logs:', error)
    }
  }

  const handleLogin = async () => {
    setLoginError('')

    if (!loginName || !loginPassword) {
      setLoginError('Please enter name and password')
      return
    }

    if (loginPassword !== 'pass123') {
      setLoginError('Invalid password')
      return
    }

    const response = await fetch('/api/accounts')
    const data = await response.json()

    if (data.success) {
      const account = data.accounts.find(
        (acc: Account) => acc.name.toLowerCase() === loginName.toLowerCase()
      )

      if (account) {
        setCurrentUser(account)
        setAccountId(account.id)
        setIsLoggedIn(true)
      } else {
        setLoginError('Account not found')
      }
    }
  }

  const handleLogout = () => {
    setIsLoggedIn(false)
    setCurrentUser(null)
    setLoginName('')
    setLoginPassword('')
    setAccountId('')
    setAmount('')
    setToAccount('')
    setResult('')
  }

  const handleCheckBalance = async () => {
    if (!accountId) {
      setResult('Please enter account ID')
      setResultType('error')
      return
    }

    setLoading(true)
    try {
      const response = await fetch(`/api/balance?accountId=${accountId}`)
      const data = await response.json()

      if (data.success) {
        setResult(
          `Account: ${data.accountId}\nName: ${data.name}\n${data.message}`
        )
        setResultType('success')
      } else {
        setResult(data.error)
        setResultType('error')
      }
      loadLogs()
    } catch (error) {
      setResult('Server connection error')
      setResultType('error')
    } finally {
      setLoading(false)
    }
  }

  const handleDeposit = async () => {
    if (!accountId || !amount) {
      setResult('Please enter account ID and amount')
      setResultType('error')
      return
    }

    setLoading(true)
    try {
      const response = await fetch('/api/deposit', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ accountId, amount: parseFloat(amount) }),
      })
      const data = await response.json()

      if (data.success) {
        setResult(data.message)
        setResultType('success')
        loadAccounts()
        setAmount('')
      } else {
        setResult(data.error)
        setResultType('error')
      }
      loadLogs()
    } catch (error) {
      setResult('Server connection error')
      setResultType('error')
    } finally {
      setLoading(false)
    }
  }

  const handleWithdraw = async () => {
    if (!accountId || !amount) {
      setResult('Please enter account ID and amount')
      setResultType('error')
      return
    }

    setLoading(true)
    try {
      const response = await fetch('/api/withdraw', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ accountId, amount: parseFloat(amount) }),
      })
      const data = await response.json()

      if (data.success) {
        setResult(data.message)
        setResultType('success')
        loadAccounts()
        setAmount('')
      } else {
        setResult(data.error)
        setResultType('error')
      }
      loadLogs()
    } catch (error) {
      setResult('Server connection error')
      setResultType('error')
    } finally {
      setLoading(false)
    }
  }

  const handleTransfer = async () => {
    if (!accountId || !toAccount || !amount) {
      setResult(
        'Please enter sender account ID, receiver account ID, and amount'
      )
      setResultType('error')
      return
    }

    setLoading(true)
    try {
      const response = await fetch('/api/transfer', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          fromAccount: accountId,
          toAccount,
          amount: parseFloat(amount),
        }),
      })
      const data = await response.json()

      if (data.success) {
        setResult(data.message)
        setResultType('success')
        loadAccounts()
        setAmount('')
      } else {
        setResult(data.error)
        setResultType('error')
      }
      loadLogs()
    } catch (error) {
      setResult('Server connection error')
      setResultType('error')
    } finally {
      setLoading(false)
    }
  }

  const handleShowAccounts = () => {
    loadAccounts()
    setResult('')
  }

  const formatDate = (timestamp: string) => {
    const date = new Date(timestamp)
    return date.toLocaleString('en-US', {
      year: 'numeric',
      month: 'short',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit',
      second: '2-digit',
    })
  }

  if (!isLoggedIn) {
    return (
      <div className="container">
        <div className="header">
          <h1>Bank Portal</h1>
        </div>

        <div className="login-container">
          <h2>Login</h2>
          <p className="login-subtitle">
            Enter your account name to access banking services
          </p>

          <div className="input-group">
            <label htmlFor="loginName">Account Holder Name</label>
            <input
              type="text"
              id="loginName"
              placeholder="e.g., Linah"
              value={loginName}
              onChange={(e) => setLoginName(e.target.value)}
              onKeyPress={(e) => e.key === 'Enter' && handleLogin()}
            />
          </div>

          <div className="input-group">
            <label htmlFor="loginPassword">Password</label>
            <input
              type="password"
              id="loginPassword"
              placeholder="Enter password"
              value={loginPassword}
              onChange={(e) => setLoginPassword(e.target.value)}
              onKeyPress={(e) => e.key === 'Enter' && handleLogin()}
            />
          </div>

          {loginError && <div className="login-error">{loginError}</div>}

          <button onClick={handleLogin} className="btn btn-login">
            Login
          </button>

          <div className="login-hint">
            <strong>Demo Accounts:</strong>
            <br />
            Names: Ahmed, Yasmina, Omar, Linah, Kareem
            <br />
            Password: <code>pass123</code>
          </div>
        </div>
      </div>
    )
  }

  return (
    <div className="container">
      <div className="header">
        <div className="icon">🏦</div>
        <h1>Bank Portal</h1>
        <p>Welcome, {currentUser?.name}!</p>
        <button onClick={handleLogout} className="btn-logout">
          Logout
        </button>
      </div>

      <div className="main-content">
        <div className="form-section">
          <h2>Banking Operations</h2>

          <div className="input-group">
            <label htmlFor="accountId">Account ID</label>
            <input
              type="text"
              id="accountId"
              placeholder="Example: ACC001"
              value={accountId}
              onChange={(e) => setAccountId(e.target.value)}
            />
          </div>

          <div className="input-group">
            <label htmlFor="amount">Amount ($)</label>
            <input
              type="number"
              id="amount"
              placeholder="Example: 100.00"
              step="0.01"
              min="0"
              value={amount}
              onChange={(e) => setAmount(e.target.value)}
            />
          </div>

          <div className="input-group">
            <label htmlFor="toAccount">Receiver Account (for transfer)</label>
            <input
              type="text"
              id="toAccount"
              placeholder="Example: ACC002"
              value={toAccount}
              onChange={(e) => setToAccount(e.target.value)}
            />
          </div>

          <div className="buttons-grid">
            <button
              onClick={handleCheckBalance}
              disabled={loading}
              className="btn btn-balance"
            >
              Check Balance
            </button>
            <button
              onClick={handleDeposit}
              disabled={loading}
              className="btn btn-deposit"
            >
              Deposit
            </button>
            <button
              onClick={handleWithdraw}
              disabled={loading}
              className="btn btn-withdraw"
            >
              Withdraw
            </button>
            <button
              onClick={handleTransfer}
              disabled={loading}
              className="btn btn-transfer"
            >
              Transfer
            </button>
            <button
              onClick={handleShowAccounts}
              disabled={loading}
              className="btn btn-accounts"
            >
              Show Demo Accounts
            </button>
          </div>
        </div>

        <div className="result-section">
          <h2>Results</h2>

          {loading && <div className="loading">Loading...</div>}

          {result && !loading && (
            <div className={`result-box result-${resultType}`}>
              <h3>
                {resultType === 'success'
                  ? 'Success'
                  : resultType === 'error'
                  ? 'Error'
                  : 'Information'}
              </h3>
              <p style={{ whiteSpace: 'pre-line' }}>{result}</p>
            </div>
          )}

          {accounts.length > 0 && !result && !loading && (
            <div className="accounts-list">
              {accounts.map((account) => (
                <div key={account.id} className="account-item">
                  <div className="account-info">
                    <div className="account-id">{account.id}</div>
                    <div className="account-name">{account.name}</div>
                  </div>
                  <div className="account-balance">
                    ${account.balance.toFixed(2)}
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>

        <div className="logs-section">
          <h2>Operations Log</h2>

          {logs.length === 0 ? (
            <p style={{ textAlign: 'center', color: '#999' }}>
              No operations yet
            </p>
          ) : (
            logs.map((log, index) => (
              <div
                key={index}
                className={`log-item ${
                  log.success ? 'log-success' : 'log-error'
                }`}
              >
                <div className="log-timestamp">{formatDate(log.timestamp)}</div>
                <div className="log-type">
                  {log.type === 'balance' && 'Check Balance'}
                  {log.type === 'deposit' && 'Deposit'}
                  {log.type === 'withdraw' && 'Withdraw'}
                  {log.type === 'transfer' && 'Transfer'}
                </div>
                <div className="log-result">{log.result}</div>
              </div>
            ))
          )}
        </div>

        <div className="test-accounts">
          Accounts: ACC001 (Ahmed Hassan - $1,000), ACC002 (Yasmina -
          $2,500.50), ACC003 (Omar - $500.75), ACC004 (Leila - $10,000), ACC005
          (Kareem - $750.25)
        </div>
      </div>
    </div>
  )
}
