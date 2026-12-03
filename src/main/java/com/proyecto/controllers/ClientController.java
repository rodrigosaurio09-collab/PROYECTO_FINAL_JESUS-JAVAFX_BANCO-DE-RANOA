package com.proyecto.controllers;

import java.io.IOException;

import com.proyecto.dao.accountsDAO;
import com.proyecto.models.Account;
import com.proyecto.models.Client;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class ClientController {

    @FXML private Label welcomeLabel;
    @FXML private Label accountNumberLabel;
    @FXML private Label balanceLabel;

    private Client client;
    private Account account;


    //le llama el LoginController justo después de cargar esta pantalla
    public void setClient(Client client) {


        this.client = client;
        this.account = new accountsDAO().getAccountByClientId(client.getId());

        welcomeLabel.setText("Bienvenido, " + client.getName());

        if (account != null) {


            accountNumberLabel.setText("Cuenta: " + account.getAccountNumber());
            balanceLabel.setText(String.format("Saldo: $%.2f", account.getBalance()));
            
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
            Scene scene = new Scene(root, 400, 350);
            scene.getStylesheets().add(getClass().getResource("/CSS/styles.css").toExternalForm());
            stage.setScene(scene);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}