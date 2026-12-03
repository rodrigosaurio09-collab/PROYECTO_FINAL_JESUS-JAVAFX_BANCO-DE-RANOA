
package com.proyecto;

import java.io.IOException;

import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class SceneUtil {

    // Cambia la pantalla de la ventana donde está "anyNode"
    public static void switchTo(Node anyNode, String fxmlPath, double width, double height) {
        try {
            FXMLLoader loader = new FXMLLoader(SceneUtil.class.getResource(fxmlPath));
            Parent root = loader.load();

            Stage stage = (Stage) anyNode.getScene().getWindow();
            Scene scene = new Scene(root, width, height);
            scene.getStylesheets().add(SceneUtil.class.getResource("/CSS/styles.css").toExternalForm());
            stage.setScene(scene);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}