package com.proyecto.dao;

import com.proyecto.database.dbConnect;
import com.proyecto.models.ClientCode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class clients_codesDAO {

    public boolean insertClientCode(ClientCode code) throws SQLException {
        String query = "INSERT INTO CLIENTS_CODES (ID_CLIENT, CODE, USED) VALUES (?, ?, ?)";
        try (Connection connection = dbConnect.connect();
             PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setInt(1, code.getIdClient());
            statement.setString(2, code.getCode());
            statement.setInt(3, code.getUsed());
            return statement.executeUpdate() == 1;
        }
    }

    public List<ClientCode> getAllClientCodes() throws SQLException {
        List<ClientCode> codes = new ArrayList<>();
        String query = "SELECT ID_CLIENT_CODE, ID_CLIENT, CODE, USED FROM CLIENTS_CODES ORDER BY ID_CLIENT_CODE";
        try (Connection connection = dbConnect.connect();
             PreparedStatement statement = connection.prepareStatement(query);
             ResultSet results = statement.executeQuery()) {
            while (results.next()) {
                codes.add(new ClientCode(results.getInt("ID_CLIENT_CODE"), results.getInt("ID_CLIENT"),
                        results.getString("CODE"), results.getInt("USED")));
            }
        }
        return codes;
    }

    public boolean updateClientCode(ClientCode code) throws SQLException {
        String query = "UPDATE CLIENTS_CODES SET ID_CLIENT = ?, CODE = ? "
                + "WHERE ID_CLIENT_CODE = ? AND USED = 0";
        try (Connection connection = dbConnect.connect();
             PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setInt(1, code.getIdClient());
            statement.setString(2, code.getCode());
            statement.setInt(3, code.getId());
            return statement.executeUpdate() == 1;
        }
    }

    public boolean deleteClientCode(int id) throws SQLException {
        String query = "DELETE FROM CLIENTS_CODES WHERE ID_CLIENT_CODE = ? AND USED = 0";
        try (Connection connection = dbConnect.connect();
             PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setInt(1, id);
            return statement.executeUpdate() == 1;
        }
    }
}
