package com.proyecto.controllers;

import com.proyecto.dao.accountsDAO;
import com.proyecto.dao.clientsDAO;
import com.proyecto.models.Account;
import com.proyecto.models.Client;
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

public class AccountController {

    @FXML private TableView<Account> accountsTable;
    @FXML private TableColumn<Account, Integer> idColumn;
    @FXML private TableColumn<Account, Integer> clientIdColumn;
    @FXML private TableColumn<Account, String> numberColumn;
    @FXML private TableColumn<Account, Double> balanceColumn;
    @FXML private ComboBox<Client> clientSelector;
    @FXML private TextField numberField;
    @FXML private TextField balanceField;

    private final accountsDAO accountDao = new accountsDAO();
    private final clientsDAO clientDao = new clientsDAO();

    @FXML
    private void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        clientIdColumn.setCellValueFactory(new PropertyValueFactory<>("idClient"));
        numberColumn.setCellValueFactory(new PropertyValueFactory<>("accountNumber"));
        balanceColumn.setCellValueFactory(new PropertyValueFactory<>("balance"));
        accountsTable.getSelectionModel().selectedItemProperty().addListener((obs, previous, selected) -> {
            if (selected != null) {
                clientSelector.getItems().stream()
                        .filter(client -> client.getId() == selected.getIdClient())
                        .findFirst().ifPresent(clientSelector::setValue);
                numberField.setText(selected.getAccountNumber());
                balanceField.setText(String.valueOf(selected.getBalance()));
            }
        });
        refresh();
    }

    @FXML
    private void createAccount() {
        try {
            if (!accountDao.insertAccount(readAccount())) {
                showMessage("No se pudo crear la cuenta.", Alert.AlertType.ERROR);
                return;
            }
            refresh();
            clearForm();
            showMessage("Cuenta creada correctamente.", Alert.AlertType.INFORMATION);
        } catch (IllegalArgumentException e) {
            showMessage(e.getMessage(), Alert.AlertType.ERROR);
        } catch (SQLException e) {
            showMessage("No se pudo crear la cuenta: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void updateAccount() {
        Account selected = accountsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showMessage("Selecciona una cuenta para actualizarla.", Alert.AlertType.ERROR);
            return;
        }
        try {
            Account updated = readAccount();
            updated.setId(selected.getId());
            if (!accountDao.updateAccount(updated)) {
                showMessage("No se pudo actualizar la cuenta.", Alert.AlertType.ERROR);
                return;
            }
            refresh();
            clearForm();
        } catch (IllegalArgumentException e) {
            showMessage(e.getMessage(), Alert.AlertType.ERROR);
        } catch (SQLException e) {
            showMessage("No se pudo actualizar la cuenta: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void deleteAccount() {
        Account selected = accountsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showMessage("Selecciona una cuenta para eliminarla.", Alert.AlertType.ERROR);
            return;
        }
        if (!confirm("Eliminar esta cuenta también elimina sus depósitos y transferencias.")) {
            return;
        }
        try {
            if (!accountDao.deleteAccount(selected.getId())) {
                showMessage("No se pudo eliminar la cuenta.", Alert.AlertType.ERROR);
                return;
            }
            refresh();
            clearForm();
        } catch (SQLException e) {
            showMessage("No se pudo eliminar la cuenta: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void clearForm() {
        accountsTable.getSelectionModel().clearSelection();
        clientSelector.setValue(null);
        numberField.clear();
        balanceField.clear();
    }

    private Account readAccount() {
        Client client = clientSelector.getValue();
        if (client == null) {
            throw new IllegalArgumentException("Selecciona el titular de la cuenta.");
        }
        String number = numberField.getText().trim();
        if (!number.matches("\\d{16}")) {
            throw new IllegalArgumentException("El número de cuenta debe contener exactamente 16 dígitos.");
        }
        final double balance;
        try {
            balance = Double.parseDouble(balanceField.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El saldo debe ser un número válido.");
        }
        if (!Double.isFinite(balance) || balance < 0) {
            throw new IllegalArgumentException("El saldo debe ser un número mayor o igual a cero.");
        }
        return new Account(client.getId(), number, balance);
    }

    private void refresh() {
        try {
            List<Account> accounts = accountDao.getAllAccounts();
            List<Client> clients = clientDao.getAllClients();
            accountsTable.setItems(FXCollections.observableArrayList(accounts));
            clientSelector.setItems(FXCollections.observableArrayList(clients));
        } catch (SQLException e) {
            showMessage("No se pudieron cargar las cuentas: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private boolean confirm(String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, message, ButtonType.YES, ButtonType.NO);
        alert.setHeaderText(null);
        return alert.showAndWait().orElse(ButtonType.NO) == ButtonType.YES;
    }

    private void showMessage(String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(type == Alert.AlertType.ERROR ? "Error" : "Cuentas");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
