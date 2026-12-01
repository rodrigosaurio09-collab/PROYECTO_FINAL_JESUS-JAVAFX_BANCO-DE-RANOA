package com.proyecto.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.List;

import com.proyecto.database.dbConnect;
import com.proyecto.models.Deposit;

public class depositsDAO {

    // CREATE
    public boolean insertDeposit(Deposit dep) {
        //DEPOSIT_DATE se llena sola (CURRENT_TIMESTAMP)
        String query = "INSERT INTO DEPOSITS (ID_AC, ID_CLIENT_CODE, AMOUNT) VALUES (?,?,?)";

        try (Connection conn = dbConnect.connect();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setInt(1, dep.getIdAc());
            ps.setInt(2, dep.getIdClientCode());
            ps.setDouble(3, dep.getAmount());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("FALLO AL INSERTAR DEPOSITO");
            e.printStackTrace();
            return false;
        }
    }

    // READ
    public List<Deposit> getAllDeposits() {
        List<Deposit> deposits = new ArrayList<>();
        String query = "SELECT * FROM DEPOSITS";

        try (Connection conn = dbConnect.connect();
             PreparedStatement ps = conn.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Deposit dep = new Deposit(rs.getInt("ID_DEPOSITS"), rs.getInt("ID_AC"), rs.getInt("ID_CLIENT_CODE"), rs.getDouble("AMOUNT"), rs.getTimestamp("DEPOSIT_DATE"));
                deposits.add(dep);
            }

        } catch (SQLException e) {
            System.out.println("FALLO LA CARGA DE DEPOSITOS");
            e.printStackTrace();
        }
        return deposits;
    }

    // UPDATE
    public boolean updateDeposit(Deposit dep) {
        String query = "UPDATE DEPOSITS SET ID_AC = ?, ID_CLIENT_CODE = ?, AMOUNT = ? WHERE ID_DEPOSITS = ?";

        try (Connection conn = dbConnect.connect();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setInt(1, dep.getIdAc());
            ps.setInt(2, dep.getIdClientCode());
            ps.setDouble(3, dep.getAmount());
            ps.setInt(4, dep.getId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("FALLO AL ACTUALIZAR DEPOSITO");
            e.printStackTrace();
            return false;
        }
    }

    // DELETE
    public boolean deleteDeposit(int id) {
        String query = "DELETE FROM DEPOSITS WHERE ID_DEPOSITS = ?";

        try (Connection conn = dbConnect.connect();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setInt(1, id);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("FALLO AL ELIMINAR DEPOSITO");
            e.printStackTrace();
            return false;
        }
    }

}
