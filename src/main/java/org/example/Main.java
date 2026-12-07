package org.example;

import javafx.application.Application;
import javafx.stage.Stage;
import org.example.Repositories.AccountRepository;
import org.example.Repositories.TransactionRepository;
import org.example.Services.AccountService;
import org.example.Services.TransactionService;
import org.example.Views.AccountView;

public class Main extends Application {
    @Override
    public void start(Stage stage) {
        Session session = new Session();
        AccountRepository accountRepository = new AccountRepository();
        TransactionRepository transactionRepository = new TransactionRepository();

        AccountService accountService = new AccountService(accountRepository);
        TransactionService transactionService = new TransactionService(accountRepository, transactionRepository);

        AccountView accountView = new AccountView(stage, accountService, session, transactionService);

        stage.setTitle("Campus Bank");
        stage.setScene(accountView.createScene());
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}