package com.proyecto.dao;

import com.proyecto.database.dbConnect;
import com.proyecto.models.Admin;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class adminsDAO {

    public boolean insertAdmin(Admin admin) throws SQLException {
        String consumeCode = "UPDATE ADMINS_CODES SET USED = 1 WHERE ID_ADMIN_CODE = ? AND USED = 0";
        String insertAdmin = "INSERT INTO ADMINS (ID_ADMIN_CODE, NAME, PASSWORD, PHONE) VALUES (?, ?, ?, ?)";
        try (Connection connection = dbConnect.connect()) {
            connection.setAutoCommit(false);
            try (PreparedStatement consume = connection.prepareStatement(consumeCode);
                 PreparedStatement insert = connection.prepareStatement(insertAdmin)) {
                consume.setInt(1, admin.getIdAdminCode());
                if (consume.executeUpdate() != 1) {
                    throw new SQLException("El código seleccionado ya fue utilizado o no existe.");
                }
                insert.setInt(1, admin.getIdAdminCode());
                insert.setString(2, admin.getName());
                insert.setString(3, admin.getPassword());
                insert.setString(4, admin.getPhone());
                boolean inserted = insert.executeUpdate() == 1;
                connection.commit();
                return inserted;
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    public List<Admin> getAllAdmins() throws SQLException {
        List<Admin> admins = new ArrayList<>();
        String query = "SELECT ID_ADMIN, ID_ADMIN_CODE, NAME, PASSWORD, PHONE FROM ADMINS ORDER BY ID_ADMIN";
        try (Connection connection = dbConnect.connect();
             PreparedStatement statement = connection.prepareStatement(query);
             ResultSet results = statement.executeQuery()) {
            while (results.next()) {
                admins.add(new Admin(results.getInt("ID_ADMIN"), results.getInt("ID_ADMIN_CODE"),
                        results.getString("NAME"), results.getString("PASSWORD"), results.getString("PHONE")));
            }
        }
        return admins;
    }

    public boolean updateAdmin(Admin admin) throws SQLException {
        String query = "UPDATE ADMINS SET NAME = ?, PASSWORD = ?, PHONE = ? WHERE ID_ADMIN = ?";
        try (Connection connection = dbConnect.connect();
             PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, admin.getName());
            statement.setString(2, admin.getPassword());
            statement.setString(3, admin.getPhone());
            statement.setInt(4, admin.getId());
            return statement.executeUpdate() == 1;
        }
    }

    public boolean deleteAdmin(int id) throws SQLException {
        String query = "DELETE FROM ADMINS WHERE ID_ADMIN = ?";
        try (Connection connection = dbConnect.connect();
             PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setInt(1, id);
            return statement.executeUpdate() == 1;
        }
    }
}
