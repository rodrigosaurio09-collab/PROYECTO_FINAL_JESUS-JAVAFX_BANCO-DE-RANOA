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

import java.util.List;

import com.proyecto.dao.movementsDAO;
import com.proyecto.models.Movement;

import javafx.collections.FXCollections;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

public class ClientController {

    @FXML private Label welcomeLabel;
    @FXML private Label accountNumberLabel;
    @FXML private Label balanceLabel;
    @FXML private TableView<Movement> movementsTable;
    @FXML private TableColumn<Movement, String> dateColumn;
    @FXML private TableColumn<Movement, String> typeColumn;
    @FXML private TableColumn<Movement, String> detailColumn;
    @FXML private TableColumn<Movement, String> amountColumn;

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
}