package com.proyecto.dao;

import com.proyecto.database.dbConnect;
import com.proyecto.models.Account;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class accountsDAO {

    public boolean insertAccount(Account account) throws SQLException {
        String query = "INSERT INTO ACCOUNTS (ID_CLIENT, ACCOUNT_NUMBER, BALANCE) VALUES (?, ?, ?)";
        try (Connection connection = dbConnect.connect();
             PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setInt(1, account.getIdClient());
            statement.setString(2, account.getAccountNumber());
            statement.setDouble(3, account.getBalance());
            return statement.executeUpdate() == 1;
        }
    }

    public List<Account> getAllAccounts() throws SQLException {
        List<Account> accounts = new ArrayList<>();
        String query = "SELECT ID_AC, ID_CLIENT, ACCOUNT_NUMBER, BALANCE FROM ACCOUNTS ORDER BY ID_AC";
        try (Connection connection = dbConnect.connect();
             PreparedStatement statement = connection.prepareStatement(query);
             ResultSet results = statement.executeQuery()) {
            while (results.next()) {
                accounts.add(new Account(results.getInt("ID_AC"), results.getInt("ID_CLIENT"),
                        results.getString("ACCOUNT_NUMBER"), results.getDouble("BALANCE")));
            }
        }
        return accounts;
    }

    public boolean updateAccount(Account account) throws SQLException {
        String query = "UPDATE ACCOUNTS SET ID_CLIENT = ?, ACCOUNT_NUMBER = ?, BALANCE = ? WHERE ID_AC = ?";
        try (Connection connection = dbConnect.connect();
             PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setInt(1, account.getIdClient());
            statement.setString(2, account.getAccountNumber());
            statement.setDouble(3, account.getBalance());
            statement.setInt(4, account.getId());
            return statement.executeUpdate() == 1;
        }
    }

    public boolean deleteAccount(int id) throws SQLException {
        String query = "DELETE FROM ACCOUNTS WHERE ID_AC = ?";
        try (Connection connection = dbConnect.connect();
             PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setInt(1, id);
            return statement.executeUpdate() == 1;
        }
    }
}
