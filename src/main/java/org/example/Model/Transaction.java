package org.example.Model;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalDateTime;

public class Transaction {
    private long transactionId;
    private int accountID;
    private String transactionType;
    private BigDecimal amount;
    private BigDecimal balanceAfter;
    private LocalDateTime transactionTime;

    public Transaction(int accountID, String transactionType, BigDecimal amount, BigDecimal balanceAfter){
        this.accountID = accountID;
        this.transactionType = transactionType;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
    }

    public Transaction(long transactionId, int accountID, String transactionType,
                       BigDecimal amount, BigDecimal balanceAfter, LocalDateTime transactionTime){
        this.transactionId = transactionId;
        this.accountID = accountID;
        this.transactionType = transactionType;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.transactionTime = transactionTime;
    }

    public long getTransactionId() {
        return transactionId;
    }

    public int getAccountID() {
        return accountID;
    }

    public String getTransactionType() {
        return transactionType;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public BigDecimal getBalanceAfter() {
        return balanceAfter;
    }

    public LocalDateTime getTransactionTime() {
        return transactionTime;
    }
}
