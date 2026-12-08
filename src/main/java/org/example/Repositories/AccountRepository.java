package org.example.Repositories;

import org.example.DatabaseConnection;
import org.example.Model.Account;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;

public class AccountRepository {
    public Account findByAccountNumber(String account_number) throws  SQLException {
        String sql = """
                SELECT account_id, account_number, customer_name,\s
                pin_hash, balance, created_at
                FROM accounts
                WHERE account_number = ?
                """;

        try(
                Connection conn = DatabaseConnection.getConnection();
                PreparedStatement statement = conn.prepareStatement(sql)
        ) {
            statement.setString(1, account_number);
            try(ResultSet result = statement.executeQuery()) {
                if(result.next()) {
                    int accountId = result.getInt("account_id");
                    String accountNumber = result.getString("account_number");
                    String customerName = result.getString("customer_name");
                    String pinHash = result.getString("pin_hash");
                    BigDecimal balance = result.getBigDecimal("balance");
                    Date sqlDate = result.getDate("created_at");
                    LocalDate createdAt = (sqlDate != null) ? sqlDate.toLocalDate() : null;

                    return new Account(accountId, accountNumber, customerName, pinHash, balance, createdAt);
                }
            }
        }
        return null;
    }

    public void updateBalance(Connection conn, int accountId, BigDecimal newBalance) throws SQLException {
        String sql = """
                    UPDATE accounts
                    SET balance = ?
                    WHERE account_id = ?
                """;

        try(
                PreparedStatement statement = conn.prepareStatement(sql)
        ) {
            statement.setBigDecimal(1, newBalance);
            statement.setInt(2, accountId);
            int rowsUpdated = statement.executeUpdate();

            if(rowsUpdated == 0) {
                throw new IllegalArgumentException("Account " + accountId + " is not found");
            }
        }
    }

    public BigDecimal findBalanceForUpdate(Connection conn, int accountId) throws SQLException {
        String sql = """
                SELECT balance
                FROM accounts
                WHERE account_id = ?
                FOR UPDATE
                """;

        try(PreparedStatement statement = conn.prepareStatement(sql)) {
            statement.setInt(1, accountId);
            try(ResultSet result = statement.executeQuery()) {
                if(result.next()) {
                    return result.getBigDecimal("balance");
                }
                throw new IllegalArgumentException("Account " + accountId + " is not found");
            }
        }
    }

    public BigDecimal findBalance(int accountId) throws SQLException {
        String sql = """
                SELECT balance
                FROM accounts
                WHERE account_id =?
                """;

        try(
                Connection conn = DatabaseConnection.getConnection();
                PreparedStatement statement = conn.prepareStatement(sql)
        ) {
            statement.setInt(1, accountId);
            try(ResultSet result = statement.executeQuery()) {
                if(result.next()) {
                    return result.getBigDecimal("balance");
                }
                throw new IllegalArgumentException("Account " + accountId + "is not found");
            }
        }
    }
}
