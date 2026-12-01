package com.proyecto.controllers;

import com.proyecto.dao.accountsDAO;
import com.proyecto.dao.clients_codesDAO;
import com.proyecto.dao.depositsDAO;
import com.proyecto.dao.transfersDAO;
import com.proyecto.models.Account;
import com.proyecto.models.ClientCode;
import com.proyecto.models.Deposit;
import com.proyecto.models.Transfer;
import java.sql.SQLException;
import java.util.List;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

public class TransactionController {

    @FXML private TableView<Deposit> depositsTable;
    @FXML private TableColumn<Deposit, Integer> depositIdColumn;
    @FXML private TableColumn<Deposit, Integer> depositAccountColumn;
    @FXML private TableColumn<Deposit, Integer> depositCodeColumn;
    @FXML private TableColumn<Deposit, Double> depositAmountColumn;
    @FXML private TableColumn<Deposit, String> depositDateColumn;
    @FXML private ComboBox<Account> depositAccountSelector;
    @FXML private ComboBox<ClientCode> depositCodeSelector;
    @FXML private TextField depositAmountField;

    @FXML private TableView<Transfer> transfersTable;
    @FXML private TableColumn<Transfer, Integer> transferIdColumn;
    @FXML private TableColumn<Transfer, Integer> transferOriginColumn;
    @FXML private TableColumn<Transfer, Integer> transferDestinationColumn;
    @FXML private TableColumn<Transfer, Integer> transferCodeColumn;
    @FXML private TableColumn<Transfer, Double> transferAmountColumn;
    @FXML private TableColumn<Transfer, String> transferDateColumn;
    @FXML private ComboBox<Account> transferOriginSelector;
    @FXML private ComboBox<Account> transferDestinationSelector;
    @FXML private ComboBox<ClientCode> transferCodeSelector;
    @FXML private TextField transferAmountField;

    private final depositsDAO depositDao = new depositsDAO();
    private final transfersDAO transferDao = new transfersDAO();
    private final accountsDAO accountDao = new accountsDAO();
    private final clients_codesDAO clientCodeDao = new clients_codesDAO();

    @FXML
    private void initialize() {
        depositIdColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        depositAccountColumn.setCellValueFactory(new PropertyValueFactory<>("idAc"));
        depositCodeColumn.setCellValueFactory(new PropertyValueFactory<>("idClientCode"));
        depositAmountColumn.setCellValueFactory(new PropertyValueFactory<>("amount"));
        depositDateColumn.setCellValueFactory(new PropertyValueFactory<>("date"));
        transferIdColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        transferOriginColumn.setCellValueFactory(new PropertyValueFactory<>("idAcOrigin"));
        transferDestinationColumn.setCellValueFactory(new PropertyValueFactory<>("idAcDest"));
        transferCodeColumn.setCellValueFactory(new PropertyValueFactory<>("idClientCode"));
        transferAmountColumn.setCellValueFactory(new PropertyValueFactory<>("amount"));
        transferDateColumn.setCellValueFactory(new PropertyValueFactory<>("date"));
        depositsTable.getSelectionModel().selectedItemProperty().addListener((obs, previous, selected) -> {
            if (selected != null) {
                selectById(depositAccountSelector, selected.getIdAc(), Account::getId);
                selectById(depositCodeSelector, selected.getIdClientCode(), ClientCode::getId);
                depositAmountField.setText(String.valueOf(selected.getAmount()));
                depositAccountSelector.setDisable(true);
                depositCodeSelector.setDisable(true);
            }
        });
        transfersTable.getSelectionModel().selectedItemProperty().addListener((obs, previous, selected) -> {
            if (selected != null) {
                selectById(transferOriginSelector, selected.getIdAcOrigin(), Account::getId);
                selectById(transferDestinationSelector, selected.getIdAcDest(), Account::getId);
                selectById(transferCodeSelector, selected.getIdClientCode(), ClientCode::getId);
                transferAmountField.setText(String.valueOf(selected.getAmount()));
                transferOriginSelector.setDisable(true);
                transferDestinationSelector.setDisable(true);
                transferCodeSelector.setDisable(true);
            }
        });
        refresh();
    }

    @FXML
    private void createDeposit() {
        Account account = depositAccountSelector.getValue();
        ClientCode code = depositCodeSelector.getValue();
        if (account == null || code == null || code.getUsed() != 0) {
            showMessage("Selecciona la cuenta y un código de cliente disponible.", Alert.AlertType.ERROR);
            return;
        }
        try {
            Deposit deposit = new Deposit(account.getId(), code.getId(), readAmount(depositAmountField));
            if (!depositDao.insertDeposit(deposit)) {
                showMessage("No se pudo registrar el depósito.", Alert.AlertType.ERROR);
                return;
            }
            refresh();
            clearDepositForm();
            showMessage("Depósito registrado y saldo actualizado.", Alert.AlertType.INFORMATION);
        } catch (IllegalArgumentException e) {
            showMessage(e.getMessage(), Alert.AlertType.ERROR);
        } catch (SQLException e) {
            showMessage("No se pudo registrar el depósito: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void updateDeposit() {
        Deposit selected = depositsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showMessage("Selecciona un depósito para actualizarlo.", Alert.AlertType.ERROR);
            return;
        }
        try {
            Deposit updated = new Deposit(selected.getIdAc(), selected.getIdClientCode(),
                    readAmount(depositAmountField));
            updated.setId(selected.getId());
            if (!depositDao.updateDeposit(updated)) {
                showMessage("No se pudo actualizar el depósito.", Alert.AlertType.ERROR);
                return;
            }
            refresh();
            clearDepositForm();
        } catch (IllegalArgumentException e) {
            showMessage(e.getMessage(), Alert.AlertType.ERROR);
        } catch (SQLException e) {
            showMessage("No se pudo actualizar el depósito: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void deleteDeposit() {
        Deposit selected = depositsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showMessage("Selecciona un depósito para eliminarlo.", Alert.AlertType.ERROR);
            return;
        }
        if (!confirm("Eliminar el depósito también revertirá el monto del saldo si todavía está disponible.")) {
            return;
        }
        try {
            if (!depositDao.deleteDeposit(selected.getId())) {
                showMessage("No se pudo eliminar el depósito.", Alert.AlertType.ERROR);
                return;
            }
            refresh();
            clearDepositForm();
        } catch (SQLException e) {
            showMessage("No se pudo eliminar el depósito: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void clearDepositForm() {
        depositsTable.getSelectionModel().clearSelection();
        depositAccountSelector.setDisable(false);
        depositCodeSelector.setDisable(false);
        depositAccountSelector.setValue(null);
        depositCodeSelector.setValue(null);
        depositAmountField.clear();
    }

    @FXML
    private void createTransfer() {
        Account origin = transferOriginSelector.getValue();
        Account destination = transferDestinationSelector.getValue();
        ClientCode code = transferCodeSelector.getValue();
        if (origin == null || destination == null || code == null || code.getUsed() != 0) {
            showMessage("Selecciona las cuentas y un código de cliente disponible.", Alert.AlertType.ERROR);
            return;
        }
        try {
            Transfer transfer = new Transfer(origin.getId(), destination.getId(), code.getId(),
                    readAmount(transferAmountField));
            if (!transferDao.insertTransfer(transfer)) {
                showMessage("No se pudo registrar la transferencia.", Alert.AlertType.ERROR);
                return;
            }
            refresh();
            clearTransferForm();
            showMessage("Transferencia registrada y saldos actualizados.", Alert.AlertType.INFORMATION);
        } catch (IllegalArgumentException e) {
            showMessage(e.getMessage(), Alert.AlertType.ERROR);
        } catch (SQLException e) {
            showMessage("No se pudo registrar la transferencia: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void updateTransfer() {
        Transfer selected = transfersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showMessage("Selecciona una transferencia para actualizarla.", Alert.AlertType.ERROR);
            return;
        }
        try {
            Transfer updated = new Transfer(selected.getIdAcOrigin(), selected.getIdAcDest(),
                    selected.getIdClientCode(), readAmount(transferAmountField));
            updated.setId(selected.getId());
            if (!transferDao.updateTransfer(updated)) {
                showMessage("No se pudo actualizar la transferencia.", Alert.AlertType.ERROR);
                return;
            }
            refresh();
            clearTransferForm();
        } catch (IllegalArgumentException e) {
            showMessage(e.getMessage(), Alert.AlertType.ERROR);
        } catch (SQLException e) {
            showMessage("No se pudo actualizar la transferencia: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void deleteTransfer() {
        Transfer selected = transfersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showMessage("Selecciona una transferencia para eliminarla.", Alert.AlertType.ERROR);
            return;
        }
        if (!confirm("Eliminar la transferencia revertirá los saldos solo si el dinero sigue disponible.")) {
            return;
        }
        try {
            if (!transferDao.deleteTransfer(selected.getId())) {
                showMessage("No se pudo eliminar la transferencia.", Alert.AlertType.ERROR);
                return;
            }
            refresh();
            clearTransferForm();
        } catch (SQLException e) {
            showMessage("No se pudo eliminar la transferencia: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void clearTransferForm() {
        transfersTable.getSelectionModel().clearSelection();
        transferOriginSelector.setDisable(false);
        transferDestinationSelector.setDisable(false);
        transferCodeSelector.setDisable(false);
        transferOriginSelector.setValue(null);
        transferDestinationSelector.setValue(null);
        transferCodeSelector.setValue(null);
        transferAmountField.clear();
    }

    private void refresh() {
        try {
            List<Account> accounts = accountDao.getAllAccounts();
            List<ClientCode> codes = clientCodeDao.getAllClientCodes();
            depositsTable.setItems(FXCollections.observableArrayList(depositDao.getAllDeposits()));
            transfersTable.setItems(FXCollections.observableArrayList(transferDao.getAllTransfers()));
            depositAccountSelector.setItems(FXCollections.observableArrayList(accounts));
            transferOriginSelector.setItems(FXCollections.observableArrayList(accounts));
            transferDestinationSelector.setItems(FXCollections.observableArrayList(accounts));
            depositCodeSelector.setItems(FXCollections.observableArrayList(codes));
            transferCodeSelector.setItems(FXCollections.observableArrayList(codes));
        } catch (SQLException e) {
            showMessage("No se pudieron cargar las operaciones: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private static double readAmount(TextField field) {
        final double amount;
        try {
            amount = Double.parseDouble(field.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El monto debe ser un número válido.");
        }
        if (!Double.isFinite(amount) || amount <= 0) {
            throw new IllegalArgumentException("El monto debe ser mayor que cero.");
        }
        return amount;
    }

    private static <T> void selectById(ComboBox<T> selector, int id,
                                       java.util.function.ToIntFunction<T> idGetter) {
        selector.getItems().stream().filter(item -> idGetter.applyAsInt(item) == id)
                .findFirst().ifPresent(selector::setValue);
    }

    private boolean confirm(String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, message, ButtonType.YES, ButtonType.NO);
        alert.setHeaderText(null);
        return alert.showAndWait().orElse(ButtonType.NO) == ButtonType.YES;
    }

    private void showMessage(String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(type == Alert.AlertType.ERROR ? "Error" : "Operaciones bancarias");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
