package org.example.Views;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import org.example.Model.Account;
import org.example.Model.Transaction;
import org.example.Services.AccountService;
import org.example.Services.TransactionService;
import org.example.Session;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class DashboardView {
    private final Stage stage;
    private final AccountService accountService;
    private final TransactionService transactionService;
    private final Session session;

    private TextField amountField;
    private Label statusLabel;
    private Label balanceLabel;
    private Button depositButton;
    private Button withdrawButton;
    private TableView<Transaction> historyTable;

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");

    public DashboardView(Stage stage, AccountService accountService, TransactionService transactionService, Session session) {
        this.stage = stage;
        this.accountService = accountService;
        this.transactionService = transactionService;
        this.session = session;
    }

    public Scene createScene() {
        Account user = session.getCurrentUser();

        VBox root = new VBox(15);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(25));

        Label welcome = new Label("Welcome, " + user.getCustomerName() + "!");
        welcome.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        Label accountNumber = new Label("Account Number: " + user.getAccountNumber());
        accountNumber.setStyle("-fx-font-size: 13px;");

        balanceLabel = new Label("Balance: $" + user.getBalance());
        balanceLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: green;");

        amountField = new TextField();
        amountField.setPromptText("Enter amount");
        HBox.setHgrow(amountField, Priority.ALWAYS);

        amountField.setTextFormatter(new TextFormatter<>(change -> {
            if(change.getControlNewText().matches("\\d*(\\.\\d{0,2})?")) {
                return change;
            }
            return null;
        }));

        depositButton = new Button("Deposit");
        withdrawButton = new Button("Withdrawal");

        HBox actionBox = new HBox(10, amountField, depositButton, withdrawButton);
        actionBox.setAlignment(Pos.CENTER);

        statusLabel = new Label();
        statusLabel.setWrapText(true);

        depositButton.setOnAction(e -> executeTransaction(true));
        withdrawButton.setOnAction(e -> executeTransaction(false));

        historyTable = createHistoryTable();
        VBox.setVgrow(historyTable, Priority.ALWAYS);

        Button logoutButton = new Button("Log out");
        logoutButton.setOnAction(event -> {
            session.clear();
            AccountView accountView = new AccountView(stage, accountService, session, transactionService);
            stage.setScene(accountView.createScene());
        });

        root.getChildren().addAll(welcome, accountNumber, balanceLabel,
                new Separator(),
                actionBox, statusLabel,
                historyTable, logoutButton);

        loadHistoryAsync();

        return new Scene (root, 580, 500);
    }

    private void executeTransaction(boolean isDeposit) {
        Account user = session.getCurrentUser();
        String rawText = amountField.getText().trim();

        if(rawText.isEmpty() || rawText.equals(".")) {
            showStatus("Please enter correct data", true);
            return;
        }

        BigDecimal amount = new BigDecimal(rawText);
        setControlsDisabled(true);
        showStatus("Processing...", false);

        Task<List<Transaction>> task = new Task<>() {
            @Override
            protected List<Transaction> call() throws Exception {
                if(isDeposit) {
                    transactionService.deposit(user, amount);
                } else {
                    transactionService.withdraw(user, amount);
                }
                return transactionService.getHistory(user);
            }
        };

        task.setOnSucceeded(event -> {
            balanceLabel.setText("Balance: $" + user.getBalance());
            historyTable.setItems(FXCollections.observableArrayList(task.getValue()));
            amountField.clear();
            showStatus(isDeposit ? "Deposit successful!" : "Withdrawal successful", false);
            setControlsDisabled(false);
        });

        task.setOnFailed(event -> {
            Throwable ex = task.getException();
            showStatus("Error: " + (ex != null ? ex.getMessage() : "Unknown error"), true);
            setControlsDisabled(false);
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    private void loadHistoryAsync() {
        Account user = session.getCurrentUser();
        Task<List<Transaction>> loadTask = new Task<>() {
            @Override
            protected List<Transaction> call() throws Exception {
                return transactionService.getHistory(user);
            }
        };
        loadTask.setOnSucceeded(event -> {
            historyTable.setItems(FXCollections.observableArrayList(loadTask.getValue()));
        });
        loadTask.setOnFailed(event -> {
            showStatus("Failed to load transactions", true);
        });

        Thread thread = new Thread(loadTask);
        thread.setDaemon(true);
        thread.start();
    }

    private TableView<Transaction> createHistoryTable() {
        TableView<Transaction> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Transaction, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTransactionType()));

        TableColumn<Transaction, String> amountCol = new TableColumn<>("Amount");
        amountCol.setCellValueFactory(data -> new SimpleStringProperty("$" + data.getValue().getAmount()));

        TableColumn<Transaction, String> balanceCol = new TableColumn<>("Balance After");
        balanceCol.setCellValueFactory(data -> new SimpleStringProperty("$" + data.getValue().getBalanceAfter()));

        TableColumn<Transaction, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(data -> new SimpleStringProperty(
                data.getValue().getTransactionTime() != null ? data.getValue().getTransactionTime().format(FORMATTER) : "-"
        ));

        table.getColumns().addAll(typeCol, amountCol, balanceCol, dateCol);
        return table;
    }

    private void setControlsDisabled(boolean disabled) {
        depositButton.setDisable(disabled);
        withdrawButton.setDisable(disabled);
        amountField.setDisable(disabled);
    }

    private void showStatus(String output, boolean isError) {
        statusLabel.setTextFill(isError ? Color.RED : Color.GREEN);
        statusLabel.setText(output);
    }
}
