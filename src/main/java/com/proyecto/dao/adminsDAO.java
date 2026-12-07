package com.proyecto.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.List;

import com.proyecto.database.dbConnect;
import com.proyecto.models.Admin;

public class adminsDAO {

    // CREATE
    public boolean insertAdmin(Admin adm) {
        String query = "INSERT INTO ADMINS (ID_ADMIN_CODE, NAME, PASSWORD, PHONE) VALUES (?,?,?,?)";

        try (Connection conn = dbConnect.connect();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setInt(1, adm.getIdAdminCode());
            ps.setString(2, adm.getName());
            ps.setString(3, adm.getPassword());
            ps.setString(4, adm.getPhone());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("FALLO AL INSERTAR ADMIN");
            e.printStackTrace();
            return false;
        }
    }

    // READ
    public List<Admin> getAllAdmins() {
        List<Admin> admins = new ArrayList<>();
        String query = "SELECT * FROM ADMINS";

        try (Connection conn = dbConnect.connect();
             PreparedStatement ps = conn.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Admin adm = new Admin(rs.getInt("ID_ADMIN"), rs.getInt("ID_ADMIN_CODE"), rs.getString("NAME"), rs.getString("PASSWORD"), rs.getString("PHONE"));
                admins.add(adm);
            }

        } catch (SQLException e) {
            System.out.println("FALLO LA CARGA DE ADMINS");
            e.printStackTrace();
        }
        return admins;
    }

    // UPDATE
    public boolean updateAdmin(Admin adm) {
        String query = "UPDATE ADMINS SET ID_ADMIN_CODE = ?, NAME = ?, PASSWORD = ?, PHONE = ? WHERE ID_ADMIN = ?";

        try (Connection conn = dbConnect.connect();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setInt(1, adm.getIdAdminCode());
            ps.setString(2, adm.getName());
            ps.setString(3, adm.getPassword());
            ps.setString(4, adm.getPhone());
            ps.setInt(5, adm.getId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("FALLO AL ACTUALIZAR ADMIN");
            e.printStackTrace();
            return false;
        }
    }

    // DELETE
    public boolean deleteAdmin(int id) {
        String query = "DELETE FROM ADMINS WHERE ID_ADMIN = ?";

        try (Connection conn = dbConnect.connect();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setInt(1, id);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("FALLO AL ELIMINAR ADMIN");
            e.printStackTrace();
            return false;
        }
    }

    // LOGIN: busca un admin por nombre (devuelve null si no existe)
    public Admin getAdminByName(String name) {
        String query = "SELECT * FROM ADMINS WHERE NAME = ?";

        try (Connection conn = dbConnect.connect();
        PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, name);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Admin(
                        rs.getInt("ID_ADMIN"),
                        rs.getInt("ID_ADMIN_CODE"),
                        rs.getString("NAME"),
                        rs.getString("PASSWORD"),
                        rs.getString("PHONE")
                    );
              }
          }

        } catch (SQLException e) {
        System.out.println("Fallo al buscar admin");
        e.printStackTrace();
        
         }
    return null;
}

    // Revisa si el telefono ya esta registrado (PHONE es UNIQUE en la DB)
    public boolean phoneExists(String phone) {
        String query = "SELECT 1 FROM ADMINS WHERE PHONE = ?";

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
