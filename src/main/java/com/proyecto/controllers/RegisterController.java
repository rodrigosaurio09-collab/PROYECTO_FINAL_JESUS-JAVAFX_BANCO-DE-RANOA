package com.proyecto.controllers;

import com.proyecto.SceneUtil;
import com.proyecto.dao.admins_codesDAO;
import com.proyecto.dao.adminsDAO;
import com.proyecto.dao.clientsDAO;
import com.proyecto.dao.operationsDAO;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class RegisterController {

    @FXML private TextField nameField;
    @FXML private TextField phoneField;
    @FXML private TextField passwordField;
    @FXML private TextField confirmField;
    @FXML private TextField codeField;
    @FXML private Label messageLabel;

    @FXML
    private void handleRegister() {
        messageLabel.setText("");

        String name = nameField.getText().trim().toLowerCase();
        String phone = phoneField.getText().trim();
        String password = passwordField.getText();
        String confirm = confirmField.getText();
        String code = codeField.getText().trim();

        // 1) Validar formato (reglas de tu prototipo)
        if (!name.matches("^[a-z]{4,20}$")) {
            messageLabel.setText("El usuario debe tener de 4 a 20 letras minúsculas, sin espacios ni números");
            return;
        }

        if (!phone.matches("^\\d{10}$")) {
            messageLabel.setText("El teléfono debe tener 10 dígitos");
            return;
        }

        String regexPwd = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@#$%&*!?_.-]).{8,20}$";
        if (!password.matches(regexPwd)) {
            messageLabel.setText("La contraseña no cumple los requisitos");
            return;
        }

        if (!password.equals(confirm)) {
            messageLabel.setText("Las contraseñas no coinciden");
            return;
        }

        // 2) El nombre no puede existir ni como cliente ni como admin
        if (new clientsDAO().getClientByName(name) != null
                || new adminsDAO().getAdminByName(name) != null) {
            messageLabel.setText("Ese usuario ya existe");
            return;
        }

        // 2.5) El teléfono tampoco se puede repetir (ni entre clientes ni entre admins)
        if (new clientsDAO().phoneExists(phone) || new adminsDAO().phoneExists(phone)) {
            messageLabel.setText("Ese teléfono ya está registrado");
            return;
        }

        // 3) ¿Admin o cliente?
        boolean ok;

        if (code.isEmpty()) {
            ok = new operationsDAO().registerClient(name, password, phone);
        } else {
            int idCode = new admins_codesDAO().getIdByCode(code);

            if (idCode == -1) {
                messageLabel.setText("Código de administrador incorrecto o ya utilizado");
                return;   // NO se registra como cliente
            }
            ok = new operationsDAO().registerAdmin(idCode, name, password, phone);
        }

        if (ok) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Registro exitoso");
            alert.setContentText("Cuenta creada. Ya puedes iniciar sesión.");
            alert.showAndWait();
            handleBack();
        } else {
            messageLabel.setText("No se pudo crear la cuenta");
        }
    }

    @FXML
    private void handleBack() {
        SceneUtil.switchTo(nameField, "/pages/Login.fxml", 550, 1000);
    }
}