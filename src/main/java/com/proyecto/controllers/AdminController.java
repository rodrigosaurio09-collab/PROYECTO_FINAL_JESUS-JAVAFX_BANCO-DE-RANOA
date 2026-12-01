package com.proyecto.controllers;

import com.proyecto.dao.admins_codesDAO;
import com.proyecto.dao.adminsDAO;
import com.proyecto.models.Admin;
import com.proyecto.models.AdminCode;
import java.sql.SQLException;
import java.util.List;
import java.util.stream.Collectors;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

public class AdminController {

    @FXML private TableView<Admin> adminsTable;
    @FXML private TableColumn<Admin, Integer> adminIdColumn;
    @FXML private TableColumn<Admin, Integer> adminCodeIdColumn;
    @FXML private TableColumn<Admin, String> adminNameColumn;
    @FXML private TableColumn<Admin, String> adminPhoneColumn;
    @FXML private TableView<AdminCode> codesTable;
    @FXML private TableColumn<AdminCode, Integer> codeIdColumn;
    @FXML private TableColumn<AdminCode, String> codeColumn;
    @FXML private TableColumn<AdminCode, Integer> codeUsedColumn;
    @FXML private TextField nameField;
    @FXML private TextField passwordField;
    @FXML private TextField phoneField;
    @FXML private ComboBox<AdminCode> codeSelector;

    private final adminsDAO adminDao = new adminsDAO();
    private final admins_codesDAO codeDao = new admins_codesDAO();

    @FXML
    private void initialize() {
        adminIdColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        adminCodeIdColumn.setCellValueFactory(new PropertyValueFactory<>("idAdminCode"));
        adminNameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        adminPhoneColumn.setCellValueFactory(new PropertyValueFactory<>("phone"));
        codeIdColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        codeColumn.setCellValueFactory(new PropertyValueFactory<>("code"));
        codeUsedColumn.setCellValueFactory(new PropertyValueFactory<>("used"));
        adminsTable.getSelectionModel().selectedItemProperty().addListener((obs, previous, selected) -> {
            if (selected != null) {
                nameField.setText(selected.getName());
                passwordField.setText(selected.getPassword());
                phoneField.setText(selected.getPhone());
                codeSelector.setDisable(true);
                codeSelector.setValue(null);
            }
        });
        refresh();
    }

    @FXML
    private void createAdmin() {
        AdminCode selectedCode = codeSelector.getValue();
        if (selectedCode == null || selectedCode.getUsed() != 0) {
            showMessage("Selecciona un código de administrador disponible.", Alert.AlertType.ERROR);
            return;
        }
        try {
            Admin admin = readAdmin();
            admin.setIdAdminCode(selectedCode.getId());
            if (!adminDao.insertAdmin(admin)) {
                showMessage("No se pudo crear el administrador.", Alert.AlertType.ERROR);
                return;
            }
            refresh();
            clearAdminForm();
            showMessage("Administrador creado correctamente.", Alert.AlertType.INFORMATION);
        } catch (IllegalArgumentException e) {
            showMessage(e.getMessage(), Alert.AlertType.ERROR);
        } catch (SQLException e) {
            showMessage("No se pudo crear el administrador: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void updateAdmin() {
        Admin selected = adminsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showMessage("Selecciona un administrador para actualizarlo.", Alert.AlertType.ERROR);
            return;
        }
        try {
            Admin updated = readAdmin();
            updated.setId(selected.getId());
            updated.setIdAdminCode(selected.getIdAdminCode());
            if (!adminDao.updateAdmin(updated)) {
                showMessage("No se pudo actualizar el administrador.", Alert.AlertType.ERROR);
                return;
            }
            refresh();
            clearAdminForm();
            showMessage("Administrador actualizado correctamente.", Alert.AlertType.INFORMATION);
        } catch (IllegalArgumentException e) {
            showMessage(e.getMessage(), Alert.AlertType.ERROR);
        } catch (SQLException e) {
            showMessage("No se pudo actualizar el administrador: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void deleteAdmin() {
        Admin selected = adminsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showMessage("Selecciona un administrador para eliminarlo.", Alert.AlertType.ERROR);
            return;
        }
        if (!confirm("¿Eliminar el administrador seleccionado? El código asociado seguirá marcado como utilizado.")) {
            return;
        }
        try {
            if (!adminDao.deleteAdmin(selected.getId())) {
                showMessage("No se pudo eliminar el administrador.", Alert.AlertType.ERROR);
                return;
            }
            refresh();
            clearAdminForm();
        } catch (SQLException e) {
            showMessage("No se pudo eliminar el administrador: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void clearAdminForm() {
        adminsTable.getSelectionModel().clearSelection();
        nameField.clear();
        passwordField.clear();
        phoneField.clear();
        codeSelector.setValue(null);
        codeSelector.setDisable(false);
    }

    private Admin readAdmin() {
        String name = nameField.getText().trim();
        String password = passwordField.getText();
        String phone = phoneField.getText().trim();
        if (name.length() < 3 || name.length() > 20) {
            throw new IllegalArgumentException("El nombre debe tener entre 3 y 20 caracteres.");
        }
        if (password.isBlank() || password.length() > 20) {
            throw new IllegalArgumentException("La contraseña es obligatoria y debe tener máximo 20 caracteres.");
        }
        if (!phone.matches("\\d{10}")) {
            throw new IllegalArgumentException("El teléfono debe contener exactamente 10 dígitos.");
        }
        return new Admin(0, name, password, phone);
    }

    private void refresh() {
        try {
            List<Admin> admins = adminDao.getAllAdmins();
            List<AdminCode> codes = codeDao.getAllAdminCodes();
            adminsTable.setItems(FXCollections.observableArrayList(admins));
            codesTable.setItems(FXCollections.observableArrayList(codes));
            codeSelector.setItems(FXCollections.observableArrayList(
                    codes.stream().filter(code -> code.getUsed() == 0).collect(Collectors.toList())));
        } catch (SQLException e) {
            showMessage("No se pudieron cargar los administradores: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private boolean confirm(String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, message, ButtonType.YES, ButtonType.NO);
        alert.setHeaderText(null);
        return alert.showAndWait().orElse(ButtonType.NO) == ButtonType.YES;
    }

    private void showMessage(String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(type == Alert.AlertType.ERROR ? "Error" : "Administradores");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
