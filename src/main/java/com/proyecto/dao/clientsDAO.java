package com.proyecto.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import java.util.ArrayList;
import java.util.List;

import com.proyecto.database.dbConnect;
import com.proyecto.models.Client;

public class clientsDAO {

    public boolean insertClient (Client cl){

        String query = "INSERT INTO CLIENTS (NAME, PASSWORD, PHONE, ACTIVE) VALUES (?,?,?,?)";

        try {

            Connection conn = dbConnect.connect();
            PreparedStatement ps = conn.prepareStatement(query);

            ps.setString(1, cl.getName());
            ps.setString(2, cl.getPassword());
            ps.setString(3, cl.getPhone());
            ps.setInt(4, cl.getActive());

            return ps.executeUpdate() > 0;

        }catch (SQLException e){
            System.out.println("FALLO AL INSERTAR CLIENTE");
            e.printStackTrace();
            return false;
        }
    }

    public List<Client> getAllClients(){
        List<Client> clients = new ArrayList<>();
        String query = "SELECT * FROM CLIENTS";

        try{

            Connection conn = dbConnect.connect();
            PreparedStatement ps = conn.prepareStatement(query);

            ResultSet rs = ps.executeQuery();

            while(rs.next()){
                Client cl = new Client(rs.getInt("ID_CLIENT"), rs.getString("NAME"), rs.getString("PASSWORD"), rs.getString("PHONE"), rs.getInt("ACTIVE"));
                clients.add(cl);
            }

        }catch(SQLException e) {
            System.out.println("FALLO LA CARGA DE CLIENTES");
            e.printStackTrace();
        }
        return clients;
    }

    public boolean updateClient(Client cl){
        String query = "UPDATE CLIENTS SET NAME = ?, PASSWORD = ?, PHONE = ?, ACTIVE = ? WHERE ID_CLIENT = ?";
        try {

            Connection conn = dbConnect.connect();
            PreparedStatement ps = conn.prepareStatement(query);

            ps.setString(1, cl.getName());
            ps.setString(2, cl.getPassword());
            ps.setString(3, cl.getPhone());
            ps.setInt(4, cl.getActive());
            ps.setInt(5, cl.getId());

            return ps.executeUpdate() > 0;

        }catch (SQLException e){
            System.out.println("FALLO AL ACTUALIZAR CLIENTE");
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteClient(int id){
        String query = "DELETE FROM CLIENTS WHERE ID_CLIENT = ?";
        try {

            Connection conn = dbConnect.connect();
            PreparedStatement ps = conn.prepareStatement(query);

            ps.setInt(1, id);

            return ps.executeUpdate() > 0;

        }catch (SQLException e){
            System.out.println("FALLO AL ELIMINAR CLIENTE");
            e.printStackTrace();
            return false;
        }
    }

}
