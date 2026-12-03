package com.proyecto.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.List;

import com.proyecto.database.dbConnect;
import com.proyecto.models.AdminCode;

public class admins_codesDAO {

    // CREATE (PRIVATE)
    private boolean insertAdminCode(AdminCode ac) {
        String query = "INSERT INTO ADMINS_CODES (CODE, USED) VALUES (?,?)";

        try (Connection conn = dbConnect.connect();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, ac.getCode());
            ps.setInt(2, ac.getUsed());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("FALLO AL INSERTAR CODIGO DE ADMIN");
            e.printStackTrace();
            return false;
        }
    }

    // READ (PRIVATE)
    private List<AdminCode> getAllAdminCodes() {
        List<AdminCode> codes = new ArrayList<>();
        String query = "SELECT * FROM ADMINS_CODES";

        try (Connection conn = dbConnect.connect();
             PreparedStatement ps = conn.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                AdminCode ac = new AdminCode(rs.getInt("ID_ADMIN_CODE"), rs.getString("CODE"), rs.getInt("USED"));
                codes.add(ac);
            }

        } catch (SQLException e) {
            System.out.println("FALLO LA CARGA DE CODIGOS DE ADMIN");
            e.printStackTrace();
        }
        return codes;
    }

    // UPDATE (PRIVATE)
    private boolean updateAdminCode(AdminCode ac) {
        String query = "UPDATE ADMINS_CODES SET CODE = ?, USED = ? WHERE ID_ADMIN_CODE = ?";

        try (Connection conn = dbConnect.connect();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, ac.getCode());
            ps.setInt(2, ac.getUsed());
            ps.setInt(3, ac.getId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("FALLO AL ACTUALIZAR CODIGO DE ADMIN");
            e.printStackTrace();
            return false;
        }
    }

    // DELETE (PRIVATE)
    private boolean deleteAdminCode(int id) {
        String query = "DELETE FROM ADMINS_CODES WHERE ID_ADMIN_CODE = ?";

        try (Connection conn = dbConnect.connect();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setInt(1, id);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("FALLO AL ELIMINAR CODIGO DE ADMIN");
            e.printStackTrace();
            return false;
        }
    }


    // VALIDATE (esta madre devuelve true si el codigo existe y no ha sido usado, false si no existe o ya fue usado)

    // Devuelve el ID del código (o -1 si no existe). No expone el código.
    public int getIdByCode(String input) {
        if (input == null || input.isBlank()) {
            return -1;
        }
    
        String query = "SELECT ID_ADMIN_CODE FROM ADMINS_CODES WHERE CODE = ?";
    
        try (Connection conn = dbConnect.connect();
             PreparedStatement ps = conn.prepareStatement(query)) {
            
            ps.setString(1, input.trim());
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("ID_ADMIN_CODE");
                }
            }
        
        } catch (SQLException e) {
            System.out.println("FALLO AL BUSCAR ID DEL CODIGO");
            e.printStackTrace();
        }
        return -1;
    }    public boolean validateAdminCode(String input) {
            if (input == null || input.isBlank()) {
                return false;
            }
        
            String query = "SELECT 1 FROM ADMINS_CODES WHERE CODE = ?";
        
            try (Connection conn = dbConnect.connect();
                 PreparedStatement ps = conn.prepareStatement(query)) {
                
                ps.setString(1, input.trim());
                
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next();  
                }
            
            } catch (SQLException e) {
                System.out.println("FALLO AL VALIDAR CODIGO DE ADMIN");
                e.printStackTrace();
                return false;
            }
        }
}

