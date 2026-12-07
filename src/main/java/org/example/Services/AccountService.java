package org.example.Services;

import org.example.Model.Account;
import org.example.Repositories.AccountRepository;

import java.math.BigDecimal;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.sql.SQLException;
import java.util.Base64;

public class AccountService {
    private AccountRepository accountRepository;
    private static final String ACCOUNT_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    public AccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    public Account authenticate(String username, String rawPin) throws SQLException {
        if(username == null || username.trim().isEmpty() || rawPin == null || rawPin.length() < 4) {
            throw new IllegalArgumentException("Username cannot be empty and password must be at least 4 characters.");
        }

        String cleanUsername = username.trim();
        String hashedPassword = hashPin(rawPin);

        Account existingAccount = accountRepository.findByUsername(cleanUsername);

        if(existingAccount != null) {
            if(existingAccount.getPinHashed().equals(hashedPassword)) {
                return existingAccount;
            } else {
                throw new IllegalArgumentException("Incorrect pin");
            }
        } else {
            String accountNumber = generateAccountNumber();
            Account newAccount = new Account(accountNumber, cleanUsername, hashedPassword, BigDecimal.ZERO);
            return accountRepository.save(newAccount);
        }
    }

    private String generateAccountNumber() {
        StringBuilder sb = new StringBuilder(20);
        for(int i = 0; i < 20; i++) {
            int index = RANDOM.nextInt(ACCOUNT_CHARS.length());
            sb.append(ACCOUNT_CHARS.charAt(index));
        }
        return sb.toString();
    }

    private String hashPin(String RawPin) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return Base64.getEncoder().encodeToString(digest.digest(RawPin.getBytes()));
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }
}
