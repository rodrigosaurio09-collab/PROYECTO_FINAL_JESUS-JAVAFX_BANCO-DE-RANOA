package com.proyecto.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import java.util.Random;

import com.proyecto.database.dbConnect;

public class operationsDAO {

    // Código de comprobante de 6 dígitos, se genera por detrás casi casi que de adorno
    private String generateCode() {
        return String.format("%06d", new Random().nextInt(1_000_000));
    }

    //guarda el código en CLIENTS_CODES (ya marcado como usado) y devuelve su ID
    private int insertCode(Connection conn, int idClient) throws SQLException {
        String query = "INSERT INTO CLIENTS_CODES (ID_CLIENT, CODE, USED) VALUES (?,?,1)";

        try (PreparedStatement ps = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, idClient);
            ps.setString(2, generateCode());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("No se pudo generar el codigo de la operacion");
    }

    //Depósito: o se hacen los 3 pasos o no se hace ninguno
    public boolean deposit(int idClient, int idAc, double amount) {
        if (amount <= 0) {
            return false;
        }

        try (Connection conn = dbConnect.connect()) {

            conn.setAutoCommit(false);

            try {
                // 1) código de la operación
                int idCode = insertCode(conn, idClient);

                // 2) sumar al saldo
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE ACCOUNTS SET BALANCE = BALANCE + ? WHERE ID_AC = ?")) {
                    ps.setDouble(1, amount);
                    ps.setInt(2, idAc);
                    ps.executeUpdate();
                }

                // 3) registrar el depósito
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO DEPOSITS (ID_AC, ID_CLIENT_CODE, AMOUNT) VALUES (?,?,?)")) {
                    ps.setInt(1, idAc);
                    ps.setInt(2, idCode);
                    ps.setDouble(3, amount);
                    ps.executeUpdate();
                }

                conn.commit();
                return true;

            } catch (SQLException e) {
                conn.rollback();   // si algo falló, se deshace todo
                throw e;
            }

        } catch (SQLException e) {
            System.out.println("FALLO AL DEPOSITAR");
            e.printStackTrace();
            return false;
        }
    }
}