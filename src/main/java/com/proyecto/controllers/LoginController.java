package com.proyecto.controllers;

import com.proyecto.dao.adminsDAO;
import com.proyecto.dao.clientsDAO;
import com.proyecto.models.Admin;
import com.proyecto.models.Client;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    @FXML
    private void handleLogin() {
        String name = usernameField.getText().trim();
        String password = passwordField.getText();

        if (name.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Escribe tu usuario y contraseña");
            return;
        }

        //es cliente?
        Client client = new clientsDAO().getClientByName(name);
        if (client != null && client.getPassword().equals(password)) {
            errorLabel.setText("");
            System.out.println("Login CLIENTE: " + client.getName());//SOUT Temporal pa calar que jala el login
            return;
        }

        //es admin?
        Admin admin = new adminsDAO().getAdminByName(name);
        if (admin != null && admin.getPassword().equals(password)) {
            errorLabel.setText("");
            System.out.println("Login ADMIN: " + admin.getName());  //SOUT Temporal pa calar que jala el login
            return;
        }

        //mismo mensaje si falla el usuario o la contraseña
        errorLabel.setText("Usuario o contraseña incorrectos");
    }

}