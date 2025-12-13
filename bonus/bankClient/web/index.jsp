<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <title>Bank Service Client</title>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <style>
        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
        }

        body {
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
            background: linear-gradient(135deg, #0f0c29 0%, #302b63 50%, #24243e 100%);
            min-height: 100vh;
            display: flex;
            justify-content: center;
            align-items: center;
            padding: 20px;
        }

        .container {
            background: rgba(255, 255, 255, 0.95);
            border-radius: 24px;
            box-shadow: 0 25px 80px rgba(0, 0, 0, 0.5);
            width: 100%;
            max-width: 520px;
            overflow: hidden;
        }

        .header {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            padding: 30px;
            text-align: center;
            color: white;
        }

        .header h1 {
            font-size: 28px;
            font-weight: 600;
            margin-bottom: 8px;
            text-shadow: 0 2px 10px rgba(0,0,0,0.2);
        }

        .header p {
            opacity: 0.9;
            font-size: 14px;
        }

        .header .icon {
            font-size: 48px;
            margin-bottom: 15px;
        }

        .form-container {
            padding: 30px;
        }

        .input-group {
            margin-bottom: 20px;
        }

        .input-group label {
            display: block;
            margin-bottom: 8px;
            color: #4a4a4a;
            font-weight: 500;
            font-size: 14px;
        }

        .input-group input {
            width: 100%;
            padding: 14px 18px;
            border: 2px solid #e0e0e0;
            border-radius: 12px;
            font-size: 16px;
            transition: all 0.3s ease;
            background: #fafafa;
        }

        .input-group input:focus {
            outline: none;
            border-color: #667eea;
            background: white;
            box-shadow: 0 0 0 4px rgba(102, 126, 234, 0.1);
        }

        .input-group input::placeholder {
            color: #aaa;
        }

        .buttons-grid {
            display: grid;
            grid-template-columns: repeat(2, 1fr);
            gap: 12px;
            margin-top: 25px;
        }

        .btn {
            padding: 14px 20px;
            border: none;
            border-radius: 12px;
            font-size: 15px;
            font-weight: 600;
            cursor: pointer;
            transition: all 0.3s ease;
            display: flex;
            align-items: center;
            justify-content: center;
            gap: 8px;
        }

        .btn:hover {
            transform: translateY(-2px);
            box-shadow: 0 8px 25px rgba(0, 0, 0, 0.15);
        }

        .btn:active {
            transform: translateY(0);
        }

        .btn-balance {
            background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);
            color: white;
        }

        .btn-deposit {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: white;
        }

        .btn-withdraw {
            background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
            color: white;
        }

        .btn-transfer {
            background: linear-gradient(135deg, #fa709a 0%, #fee140 100%);
            color: #333;
        }

        .btn-accounts {
            background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
            color: white;
            grid-column: span 2;
        }

        .result-box {
            margin-top: 25px;
            padding: 20px;
            border-radius: 12px;
            animation: fadeIn 0.4s ease;
        }

        @keyframes fadeIn {
            from { opacity: 0; transform: translateY(-10px); }
            to { opacity: 1; transform: translateY(0); }
        }

        .result-success {
            background: linear-gradient(135deg, #d4fc79 0%, #96e6a1 100%);
            color: #1a5928;
            border-left: 4px solid #38ef7d;
        }

        .result-error {
            background: linear-gradient(135deg, #ffecd2 0%, #fcb69f 100%);
            color: #8b3a3a;
            border-left: 4px solid #f5576c;
        }

        .result-info {
            background: linear-gradient(135deg, #a8edea 0%, #fed6e3 100%);
            color: #2d4059;
            border-left: 4px solid #667eea;
        }

        .result-box h3 {
            font-size: 16px;
            margin-bottom: 8px;
            display: flex;
            align-items: center;
            gap: 8px;
        }

        .result-box p {
            font-size: 14px;
            line-height: 1.6;
            white-space: pre-line;
        }

        .balance-display {
            font-size: 32px;
            font-weight: 700;
            text-align: center;
            padding: 10px 0;
        }

        .test-accounts {
            background: #f8f9fa;
            border-radius: 8px;
            padding: 12px;
            margin-top: 20px;
            font-size: 12px;
            color: #666;
        }

        .test-accounts strong {
            color: #333;
        }

        .divider {
            height: 1px;
            background: linear-gradient(90deg, transparent, #ddd, transparent);
            margin: 20px 0;
        }
    </style>
</head>
<body>

<div class="container">
    <div class="header">
        <div class="icon">🏦</div>
        <h1>SecureBank Portal</h1>
        <p>Your trusted banking web service client</p>
    </div>

    <div class="form-container">
        <form action="index.jsp" method="POST">
            <div class="input-group">
                <label for="accountId">📋 Account ID</label>
                <input type="text" id="accountId" name="accountId" 
                       placeholder="e.g., ACC001" 
                       value="<%= request.getParameter("accountId") != null ? request.getParameter("accountId") : "" %>">
            </div>

            <div class="input-group">
                <label for="amount">💰 Amount ($)</label>
                <input type="number" id="amount" name="amount" step="0.01" min="0" 
                       placeholder="e.g., 100.00"
                       value="<%= request.getParameter("amount") != null ? request.getParameter("amount") : "" %>">
            </div>

            <div class="input-group">
                <label for="toAccount">🔄 Destination Account (for transfers)</label>
                <input type="text" id="toAccount" name="toAccount" 
                       placeholder="e.g., ACC002"
                       value="<%= request.getParameter("toAccount") != null ? request.getParameter("toAccount") : "" %>">
            </div>

            <div class="buttons-grid">
                <button type="submit" name="action" value="balance" class="btn btn-balance">
                    📊 Check Balance
                </button>
                <button type="submit" name="action" value="deposit" class="btn btn-deposit">
                    💵 Deposit
                </button>
                <button type="submit" name="action" value="withdraw" class="btn btn-withdraw">
                    💸 Withdraw
                </button>
                <button type="submit" name="action" value="transfer" class="btn btn-transfer">
                    🔄 Transfer
                </button>
                <button type="submit" name="action" value="accounts" class="btn btn-accounts">
                    📋 View Test Accounts
                </button>
            </div>
        </form>

        <%
            String action = request.getParameter("action");

            if (action != null) {
                try {
                    // Instantiate the service
                    bankservice.Bank_Service service = new bankservice.Bank_Service();
                    bankservice.Bank port = service.getBankPort();

                    String accountId = request.getParameter("accountId");
                    String toAccount = request.getParameter("toAccount");
                    String amountStr = request.getParameter("amount");

                    if (action.equals("balance")) {
                        if (accountId == null || accountId.trim().isEmpty()) {
                            out.println("<div class='result-box result-error'>");
                            out.println("<h3>⚠️ Error</h3>");
                            out.println("<p>Please enter an Account ID.</p>");
                            out.println("</div>");
                        } else {
                            double balance = port.checkBalance(accountId.trim());
                            if (balance < 0) {
                                out.println("<div class='result-box result-error'>");
                                out.println("<h3>⚠️ Account Not Found</h3>");
                                out.println("<p>Account '" + accountId + "' does not exist.</p>");
                                out.println("</div>");
                            } else {
                                out.println("<div class='result-box result-success'>");
                                out.println("<h3>✅ Balance Retrieved</h3>");
                                out.println("<p class='balance-display'>$" + String.format("%.2f", balance) + "</p>");
                                out.println("<p style='text-align:center;'>Account: " + accountId + "</p>");
                                out.println("</div>");
                            }
                        }
                    }

                    if (action.equals("deposit")) {
                        if (accountId == null || accountId.trim().isEmpty()) {
                            out.println("<div class='result-box result-error'>");
                            out.println("<h3>⚠️ Error</h3>");
                            out.println("<p>Please enter an Account ID.</p>");
                            out.println("</div>");
                        } else if (amountStr == null || amountStr.trim().isEmpty()) {
                            out.println("<div class='result-box result-error'>");
                            out.println("<h3>⚠️ Error</h3>");
                            out.println("<p>Please enter an amount to deposit.</p>");
                            out.println("</div>");
                        } else {
                            double amount = Double.parseDouble(amountStr);
                            String result = port.deposit(accountId.trim(), amount);
                            String cssClass = result.startsWith("Success") ? "result-success" : "result-error";
                            String icon = result.startsWith("Success") ? "✅" : "⚠️";
                            out.println("<div class='result-box " + cssClass + "'>");
                            out.println("<h3>" + icon + " Deposit Result</h3>");
                            out.println("<p>" + result + "</p>");
                            out.println("</div>");
                        }
                    }

                    if (action.equals("withdraw")) {
                        if (accountId == null || accountId.trim().isEmpty()) {
                            out.println("<div class='result-box result-error'>");
                            out.println("<h3>⚠️ Error</h3>");
                            out.println("<p>Please enter an Account ID.</p>");
                            out.println("</div>");
                        } else if (amountStr == null || amountStr.trim().isEmpty()) {
                            out.println("<div class='result-box result-error'>");
                            out.println("<h3>⚠️ Error</h3>");
                            out.println("<p>Please enter an amount to withdraw.</p>");
                            out.println("</div>");
                        } else {
                            double amount = Double.parseDouble(amountStr);
                            String result = port.withdraw(accountId.trim(), amount);
                            String cssClass = result.startsWith("Success") ? "result-success" : "result-error";
                            String icon = result.startsWith("Success") ? "✅" : "⚠️";
                            out.println("<div class='result-box " + cssClass + "'>");
                            out.println("<h3>" + icon + " Withdrawal Result</h3>");
                            out.println("<p>" + result + "</p>");
                            out.println("</div>");
                        }
                    }

                    if (action.equals("transfer")) {
                        if (accountId == null || accountId.trim().isEmpty()) {
                            out.println("<div class='result-box result-error'>");
                            out.println("<h3>⚠️ Error</h3>");
                            out.println("<p>Please enter a source Account ID.</p>");
                            out.println("</div>");
                        } else if (toAccount == null || toAccount.trim().isEmpty()) {
                            out.println("<div class='result-box result-error'>");
                            out.println("<h3>⚠️ Error</h3>");
                            out.println("<p>Please enter a destination Account ID.</p>");
                            out.println("</div>");
                        } else if (amountStr == null || amountStr.trim().isEmpty()) {
                            out.println("<div class='result-box result-error'>");
                            out.println("<h3>⚠️ Error</h3>");
                            out.println("<p>Please enter an amount to transfer.</p>");
                            out.println("</div>");
                        } else {
                            double amount = Double.parseDouble(amountStr);
                            String result = port.transfer(accountId.trim(), toAccount.trim(), amount);
                            String cssClass = result.startsWith("Success") ? "result-success" : "result-error";
                            String icon = result.startsWith("Success") ? "✅" : "⚠️";
                            out.println("<div class='result-box " + cssClass + "'>");
                            out.println("<h3>" + icon + " Transfer Result</h3>");
                            out.println("<p>" + result + "</p>");
                            out.println("</div>");
                        }
                    }

                    if (action.equals("accounts")) {
                        String result = port.getAccountList();
                        out.println("<div class='result-box result-info'>");
                        out.println("<h3>📋 Test Accounts</h3>");
                        out.println("<p>" + result.replace("\n", "<br>") + "</p>");
                        out.println("</div>");
                    }

                } catch (NumberFormatException ex) {
                    out.println("<div class='result-box result-error'>");
                    out.println("<h3>⚠️ Invalid Input</h3>");
                    out.println("<p>Please enter a valid number for the amount.</p>");
                    out.println("</div>");
                } catch (Exception ex) {
                    out.println("<div class='result-box result-error'>");
                    out.println("<h3>⚠️ Connection Error</h3>");
                    out.println("<p>Could not connect to Bank Service.</p>");
                    out.println("<p style='font-size:12px;margin-top:10px;opacity:0.8;'>Error: " + ex.getMessage() + "</p>");
                    out.println("</div>");
                }
            }
        %>

        <div class="test-accounts">
            <strong>💡 Tip:</strong> Pre-loaded test accounts: ACC001 ($1,000), ACC002 ($2,500.50), ACC003 ($500.75), ACC004 ($10,000), ACC005 ($750.25)
        </div>
    </div>
</div>

</body>
</html>
