package org.example.Views;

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

        TextField usernameField = new TextField();
        usernameField.setPromptText("Enter your username");

        PasswordField pinField = new PasswordField();
        pinField.setPromptText("Enter your PIN (from 4 symbols)");

        Button submit = new Button("Continue");
        submit.setMaxWidth(Double.MAX_VALUE);

        Label error = new Label();
        error.setTextFill(Color.RED);
        error.setWrapText(true);

        submit.setOnAction(event -> {
            submit.setDisable(true);
            error.setText("");

            try {
                Account account = accountService.authenticate(usernameField.getText(), pinField.getText());
                session.setCurrentUser(account);
                DashboardView dashboardView = new DashboardView(stage, accountService, transactionService, session);
                stage.setScene(dashboardView.createScene());
            } catch (IllegalArgumentException e) {
                error.setText(e.getMessage());
            } catch (SQLException e) {
                error.setText("Database Error: " + e.getMessage());
            } finally {
                submit.setDisable(false);
            }
        });

        root.getChildren().addAll(title, usernameField, pinField, submit, error);
        return new Scene(root, 380, 280);
    }
}
