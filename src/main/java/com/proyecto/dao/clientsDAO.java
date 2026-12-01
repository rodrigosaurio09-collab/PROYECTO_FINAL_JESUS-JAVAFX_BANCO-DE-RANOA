package com.proyecto.dao;

import com.proyecto.database.dbConnect;
import com.proyecto.models.Client;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class clientsDAO {

    public boolean insertClient(Client client) throws SQLException {
        String query = "INSERT INTO CLIENTS (NAME, PASSWORD, PHONE) VALUES (?, ?, ?)";
        try (Connection connection = dbConnect.connect();
             PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, client.getName());
            statement.setString(2, client.getPassword());
            statement.setString(3, client.getPhone());
            return statement.executeUpdate() == 1;
        }
    }

    public List<Client> getAllClients() throws SQLException {
        List<Client> clients = new ArrayList<>();
        String query = "SELECT ID_CLIENT, NAME, PASSWORD, PHONE FROM CLIENTS ORDER BY ID_CLIENT";
        try (Connection connection = dbConnect.connect();
             PreparedStatement statement = connection.prepareStatement(query);
             ResultSet results = statement.executeQuery()) {
            while (results.next()) {
                clients.add(new Client(results.getInt("ID_CLIENT"), results.getString("NAME"),
                        results.getString("PASSWORD"), results.getString("PHONE")));
            }
        }
        return clients;
    }

    public boolean updateClient(Client client) throws SQLException {
        String query = "UPDATE CLIENTS SET NAME = ?, PASSWORD = ?, PHONE = ? WHERE ID_CLIENT = ?";
        try (Connection connection = dbConnect.connect();
             PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, client.getName());
            statement.setString(2, client.getPassword());
            statement.setString(3, client.getPhone());
            statement.setInt(4, client.getId());
            return statement.executeUpdate() == 1;
        }
    }

    public boolean deleteClient(int id) throws SQLException {
        String query = "DELETE FROM CLIENTS WHERE ID_CLIENT = ?";
        try (Connection connection = dbConnect.connect();
             PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setInt(1, id);
            return statement.executeUpdate() == 1;
        }
    }
}
