package com.proyecto.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.List;

import com.proyecto.database.dbConnect;
import com.proyecto.models.Client;

public class clientsDAO {

    // CREATE
    public boolean insertClient(Client cl) {
        String query = "INSERT INTO CLIENTS (NAME, PASSWORD, PHONE) VALUES (?,?,?)";

        try (Connection conn = dbConnect.connect();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, cl.getName());
            ps.setString(2, cl.getPassword());
            ps.setString(3, cl.getPhone());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("FALLO AL INSERTAR CLIENTE");
            e.printStackTrace();
            return false;
        }
    }

    // READ
    public List<Client> getAllClients() {
        List<Client> clients = new ArrayList<>();
        String query = "SELECT * FROM CLIENTS";

        try (Connection conn = dbConnect.connect();
             PreparedStatement ps = conn.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Client cl = new Client(
                    rs.getInt("ID_CLIENT"),
                    rs.getString("NAME"),
                    rs.getString("PASSWORD"),
                    rs.getString("PHONE")
                );
                clients.add(cl);
            }

        } catch (SQLException e) {
            System.out.println("FALLO LA CARGA DE CLIENTES");
            e.printStackTrace();
        }
        return clients;
    }

    // UPDATE
    public boolean updateClient(Client cl) {
        String query = "UPDATE CLIENTS SET NAME = ?, PASSWORD = ?, PHONE = ? WHERE ID_CLIENT = ?";

        try (Connection conn = dbConnect.connect();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, cl.getName());
            ps.setString(2, cl.getPassword());
            ps.setString(3, cl.getPhone());
            ps.setInt(4, cl.getId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("FALLO AL ACTUALIZAR CLIENTE");
            e.printStackTrace();
            return false;
        }
    }

    // DELETE
    public boolean deleteClient(int id) {
        String query = "DELETE FROM CLIENTS WHERE ID_CLIENT = ?";

        try (Connection conn = dbConnect.connect();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setInt(1, id);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("FALLO AL ELIMINAR CLIENTE");
            e.printStackTrace();
            return false;
        }
    }

    // LOGIN: busca un cliente por nombre (devuelve null si no existe)
    public Client getClientByName(String name) {
        String query = "SELECT * FROM CLIENTS WHERE NAME = ?";

        try (Connection conn = dbConnect.connect();
        PreparedStatement ps = conn.prepareStatement(query)) {

        ps.setString(1, name);

        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return new Client(
                    rs.getInt("ID_CLIENT"),
                    rs.getString("NAME"),
                    rs.getString("PASSWORD"),
                    rs.getString("PHONE")
                );
            }
        }

        } catch (SQLException e) {
        System.out.println("Fallo al buscar cliente");
        e.printStackTrace();
        }
        return null;
}

    // Revisa si el telefono ya esta registrado (PHONE es UNIQUE en la DB)
    public boolean phoneExists(String phone) {
        String query = "SELECT 1 FROM CLIENTS WHERE PHONE = ?";

        try (Connection conn = dbConnect.connect();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, phone);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }

        } catch (SQLException e) {
            System.out.println("FALLO AL VALIDAR TELEFONO");
            e.printStackTrace();
            return true; // ante la duda, no dejamos registrar
        }
    }
}
