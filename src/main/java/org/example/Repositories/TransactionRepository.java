package org.example.Repositories;

import org.example.DatabaseConnection;
import org.example.Model.Transaction;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class TransactionRepository {
    public Transaction save(Connection conn, Transaction transaction) throws SQLException {
        String sql = """
                INSERT INTO transactions(account_id, transaction_type, amount, balance_after)
                VALUES(?, ?, ?, ?)
                """;
        try(
                PreparedStatement statement = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)
        ){
            statement.setInt(1, transaction.getAccountID());
            statement.setString(2, transaction.getTransactionType());
            statement.setBigDecimal(3, transaction.getAmount());
            statement.setBigDecimal(4, transaction.getBalanceAfter());

            statement.executeUpdate();

            try(ResultSet result = statement.getGeneratedKeys()) {
                if(result.next()) {
                    long generatedTransactionId = result.getLong(1);
                    return new Transaction(
                            generatedTransactionId,
                            transaction.getAccountID(),
                            transaction.getTransactionType(),
                            transaction.getAmount(),
                            transaction.getBalanceAfter(),
                            null
                    );
                }
            }
        }
        return null;
    }

    public List<Transaction> findByAccountId(int accountId) throws SQLException {
        String sql = """
                SELECT transaction_id, account_id, transaction_type, amount, balance_after, transaction_time
                FROM transactions
                WHERE account_id = ?
                ORDER BY transaction_time DESC, transaction_id DESC
               """;

        List<Transaction> transactions = new ArrayList<>();

        try(
                Connection conn = DatabaseConnection.getConnection();
                PreparedStatement statement = conn.prepareStatement(sql)
        ) {
            statement.setInt(1, accountId);
            try(ResultSet result = statement.executeQuery()) {
                while(result.next()) {
                    long transactionId = result.getLong("transaction_id");
                    int account_Id = result.getInt("account_id");
                    String transactionType = result.getString("transaction_type");
                    BigDecimal amount = result.getBigDecimal("amount");
                    BigDecimal balanceAfter = result.getBigDecimal("balance_after");
                    Timestamp sqlDate = result.getTimestamp("transaction_time");
                    LocalDateTime transactionTime = (sqlDate != null) ? sqlDate.toLocalDateTime() : null;
                    Transaction transaction = new Transaction(transactionId, account_Id, transactionType, amount, balanceAfter, transactionTime);
                    transactions.add(transaction);
                }
                return transactions;
            }
        }
    }
}
