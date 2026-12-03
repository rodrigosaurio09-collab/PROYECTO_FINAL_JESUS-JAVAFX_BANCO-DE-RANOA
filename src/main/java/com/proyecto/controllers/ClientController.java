package com.proyecto.controllers;

import java.io.IOException;
import java.util.List;

import com.proyecto.dao.accountsDAO;
import com.proyecto.dao.movementsDAO;
import com.proyecto.dao.operationsDAO;
import com.proyecto.models.Account;
import com.proyecto.models.Client;
import com.proyecto.models.Movement;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;


public class ClientController {

    @FXML private Label welcomeLabel;
    @FXML private Label accountNumberLabel;
    @FXML private Label balanceLabel;
    @FXML private TableView<Movement> movementsTable;
    @FXML private TableColumn<Movement, String> dateColumn;
    @FXML private TableColumn<Movement, String> typeColumn;
    @FXML private TableColumn<Movement, String> detailColumn;
    @FXML private TableColumn<Movement, String> amountColumn;
    @FXML private TextField amountField;
    @FXML private Label messageLabel;

    private Client client;
    private Account account;


    //ahora sí, este método se llama desde el LoginController para pasarle el objeto Client al abrir la vista del cliente
    public void setClient(Client client) {
        this.client = client;
        welcomeLabel.setText("Bienvenido, " + client.getName());
        refreshAccount();
    }

    //Vuelve a leer la cuenta de la DB y actualiza saldo y tabla y las transacciones, se llama después de un depósito o retiro
    private void refreshAccount() {
        account = new accountsDAO().getAccountByClientId(client.getId());

        if (account != null) {
            accountNumberLabel.setText("Cuenta: " + account.getAccountNumber());
            balanceLabel.setText(String.format("Saldo: $%.2f", account.getBalance()));
            loadMovements();
        } else {
            accountNumberLabel.setText("Sin cuenta asociada");
            balanceLabel.setText("");
        }
    }
    @FXML
    private void handleLogout() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/pages/Login.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) welcomeLabel.getScene().getWindow();
            Scene scene = new Scene(root, 700, 650);
            scene.getStylesheets().add(getClass().getResource("/CSS/styles.css").toExternalForm());
            stage.setScene(scene);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML //Inicializar tabla de movimientos
    private void initialize() {
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("date"));
        typeColumn.setCellValueFactory(new PropertyValueFactory<>("type"));
        detailColumn.setCellValueFactory(new PropertyValueFactory<>("detail"));
        amountColumn.setCellValueFactory(new PropertyValueFactory<>("amountText"));

        movementsTable.setPlaceholder(new Label("Sin movimientos"));
    }

    private void loadMovements() {
    if (account == null) {
        return;
    }

    
    List<Movement> list = new movementsDAO().getMovementsByAccount(account.getId());
    movementsTable.setItems(FXCollections.observableArrayList(list));
}

@FXML
    private void handleDeposit() {
        if (account == null) {
            showMessage("No tienes una cuenta asociada", true);
            return;
        }

        String text = amountField.getText().trim();

        // número positivo con máximo 2 decimales
        if (!text.matches("^\\d+(\\.\\d{1,2})?$")) { // Validación de monto con máximo 2 decimales, gracias claude.
            
            showMessage("Escribe un monto válido (ej. 250 o 250.50)", true);
            return;
        }

        double amount = Double.parseDouble(text);
        if (amount <= 0) {
            showMessage("El monto debe ser mayor a 0", true);
            return;
        }

        boolean ok = new operationsDAO().deposit(client.getId(), account.getId(), amount);

        if (ok) {
            amountField.clear();
            refreshAccount();
            showMessage("Depósito realizado", false);
        } else {
            showMessage("No se pudo realizar el depósito", true);
        }
    }

    private void showMessage(String text, boolean isError) {
        messageLabel.getStyleClass().removeAll("error-label", "success-label");
        messageLabel.getStyleClass().add(isError ? "error-label" : "success-label");
        messageLabel.setText(text);
    }
}