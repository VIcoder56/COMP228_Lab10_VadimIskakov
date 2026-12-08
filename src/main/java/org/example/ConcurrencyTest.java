package org.example;

import org.example.Model.Account;
import org.example.Repositories.AccountRepository;
import org.example.Repositories.TransactionRepository;
import org.example.Services.AccountService;
import org.example.Services.TransactionService;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.concurrent.CountDownLatch;

public class ConcurrencyTest {
    public static void main(String[] args) throws Exception {
        AccountRepository accountRepository = new AccountRepository();
        TransactionRepository transactionRepository = new TransactionRepository();
        AccountService accountService = new AccountService(accountRepository);
        TransactionService transactionService = new TransactionService(accountRepository, transactionRepository);

        String accountNumber = "40817810000000000002";

        Account account1 = accountRepository.findByAccountNumber(accountNumber);
        Account account2 = accountRepository.findByAccountNumber(accountNumber);

        BigDecimal amount = new BigDecimal("400.00");
        System.out.println("Initial balance: $" + account1.getBalance());

        CountDownLatch latch = new CountDownLatch(1);

        Thread thread1 = new Thread(() -> {
            try {
                latch.await();

                transactionService.withdraw(account1, amount);
                System.out.println("Thread 1: withdrawal successful");
            } catch (IllegalArgumentException e) {
                System.out.println("Thread 1: " + e.getMessage());
            } catch (Exception e) {
                e.printStackTrace();
            }
        });

        Thread thread2 = new Thread(() -> {
            try {
                latch.await();

                transactionService.withdraw(account2, amount);
                System.out.println("Thread 2: withdrawal successful");
            } catch (IllegalArgumentException e) {
                System.out.println("Thread 2: " + e.getMessage());
            } catch (Exception e) {
                e.printStackTrace();
            }
        });

        thread1.start();
        thread2.start();

        latch.countDown();

        thread1.join();
        thread2.join();

        BigDecimal finalBalance = accountService.getBalance(account1.getId());
        System.out.println("Final Balance: $" + finalBalance);
    }
}
