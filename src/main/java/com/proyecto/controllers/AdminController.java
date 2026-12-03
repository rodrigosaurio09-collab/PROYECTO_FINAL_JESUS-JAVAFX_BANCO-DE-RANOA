package com.proyecto.controllers;

import java.io.IOException;
import java.util.List;

import com.proyecto.dao.accountsDAO;
import com.proyecto.dao.clientsDAO;
import com.proyecto.models.Account;
import com.proyecto.models.Admin;
import com.proyecto.models.Client;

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

public class AdminController {

    @FXML private Label welcomeLabel;
    @FXML private ListView<Client> clientsListView;
    @FXML private TextField accountNumberField;
    @FXML private Label messageLabel;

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

        // Reemplaza deleteClient por el  client dao que esta 
        boolean deleted = new clientsDAO().deleteClient(selected.getId());
        if (deleted) {
            refreshClients();
            showMessage("este cliente ha sido elimindado ^^", false);
        } else {
            showMessage("No podemos eliminar esta cuenta por el momento", true);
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
}
