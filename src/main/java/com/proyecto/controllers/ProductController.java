package com.proyecto.controllers;

import com.proyecto.dao.productDAO;
import com.proyecto.models.Product;
import com.proyecto.dao.productDAO;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.TableView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.Alert;

public class ProductController {

    
    @FXML private TableView<Product> productsTable;
    @FXML private TableColumn<Product, Integer> colId;
    @FXML private TableColumn<Product, String> colName;
    @FXML private TableColumn<Product, Double> colPrice;
    @FXML private TableColumn<Product, Integer> colQuantity;

    @FXML
    private TextField txtName;

    @FXML
    private TextField txtPrice;

    @FXML
    private TextField txtQuantity;

    @FXML public void initialize(){
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colName.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colPrice.setCellValueFactory(new PropertyValueFactory<>("precio"));
        colQuantity.setCellValueFactory(new PropertyValueFactory<>("cantidad"));

        productsTable.getSelectionModel().selectedItemProperty().addListener((obs,last,selected)->{

            if(selected !=null){
                txtName.setText(selected.getName());
                txtPrice.setText(String.valueOf(selected.getPrice()));
                txtQuantity.setText(String.valueOf(selected.getQuantity()));
    

            }

        });

        
    }

    //cargar datos
    public void loadData(){
        productsTable.setItems(FXCollections.observableArrayList(dao.getAllProducts()));

    }

    public void validateFields(){
    //validar datos
    //validar que no exceden esos datos de 30
    //validar cantidades

    if(txtName.getText().isBlank() || txtPrice.getText().isBlank() || txtQuantity.getText().isBlank())
    {
        throw new IllegalArgumentException("Es necesario llenar todos los campos uwu");

    }

    if(txtName.getText().length() > 30 || txtName.getText().length() < 3 ){

                throw new IllegalArgumentException("Nombre inválido, mínimo 3 caracteres, máximo 30");

}

    Double price = Double.parseDouble(txtPrice.getText());
    int quantity = Integer.parseInt(txtQuantity.getText());

    if (price <= 0 || quantity <= 0){

        throw new IllegalArgumentException("El valor debe ser mayor a cero");
    }
}

    final private productDAO dao = new productDAO();

    public void showAlert(String msg){

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Importante!!!");
        alert.setHeaderText(null);
        alert.setContentText(null);
        alert.showAndWait();

    }

    public void create(){
        try {
            
            validateFields();
            Product prd = new Product(txtName.getText(), Double.parseDouble(txtPrice.getText()), Integer.parseInt(txtQuantity.getText()));
            if (!dao.insertProduct(prd)){
                showAlert("Algo salió mal al intentar crear un producto");
                return;
            }
        }
        catch(Exception e){
            e.printStackTrace();
            showAlert(e.getMessage());
        }
   

    }
    
    public boolean update(){
        return false;
    }
    
    public boolean delete(){
        return false;
        }
}

