package com.proyecto.controllers;

import com.proyecto.dao.clients_codesDAO;
import com.proyecto.dao.clientsDAO;
import com.proyecto.models.Client;
import com.proyecto.models.ClientCode;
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

public class ClientController {

    @FXML private TableView<Client> clientsTable;
    @FXML private TableColumn<Client, Integer> clientIdColumn;
    @FXML private TableColumn<Client, String> clientNameColumn;
    @FXML private TableColumn<Client, String> clientPhoneColumn;
    @FXML private TextField clientNameField;
    @FXML private TextField clientPasswordField;
    @FXML private TextField clientPhoneField;
    @FXML private TableView<ClientCode> codesTable;
    @FXML private TableColumn<ClientCode, Integer> codeIdColumn;
    @FXML private TableColumn<ClientCode, Integer> codeClientIdColumn;
    @FXML private TableColumn<ClientCode, String> codeValueColumn;
    @FXML private TableColumn<ClientCode, Integer> codeUsedColumn;
    @FXML private ComboBox<Client> codeClientSelector;
    @FXML private TextField codeValueField;

    private final clientsDAO clientDao = new clientsDAO();
    private final clients_codesDAO codeDao = new clients_codesDAO();

    @FXML
    private void initialize() {
        clientIdColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        clientNameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        clientPhoneColumn.setCellValueFactory(new PropertyValueFactory<>("phone"));
        codeIdColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        codeClientIdColumn.setCellValueFactory(new PropertyValueFactory<>("idClient"));
        codeValueColumn.setCellValueFactory(new PropertyValueFactory<>("code"));
        codeUsedColumn.setCellValueFactory(new PropertyValueFactory<>("used"));
        clientsTable.getSelectionModel().selectedItemProperty().addListener((obs, previous, selected) -> {
            if (selected != null) {
                clientNameField.setText(selected.getName());
                clientPasswordField.setText(selected.getPassword());
                clientPhoneField.setText(selected.getPhone());
            }
        });
        codesTable.getSelectionModel().selectedItemProperty().addListener((obs, previous, selected) -> {
            if (selected != null) {
                codeValueField.setText(selected.getCode());
                codeClientSelector.getItems().stream()
                        .filter(client -> client.getId() == selected.getIdClient())
                        .findFirst().ifPresent(codeClientSelector::setValue);
            }
        });
        refresh();
    }

    @FXML
    private void createClient() {
        try {
            if (!clientDao.insertClient(readClient())) {
                showMessage("No se pudo crear el cliente.", Alert.AlertType.ERROR);
                return;
            }
            refresh();
            clearClientForm();
            showMessage("Cliente creado correctamente.", Alert.AlertType.INFORMATION);
        } catch (IllegalArgumentException e) {
            showMessage(e.getMessage(), Alert.AlertType.ERROR);
        } catch (SQLException e) {
            showMessage("No se pudo crear el cliente: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void updateClient() {
        Client selected = clientsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showMessage("Selecciona un cliente para actualizarlo.", Alert.AlertType.ERROR);
            return;
        }
        try {
            Client updated = readClient();
            updated.setId(selected.getId());
            if (!clientDao.updateClient(updated)) {
                showMessage("No se pudo actualizar el cliente.", Alert.AlertType.ERROR);
                return;
            }
            refresh();
            clearClientForm();
        } catch (IllegalArgumentException e) {
            showMessage(e.getMessage(), Alert.AlertType.ERROR);
        } catch (SQLException e) {
            showMessage("No se pudo actualizar el cliente: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void deleteClient() {
        Client selected = clientsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showMessage("Selecciona un cliente para eliminarlo.", Alert.AlertType.ERROR);
            return;
        }
        if (!confirm("Eliminar el cliente también elimina su cuenta, códigos e historial asociados.")) {
            return;
        }
        try {
            if (!clientDao.deleteClient(selected.getId())) {
                showMessage("No se pudo eliminar el cliente.", Alert.AlertType.ERROR);
                return;
            }
            refresh();
            clearClientForm();
            clearCodeForm();
        } catch (SQLException e) {
            showMessage("No se pudo eliminar el cliente: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void clearClientForm() {
        clientsTable.getSelectionModel().clearSelection();
        clientNameField.clear();
        clientPasswordField.clear();
        clientPhoneField.clear();
    }

    @FXML
    private void createClientCode() {
        Client selectedClient = codeClientSelector.getValue();
        if (selectedClient == null) {
            showMessage("Selecciona el cliente al que pertenece el código.", Alert.AlertType.ERROR);
            return;
        }
        try {
            ClientCode code = readClientCode(selectedClient);
            if (!codeDao.insertClientCode(code)) {
                showMessage("No se pudo crear el código.", Alert.AlertType.ERROR);
                return;
            }
            refresh();
            clearCodeForm();
            showMessage("Código de cliente creado correctamente.", Alert.AlertType.INFORMATION);
        } catch (IllegalArgumentException e) {
            showMessage(e.getMessage(), Alert.AlertType.ERROR);
        } catch (SQLException e) {
            showMessage("No se pudo crear el código: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void updateClientCode() {
        ClientCode selected = codesTable.getSelectionModel().getSelectedItem();
        Client selectedClient = codeClientSelector.getValue();
        if (selected == null || selectedClient == null) {
            showMessage("Selecciona un código y su cliente para actualizarlo.", Alert.AlertType.ERROR);
            return;
        }
        if (selected.getUsed() != 0) {
            showMessage("Un código utilizado no se puede modificar.", Alert.AlertType.ERROR);
            return;
        }
        try {
            ClientCode updated = readClientCode(selectedClient);
            updated.setId(selected.getId());
            if (!codeDao.updateClientCode(updated)) {
                showMessage("No se pudo actualizar el código.", Alert.AlertType.ERROR);
                return;
            }
            refresh();
            clearCodeForm();
        } catch (IllegalArgumentException e) {
            showMessage(e.getMessage(), Alert.AlertType.ERROR);
        } catch (SQLException e) {
            showMessage("No se pudo actualizar el código: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void deleteClientCode() {
        ClientCode selected = codesTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showMessage("Selecciona un código para eliminarlo.", Alert.AlertType.ERROR);
            return;
        }
        if (selected.getUsed() != 0) {
            showMessage("Un código utilizado no se puede eliminar.", Alert.AlertType.ERROR);
            return;
        }
        try {
            if (!codeDao.deleteClientCode(selected.getId())) {
                showMessage("No se pudo eliminar el código.", Alert.AlertType.ERROR);
                return;
            }
            refresh();
            clearCodeForm();
        } catch (SQLException e) {
            showMessage("No se pudo eliminar el código: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void clearCodeForm() {
        codesTable.getSelectionModel().clearSelection();
        codeClientSelector.setValue(null);
        codeValueField.clear();
    }

    private Client readClient() {
        String name = clientNameField.getText().trim();
        String password = clientPasswordField.getText();
        String phone = clientPhoneField.getText().trim();
        if (name.length() < 3 || name.length() > 20) {
            throw new IllegalArgumentException("El nombre debe tener entre 3 y 20 caracteres.");
        }
        if (password.isBlank() || password.length() > 20) {
            throw new IllegalArgumentException("La contraseña es obligatoria y debe tener máximo 20 caracteres.");
        }
        if (!phone.matches("\\d{10}")) {
            throw new IllegalArgumentException("El teléfono debe contener exactamente 10 dígitos.");
        }
        return new Client(name, password, phone);
    }

    private ClientCode readClientCode(Client client) {
        String code = codeValueField.getText().trim();
        if (code.isEmpty() || code.length() > 10) {
            throw new IllegalArgumentException("El código debe tener entre 1 y 10 caracteres.");
        }
        return new ClientCode(client.getId(), code, 0);
    }

    private void refresh() {
        try {
            List<Client> clients = clientDao.getAllClients();
            List<ClientCode> codes = codeDao.getAllClientCodes();
            clientsTable.setItems(FXCollections.observableArrayList(clients));
            codesTable.setItems(FXCollections.observableArrayList(codes));
            codeClientSelector.setItems(FXCollections.observableArrayList(clients));
        } catch (SQLException e) {
            showMessage("No se pudieron cargar clientes y códigos: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private boolean confirm(String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, message, ButtonType.YES, ButtonType.NO);
        alert.setHeaderText(null);
        return alert.showAndWait().orElse(ButtonType.NO) == ButtonType.YES;
    }

    private void showMessage(String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(type == Alert.AlertType.ERROR ? "Error" : "Clientes");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
