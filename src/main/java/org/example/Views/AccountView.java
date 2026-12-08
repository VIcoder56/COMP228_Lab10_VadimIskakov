package org.example.Views;

import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import org.example.Model.Account;
import org.example.Services.AccountService;
import org.example.Services.TransactionService;
import org.example.Session;

import java.sql.SQLException;

public class AccountView {
    private final Stage stage;
    private final AccountService accountService;
    private final Session session;
    private final TransactionService transactionService;

    public AccountView(Stage stage, AccountService accountService, Session session, TransactionService transactionService) {
        this.stage = stage;
        this.accountService = accountService;
        this.transactionService = transactionService;
        this.session = session;
    }

    public Scene createScene() {
        VBox root = new VBox(12);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(25));

        Label title = new Label("Campus Bank");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        TextField accountNumberField = new TextField();
        accountNumberField.setPromptText("Enter your account number");

        PasswordField pinField = new PasswordField();
        pinField.setPromptText("Enter your PIN (from 4 symbols)");

        Button submit = new Button("Continue");
        submit.setMaxWidth(Double.MAX_VALUE);

        Label error = new Label();
        error.setTextFill(Color.RED);
        error.setWrapText(true);

        submit.setOnAction(event -> {
            submit.setDisable(true);
            submit.setText("Logging in");
            error.setText("");

            String accountNumber = accountNumberField.getText();
            String rawPin = pinField.getText();

            Task<Account> task = new Task<>() {
                @Override
                protected Account call() throws Exception {
                    return accountService.authenticate(accountNumber, rawPin);
                }
            };

            task.setOnSucceeded(e -> {
                Account account = task.getValue();
                session.setCurrentUser(account);

                DashboardView dashboardView = new DashboardView(stage, accountService, transactionService, session);
                stage.setScene(dashboardView.createScene());
            });

            task.setOnFailed(e -> {
                Throwable exception = task.getException();

                if (exception instanceof IllegalArgumentException) {
                    error.setText(exception.getMessage());
                } else if (exception instanceof SQLException) {
                    error.setText("Database connection error.");
                } else {
                    error.setText("Unexpected error.");
                }

                submit.setDisable(false);
                submit.setText("Continue");
            });

            Thread thread = new Thread(task);
            thread.setDaemon(true);
            thread.start();
        });

        root.getChildren().addAll(title, accountNumberField, pinField, submit, error);
        return new Scene(root, 380, 280);
    }
}
