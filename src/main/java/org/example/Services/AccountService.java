package org.example.Services;

import org.example.Model.Account;
import org.example.Repositories.AccountRepository;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.SQLException;
import java.util.HexFormat;

public class AccountService {
    private AccountRepository accountRepository;

    public AccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    public Account authenticate(String accountNumber, String rawPin) throws SQLException {
        if(accountNumber == null || accountNumber.trim().isEmpty() || rawPin == null || rawPin.length() < 4) {
            throw new IllegalArgumentException("Account number cannot be empty and password must be at least 4 characters.");
        }

        String cleanAccountNumber = accountNumber.trim();
        String hashedPassword = hashPin(rawPin);

        Account existingAccount = accountRepository.findByAccountNumber(cleanAccountNumber);

        if(existingAccount == null || !existingAccount.getPinHashed().equals(hashedPassword)) {
            throw new IllegalArgumentException("Incorrect pin");
        }

        return existingAccount;
    }

    private String hashPin(String rawPin) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(
                    rawPin.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    public BigDecimal getBalance(int accountId) throws SQLException {
        return accountRepository.findBalance(accountId);
    }
}
