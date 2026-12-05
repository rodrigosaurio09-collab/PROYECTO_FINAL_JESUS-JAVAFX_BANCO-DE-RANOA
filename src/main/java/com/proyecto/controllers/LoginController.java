package com.proyecto.controllers;

import com.proyecto.dao.adminsDAO;
import com.proyecto.dao.clientsDAO;
import com.proyecto.models.Admin;
import com.proyecto.models.Client;
import com.proyecto.SceneUtil;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.io.IOException;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private TextField passwordField;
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
//            System.out.println("Login CLIENTE: " + client.getName());//SOUT Temporal pa calar que jala el login

              openClientView(client);
            return;
        }

        //es admin?
        Admin admin = new adminsDAO().getAdminByName(name);
        if (admin != null && admin.getPassword().equals(password)) {
            errorLabel.setText("");
//            System.out.println("Login ADMIN: " + admin.getName());  //SOUT Temporal pa calar que jala el login

            openAdminView(admin);
            return;
        }

        //mismo mensaje si falla el usuario o la contraseña
        errorLabel.setText("Usuario o contraseña incorrectos");
 
        
    }
            //abre la pantalla del cliente y le pasa el objeto Client
    private void openClientView(Client client) {
            try {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/pages/ClientView.fxml"));
                    Parent root = loader.load();

                    ClientController controller = loader.getController();
                    controller.setClient(client); //llama los datos del cliente y los muestra en la pantalla antes de abrirla

                    Stage stage = (Stage) usernameField.getScene().getWindow();
                    Scene scene = new Scene(root, 550, 1000);
                    scene.getStylesheets().add(getClass().getResource("/CSS/styles.css").toExternalForm());
                    stage.setScene(scene); // Cambia la escena actual a la vista del cliente con los datos ya cargados
                    stage.sizeToScene(); //

            } catch (IOException e) {

                e.printStackTrace();

            errorLabel.setText("La aplicación falló con exito xdxdxd (Error al abrir la pantalla del cliente)");
    }
}

    private void openAdminView(Admin admin) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/pages/AdminView.fxml"));
            Parent root = loader.load();

            AdminController controller = loader.getController();
            controller.setAdmin(admin);

            Stage stage = (Stage) usernameField.getScene().getWindow();
            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/CSS/styles.css").toExternalForm());
            stage.setScene(scene);
            stage.sizeToScene();
            stage.centerOnScreen();

        } catch (IOException e) {
            e.printStackTrace();
            errorLabel.setText("No se pudo abrir la pantalla del admin");
        }
    }

    @FXML
    private void goToRegister() {
        SceneUtil.switchTo(usernameField, "/pages/Register.fxml", 550, 1000);
}
}