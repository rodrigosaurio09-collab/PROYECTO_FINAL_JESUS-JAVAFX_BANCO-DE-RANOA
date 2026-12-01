package com.proyecto.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.List;

import com.proyecto.database.dbConnect;
import com.proyecto.models.ClientCode;

public class clients_codesDAO {

    // CREATE
    public boolean insertClientCode(ClientCode cc) {
        String query = "INSERT INTO CLIENTS_CODES (ID_CLIENT, CODE, USED) VALUES (?,?,?)";

        try (Connection conn = dbConnect.connect();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setInt(1, cc.getIdClient());
            ps.setString(2, cc.getCode());
            ps.setInt(3, cc.getUsed());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("FALLO AL INSERTAR CODIGO DE CLIENTE");
            e.printStackTrace();
            return false;
        }
    }

    // READ
    public List<ClientCode> getAllClientCodes() {
        List<ClientCode> codes = new ArrayList<>();
        String query = "SELECT * FROM CLIENTS_CODES";

        try (Connection conn = dbConnect.connect();
             PreparedStatement ps = conn.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                ClientCode cc = new ClientCode(rs.getInt("ID_CLIENT_CODE"), rs.getInt("ID_CLIENT"), rs.getString("CODE"), rs.getInt("USED"));
                codes.add(cc);
            }

        } catch (SQLException e) {
            System.out.println("FALLO LA CARGA DE CODIGOS DE CLIENTES");
            e.printStackTrace();
        }
        return codes;
    }

    // UPDATE
    public boolean updateClientCode(ClientCode cc) {
        String query = "UPDATE CLIENTS_CODES SET ID_CLIENT = ?, CODE = ?, USED = ? WHERE ID_CLIENT_CODE = ?";

        try (Connection conn = dbConnect.connect();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setInt(1, cc.getIdClient());
            ps.setString(2, cc.getCode());
            ps.setInt(3, cc.getUsed());
            ps.setInt(4, cc.getId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("FALLO AL ACTUALIZAR CODIGO DE CLIENTE");
            e.printStackTrace();
            return false;
        }
    }

    // DELETE
    public boolean deleteClientCode(int id) {
        String query = "DELETE FROM CLIENTS_CODES WHERE ID_CLIENT_CODE = ?";

        try (Connection conn = dbConnect.connect();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setInt(1, id);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("FALLO AL ELIMINAR CODIGO DE CLIENTE");
            e.printStackTrace();
            return false;
        }
    }

}
