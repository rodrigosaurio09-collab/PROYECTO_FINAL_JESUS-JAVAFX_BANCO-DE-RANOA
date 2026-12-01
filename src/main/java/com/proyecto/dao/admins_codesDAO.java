package com.proyecto.dao;

import com.proyecto.database.dbConnect;
import com.proyecto.models.AdminCode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class admins_codesDAO {

    public List<AdminCode> getAllAdminCodes() throws SQLException {
        List<AdminCode> codes = new ArrayList<>();
        String query = "SELECT ID_ADMIN_CODE, CODE, USED FROM ADMINS_CODES ORDER BY ID_ADMIN_CODE";
        try (Connection connection = dbConnect.connect();
             PreparedStatement statement = connection.prepareStatement(query);
             ResultSet results = statement.executeQuery()) {
            while (results.next()) {
                codes.add(new AdminCode(results.getInt("ID_ADMIN_CODE"),
                        results.getString("CODE"), results.getInt("USED")));
            }
        }
        return codes;
    }
}
