package org.example.Services;

import org.example.DatabaseConnection;
import org.example.Model.Account;
import org.example.Model.Transaction;
import org.example.Repositories.AccountRepository;
import org.example.Repositories.TransactionRepository;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class TransactionService {
    private AccountRepository accountRepository;
    private TransactionRepository transactionRepository;

    public TransactionService(AccountRepository accountRepository, TransactionRepository transactionRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    public void deposit(Account account, BigDecimal amount) throws SQLException {
        validate(amount);
        try(Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                BigDecimal currentBalance = accountRepository.findBalanceForUpdate(conn, account.getId());
                BigDecimal newBalance = currentBalance.add(amount);
                Transaction transaction = new Transaction(account.getId(), "DEPOSIT", amount, newBalance);
                accountRepository.updateBalance(conn, account.getId(), newBalance);
                transactionRepository.save(conn, transaction);

                conn.commit();

                account.setBalance(newBalance);
            } catch (Exception e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public void withdraw(Account account, BigDecimal amount) throws SQLException {
        validate(amount);

        try(Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                BigDecimal currentBalance = accountRepository.findBalanceForUpdate(conn, account.getId());
                if(currentBalance.compareTo(amount) < 0) {
                    throw new IllegalArgumentException("Not enough balance");
                }
                BigDecimal newBalance = currentBalance.subtract(amount);
                Transaction transaction = new Transaction(account.getId(), "WITHDRAWAL", amount, newBalance);
                accountRepository.updateBalance(conn, account.getId(), newBalance);
                transactionRepository.save(conn, transaction);

                conn.commit();

                account.setBalance(newBalance);
            } catch (Exception e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public List<Transaction> getHistory(Account account) throws SQLException {
        return transactionRepository.findByAccountId(account.getId());
    }

    private void validate(BigDecimal amount) {
        if(amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero.");
        }

        if(amount.scale() > 2) {
            throw new IllegalArgumentException("Amount must have at most two decimal places.");
        }
    }
}
