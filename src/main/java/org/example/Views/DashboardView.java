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
    private Button reloadButton;
    private Button logoutButton;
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

        String number = user.getAccountNumber();
        String maskedNumber = "*".repeat(Math.max(0, number.length() - 4)) + number.substring(Math.max(0, number.length() - 4));

        Label accountNumber = new Label("Account Number: " + maskedNumber);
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
        reloadButton = new Button("Reload");

        HBox actionBox = new HBox(10, amountField, depositButton, withdrawButton, reloadButton);
        actionBox.setAlignment(Pos.CENTER);

        statusLabel = new Label();
        statusLabel.setWrapText(true);

        depositButton.setOnAction(e -> executeTransaction(true));
        withdrawButton.setOnAction(e -> executeTransaction(false));
        reloadButton.setOnAction(e -> reloadBalance());

        historyTable = createHistoryTable();
        VBox.setVgrow(historyTable, Priority.ALWAYS);

        logoutButton = new Button("Log out");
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

        Task<Void> task = new Task<>() {
            @Override
            protected Void call() throws Exception {
                if(isDeposit) {
                    transactionService.deposit(user, amount);
                } else {
                    transactionService.withdraw(user, amount);
                }
                return null;
            }
        };

        task.setOnSucceeded(event -> {
            balanceLabel.setText("Balance: $" + user.getBalance());
            amountField.clear();
            showStatus(isDeposit ? "Deposit successful!" : "Withdrawal successful", false);

            loadHistoryAsync();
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

        setControlsDisabled(true);

        Task<List<Transaction>> loadTask = new Task<>() {
            @Override
            protected List<Transaction> call() throws Exception {
                return transactionService.getHistory(user);
            }
        };
        loadTask.setOnSucceeded(event -> {
            historyTable.setItems(FXCollections.observableArrayList(loadTask.getValue()));
            setControlsDisabled(false);
        });
        loadTask.setOnFailed(event -> {
            showStatus("Failed to load transactions", true);
            setControlsDisabled(false);
        });

        Thread thread = new Thread(loadTask);
        thread.setDaemon(true);
        thread.start();
    }

    private void reloadBalance() {
        Account user = session.getCurrentUser();

        setControlsDisabled(true);
        showStatus("Refreshing Balance", false);

        Task<BigDecimal> reloadTask = new Task<BigDecimal>() {
            @Override
            protected BigDecimal call() throws Exception {
                return accountService.getBalance(user.getId());
            }
        };

        reloadTask.setOnSucceeded(e -> {
            BigDecimal balance = reloadTask.getValue();
            user.setBalance(balance);
            balanceLabel.setText("Balance: $" + balance.toPlainString());
            showStatus("Balance updated!", false);
            setControlsDisabled(false);
        });

        reloadTask.setOnFailed(e -> {
            showStatus("Failed to refresh balance", false);
            setControlsDisabled(false);
        });

        Thread thread = new Thread(reloadTask);
        thread.setDaemon(true);
        thread.start();
    }

    private TableView<Transaction> createHistoryTable() {
        TableView<Transaction> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Transaction, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(data -> new SimpleStringProperty(String.valueOf(data.getValue().getTransactionId())));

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

        table.getColumns().addAll(idCol, typeCol, amountCol, balanceCol, dateCol);
        return table;
    }

    private void setControlsDisabled(boolean disabled) {
        depositButton.setDisable(disabled);
        withdrawButton.setDisable(disabled);
        reloadButton.setDisable(disabled);
        amountField.setDisable(disabled);
        logoutButton.setDisable(disabled);
    }

    private void showStatus(String output, boolean isError) {
        statusLabel.setTextFill(isError ? Color.RED : Color.GREEN);
        statusLabel.setText(output);
    }
}
