package org.example.Model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Account {
    private int accountId;
    private String accountNumber;
    private String customerName;
    private String hashedPin;
    private BigDecimal balance;
    private LocalDate createdAt;

    public Account(String accountNumber, String customerName,
                   String hashedPin, BigDecimal balance) {
        this.accountNumber = accountNumber;
        this.customerName = customerName;
        this.hashedPin = hashedPin;
        this.balance = balance;
    }

    public Account(int accountId, String accountNumber, String customerName,
                   String hashedPin, BigDecimal balance, LocalDate createdAt){
        this.accountId = accountId;
        this.accountNumber = accountNumber;
        this.customerName = customerName;
        this.hashedPin = hashedPin;
        this.balance = balance;
        this.createdAt = createdAt;
    }

    public int getId() {
        return accountId;
    }

    public String getAccountNumber(){
        return accountNumber;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getPinHashed() {
        return hashedPin;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal newBalance) {
        this.balance = newBalance;
    }

    public LocalDate getCreatedAt() {
        return createdAt;
    }
}
