package com.proyecto.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.List;

import com.proyecto.database.dbConnect;
import com.proyecto.models.Account;

public class accountsDAO {

    //CREATE
    public boolean insertAccount(Account acc) {
        String query = "INSERT INTO ACCOUNTS (ID_CLIENT, ACCOUNT_NUMBER, BALANCE) VALUES (?,?,?)";

        try (Connection conn = dbConnect.connect();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setInt(1, acc.getIdClient());
            ps.setString(2, acc.getAccountNumber());
            ps.setDouble(3, acc.getBalance());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("FALLO AL INSERTAR CUENTA");
            e.printStackTrace();
            return false;
        }
    }

//READ
    public List<Account> getAllAccounts() {
        List<Account> accounts = new ArrayList<>();
        String query = "SELECT * FROM ACCOUNTS";

        try (Connection conn = dbConnect.connect();
             PreparedStatement ps = conn.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Account acc = new Account(rs.getInt("ID_AC"), rs.getInt("ID_CLIENT"), rs.getString("ACCOUNT_NUMBER"), rs.getDouble("BALANCE"));
                accounts.add(acc);
            }

        } catch (SQLException e) {
            System.out.println("FALLO LA CARGA DE CUENTAS");
            e.printStackTrace();
        }
        return accounts;
    }

    //UPDATE
    public boolean updateAccount(Account acc) {
        String query = "UPDATE ACCOUNTS SET ID_CLIENT = ?, ACCOUNT_NUMBER = ?, BALANCE = ? WHERE ID_AC = ?";

        try (Connection conn = dbConnect.connect();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setInt(1, acc.getIdClient());
            ps.setString(2, acc.getAccountNumber());
            ps.setDouble(3, acc.getBalance());
            ps.setInt(4, acc.getId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("FALLO AL ACTUALIZAR CUENTA");
            e.printStackTrace();
            return false;
        }
    }

    //DELETE
    public boolean deleteAccount(int id) {
        String query = "DELETE FROM ACCOUNTS WHERE ID_AC = ?";

        try (Connection conn = dbConnect.connect();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setInt(1, id);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("FALLO AL ELIMINAR CUENTA");
            e.printStackTrace();
            return false;
        }
    }

    //Busca la cuenta de un cliente (devuelve null si no tiene)
    public Account getAccountByClientId(int idClient) {
        String query = "SELECT * FROM ACCOUNTS WHERE ID_CLIENT = ?";

        try (Connection conn = dbConnect.connect();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setInt(1, idClient);

            try (ResultSet rs = ps.executeQuery()) {


                if (rs.next()) {

                    return new Account(


                        rs.getInt("ID_AC"),
                        rs.getInt("ID_CLIENT"),
                        rs.getString("ACCOUNT_NUMBER"),
                        rs.getDouble("BALANCE")
                    );


                }
            }

        } catch (SQLException e) {
            System.out.println("FALLO AL BUSCAR CUENTA");
            e.printStackTrace();
        }
        return null;



}

    // Busca una cuenta por su número (devuelve null si no existe)
    public Account getAccountByNumber(String accountNumber) {
        String query = "SELECT * FROM ACCOUNTS WHERE ACCOUNT_NUMBER = ?";

        try (Connection conn = dbConnect.connect();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setString(1, accountNumber);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Account(
                        rs.getInt("ID_AC"),
                        rs.getInt("ID_CLIENT"),
                        rs.getString("ACCOUNT_NUMBER"),
                        rs.getDouble("BALANCE")
                    );
                }
            }

        } catch (SQLException e) {
            System.out.println("Fallo al buscar cuenta por número-");
            e.printStackTrace();
        }
        return null;
    }
}
