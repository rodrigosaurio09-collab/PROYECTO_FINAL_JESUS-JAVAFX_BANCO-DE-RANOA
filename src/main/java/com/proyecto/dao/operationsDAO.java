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

    // Transferencia: o se hacen los 4 pasos o no se hace ninguno y chingó a su madre alv
    public boolean transfer(int idClient, int idAcOrigin, int idAcDest, double amount) {
        if (amount <= 0 || idAcOrigin == idAcDest) {
            return false;
        }

        try (Connection conn = dbConnect.connect()) {

            conn.setAutoCommit(false);

            try {
                //1.- código de la operación
                int idCode = insertCode(conn, idClient);

                //2.- restar al origen SOLO si le alcanza el saldo
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE ACCOUNTS SET BALANCE = BALANCE - ? WHERE ID_AC = ? AND BALANCE >= ?")) {
                    ps.setDouble(1, amount);
                    ps.setInt(2, idAcOrigin);
                    ps.setDouble(3, amount);

                    if (ps.executeUpdate() == 0) {
                        throw new SQLException("Saldo insuficiente");
                    }
                }

                //3 sumar al destino
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE ACCOUNTS SET BALANCE = BALANCE + ? WHERE ID_AC = ?")) {
                    ps.setDouble(1, amount);
                    ps.setInt(2, idAcDest);

                    if (ps.executeUpdate() == 0) {
                        throw new SQLException("La cuenta destino no existe");
                    }
                }

                //4.- registrar la transferencia
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO TRANSFERS (ID_AC_ORIGIN, ID_AC_DEST, ID_CLIENT_CODE, AMOUNT) VALUES (?,?,?,?)")) {
                    ps.setInt(1, idAcOrigin);
                    ps.setInt(2, idAcDest);
                    ps.setInt(3, idCode);
                    ps.setDouble(4, amount);
                    ps.executeUpdate();
                }

                conn.commit();
                return true;

                } catch (SQLException e) {
                    conn.rollback();   // si algo falló, se deshace todo
                    throw e;
                }

        } catch (SQLException e) {
            System.out.println("La transferencia falló con éxito xdxdxd (no se hizo nada)");
            e.printStackTrace();
            return false;
        }
    }

    // Registro de cliente: crea el cliente Y su cuenta en un solo paso
    public boolean registerClient(String name, String password, String phone) {

        try (Connection conn = dbConnect.connect()) {

            conn.setAutoCommit(false);

            try {
                int idClient;

                // 1) el cliente
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO CLIENTS (NAME, PASSWORD, PHONE) VALUES (?,?,?)",
                        Statement.RETURN_GENERATED_KEYS)) {

                    ps.setString(1, name);
                    ps.setString(2, password);
                    ps.setString(3, phone);
                    ps.executeUpdate();

                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("No se obtuvo el ID del cliente");
                        }
                        idClient = keys.getInt(1);
                    }
                }

                // 2) su cuenta: numero de 16 digitos derivado del ID (siempre unico) y saldo 0
                String accountNumber = String.format("%016d", 4000000000000000L + idClient); // ejemplo: 4000000000000001, 4000000000000002, etc.

                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO ACCOUNTS (ID_CLIENT, ACCOUNT_NUMBER, BALANCE) VALUES (?,?,0)")) {
                    ps.setInt(1, idClient);
                    ps.setString(2, accountNumber);
                    ps.executeUpdate();
                }

                    conn.commit();
                    return true;

                } catch (SQLException e) {
                    conn.rollback();
                    throw e;
                }

            } catch (SQLException e) {
                System.out.println("FALLO AL REGISTRAR CLIENTE");
                e.printStackTrace();
                return false;
            }
        }

    // Registro de admin: marca el código como usado Y crea al admin en un solo paso
    public boolean registerAdmin(int idCode, String name, String password, String phone) {

        try (Connection conn = dbConnect.connect()) {

            conn.setAutoCommit(false);

            try {
                // 1) el código solo sirve si todavía no se ha usado
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE ADMINS_CODES SET USED = 1 WHERE ID_ADMIN_CODE = ? AND USED = 0")) {
                    ps.setInt(1, idCode);

                    if (ps.executeUpdate() == 0) {
                        throw new SQLException("El codigo ya fue usado");
                    }
                }

                // 2) el admin
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO ADMINS (ID_ADMIN_CODE, NAME, PASSWORD, PHONE) VALUES (?,?,?,?)")) {
                    ps.setInt(1, idCode);
                    ps.setString(2, name);
                    ps.setString(3, password);
                    ps.setString(4, phone);
                    ps.executeUpdate();
                }

                conn.commit();
                return true;

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }

        } catch (SQLException e) {
            System.out.println("FALLO AL REGISTRAR ADMIN");
            e.printStackTrace();
            return false;
        }
    }
}
