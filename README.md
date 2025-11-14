**Lambda-based AI Financial Report Maker**

The Lambda function is designed to be invoked programmatically using the AWS SDK (boto3 in Python) via its ARN. The invoking script reads AWS credentials securely from environment variables, constructs a payload of client data, and sends it to the Lambda function. The function returns a detailed financial advisory response, which the script then prints.

Key components:

Environment loading using dotenv to manage AWS credentials.

AWS Lambda boto3 client initialization with provided credentials and region.

Defined payload structure including client demographics, income, expenses, investment horizon, risk tolerance, and account details.

Lambda invocation via invoke() method with synchronous execution.

JSON parsing of the Lambda response to extract the financial report.

Example payload:

```{
  "clientName": "Alice",
  "age": 35,
  "clientProfile": "moderate",
  "monthlyIncome": 5000,
  "monthlyExpenses": 3000,
  "financialGoals": "retirement planning",
  "investmentHorizon": 20,
  "riskTolerance": "medium",
  "accounts": [
    {
      "accountType": "savings",
      "balance": 20000,
      "interestRate": 0.02,
      "currency": "USD"
    }
  ]
}
```

Example output: 

```Lambda response:
{
  "message": "Based on your financial profile, recommended next steps are...",
  ...
}
```

