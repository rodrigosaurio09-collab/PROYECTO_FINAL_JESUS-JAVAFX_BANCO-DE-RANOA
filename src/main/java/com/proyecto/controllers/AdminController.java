package com.proyecto.controllers;

import java.io.IOException;
import java.util.List;

import com.proyecto.dao.accountsDAO;
import com.proyecto.dao.clientsDAO;
import com.proyecto.models.Account;
import com.proyecto.models.Admin;
import com.proyecto.models.Client;
import com.proyecto.dao.movementsDAO;
import com.proyecto.models.Movement;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;



public class AdminController {

    @FXML private Label welcomeLabel;
    @FXML private ListView<Client> clientsListView;
    @FXML private TextField accountNumberField;
    @FXML private Label messageLabel;
    @FXML private Label historyLabel;
    @FXML private TableView<Movement> movementsTable;
    @FXML private TableColumn<Movement, String> dateColumn;
    @FXML private TableColumn<Movement, String> typeColumn;
    @FXML private TableColumn<Movement, String> detailColumn;
    @FXML private TableColumn<Movement, String> amountColumn;

    private Admin admin;

    public void setAdmin(Admin admin) {
        this.admin = admin;
        if (admin != null && welcomeLabel != null) {
            welcomeLabel.setText("ADMIN: " + admin.getName().toUpperCase());
        }
        refreshClients();
    }

    @FXML
    private void initialize() {
        clientsListView.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(Client client, boolean empty) {
                super.updateItem(client, empty);
                if (empty || client == null) {
                    setText(null);
                } else {
                    //ajustamos los clientes 
                    setText(client.getName());
                }
            }
        });
        clientsListView.setPlaceholder(new Label("Sin clientes registrados"));
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("date"));
        typeColumn.setCellValueFactory(new PropertyValueFactory<>("type"));
        detailColumn.setCellValueFactory(new PropertyValueFactory<>("detail"));
        amountColumn.setCellValueFactory(new PropertyValueFactory<>("amountText"));
        movementsTable.setPlaceholder(new Label("Selecciona un cliente"));

        // Cada vez que el admin selecciona un cliente, se carga su historial
        clientsListView.getSelectionModel().selectedItemProperty()
    .addListener((obs, oldClient, newClient) -> loadHistory(newClient));
    }

    private void refreshClients() {
        // Reemplaza el get por el qget del dao 
        List<Client> clients = new clientsDAO().getAllClients();
        clientsListView.setItems(FXCollections.observableArrayList(clients));
    }

    @FXML
    //checa el balance de una cuenta ya existente  y si no existe nos dara un mensaje donde no hay una cuenta con este nuemro 
    private void handleCheckBalance() {
        String accNumber = accountNumberField.getText().trim();
        if (accNumber.isEmpty()) {
            showMessage("Escribe un número de cuenta", true);
            return;
        }

        Account account = new accountsDAO().getAccountByNumber(accNumber);
        if (account == null) {
            showMessage("La cuenta no existe", true);
            return;
        }

        showMessage(String.format("Saldo de %s: $%.2f", account.getAccountNumber(), account.getBalance()), false);
    }

    @FXML
    //elemina el cliente al momento de querer eliminarlo  
    private void handleDeleteClient() {
        Client selected = clientsListView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showMessage("Selecciona un cliente de la lista", true);
            return;
        }   
    
        Account account = new accountsDAO().getAccountByClientId(selected.getId());
        if (account != null && account.getBalance() != 0) {
            showMessage("Solo se puede eliminar una cuenta con saldo en 0", true);
            return;
        }   
    
        boolean deleted = new clientsDAO().deleteClient(selected.getId());
        if (deleted) {
            refreshClients();
            loadHistory(null);
            showMessage("Cliente eliminado", false);
        } else {
            showMessage("No se pudo eliminar al cliente", true);
        }
    }

    @FXML
    
    private void handleLogout() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/pages/Login.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) welcomeLabel.getScene().getWindow();
            Scene scene = new Scene(root, 550, 1000);
            scene.getStylesheets().add(getClass().getResource("/CSS/styles.css").toExternalForm());
            stage.setScene(scene);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void showMessage(String text, boolean isError) {
        messageLabel.getStyleClass().removeAll("error-label", "success-label");
        messageLabel.getStyleClass().add(isError ? "error-label" : "success-label");
        messageLabel.setText(text);
    }
    private void loadHistory(Client client) {
    movementsTable.getItems().clear();

    if (client == null) {
        historyLabel.setText("Historial");
        return;
    }

    Account account = new accountsDAO().getAccountByClientId(client.getId());

    if (account == null) {
        historyLabel.setText("Historial de " + client.getName() + " (sin cuenta)");
        return;
    }

    historyLabel.setText(String.format("Historial de %s (saldo: $%.2f)",
            client.getName(), account.getBalance()));

    movementsTable.setItems(FXCollections.observableArrayList(
            new movementsDAO().getMovementsByAccount(account.getId())));
}
}
