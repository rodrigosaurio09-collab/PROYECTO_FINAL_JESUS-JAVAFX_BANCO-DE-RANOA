package com.proyecto.dao;

import com.proyecto.database.dbConnect;
import com.proyecto.models.Deposit;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class depositsDAO {

    public boolean insertDeposit(Deposit deposit) throws SQLException {
        requirePositiveAmount(deposit.getAmount());
        String checkCode = "SELECT 1 FROM ACCOUNTS A JOIN CLIENTS_CODES C ON C.ID_CLIENT = A.ID_CLIENT "
                + "WHERE A.ID_AC = ? AND C.ID_CLIENT_CODE = ? AND C.USED = 0 FOR UPDATE";
        String useCode = "UPDATE CLIENTS_CODES SET USED = 1 WHERE ID_CLIENT_CODE = ? AND USED = 0";
        String updateBalance = "UPDATE ACCOUNTS SET BALANCE = BALANCE + ? WHERE ID_AC = ?";
        String insert = "INSERT INTO DEPOSITS (ID_AC, ID_CLIENT_CODE, AMOUNT) VALUES (?, ?, ?)";
        try (Connection connection = dbConnect.connect()) {
            connection.setAutoCommit(false);
            try (PreparedStatement verify = connection.prepareStatement(checkCode);
                 PreparedStatement consume = connection.prepareStatement(useCode);
                 PreparedStatement balance = connection.prepareStatement(updateBalance);
                 PreparedStatement statement = connection.prepareStatement(insert)) {
                verify.setInt(1, deposit.getIdAc());
                verify.setInt(2, deposit.getIdClientCode());
                try (ResultSet result = verify.executeQuery()) {
                    if (!result.next()) {
                        throw new SQLException("El código debe estar disponible y pertenecer al titular de la cuenta.");
                    }
                }
                consume.setInt(1, deposit.getIdClientCode());
                if (consume.executeUpdate() != 1) {
                    throw new SQLException("El código del cliente ya fue utilizado.");
                }
                balance.setDouble(1, deposit.getAmount());
                balance.setInt(2, deposit.getIdAc());
                if (balance.executeUpdate() != 1) {
                    throw new SQLException("La cuenta seleccionada no existe.");
                }
                statement.setInt(1, deposit.getIdAc());
                statement.setInt(2, deposit.getIdClientCode());
                statement.setDouble(3, deposit.getAmount());
                boolean inserted = statement.executeUpdate() == 1;
                connection.commit();
                return inserted;
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    public List<Deposit> getAllDeposits() throws SQLException {
        List<Deposit> deposits = new ArrayList<>();
        String query = "SELECT ID_DEPOSITS, ID_AC, ID_CLIENT_CODE, AMOUNT, DEPOSIT_DATE "
                + "FROM DEPOSITS ORDER BY ID_DEPOSITS";
        try (Connection connection = dbConnect.connect();
             PreparedStatement statement = connection.prepareStatement(query);
             ResultSet results = statement.executeQuery()) {
            while (results.next()) {
                deposits.add(new Deposit(results.getInt("ID_DEPOSITS"), results.getInt("ID_AC"),
                        results.getInt("ID_CLIENT_CODE"), results.getDouble("AMOUNT"),
                        results.getTimestamp("DEPOSIT_DATE")));
            }
        }
        return deposits;
    }

    public boolean updateDeposit(Deposit deposit) throws SQLException {
        requirePositiveAmount(deposit.getAmount());
        String getCurrent = "SELECT ID_AC, AMOUNT FROM DEPOSITS WHERE ID_DEPOSITS = ? FOR UPDATE";
        String adjustBalance = "UPDATE ACCOUNTS SET BALANCE = BALANCE + ? "
                + "WHERE ID_AC = ? AND BALANCE + ? >= 0";
        String update = "UPDATE DEPOSITS SET AMOUNT = ? WHERE ID_DEPOSITS = ?";
        try (Connection connection = dbConnect.connect()) {
            connection.setAutoCommit(false);
            try (PreparedStatement lookup = connection.prepareStatement(getCurrent);
                 PreparedStatement balance = connection.prepareStatement(adjustBalance);
                 PreparedStatement statement = connection.prepareStatement(update)) {
                lookup.setInt(1, deposit.getId());
                double oldAmount;
                int accountId;
                try (ResultSet result = lookup.executeQuery()) {
                    if (!result.next()) {
                        return rollbackAndReturn(connection);
                    }
                    accountId = result.getInt("ID_AC");
                    oldAmount = result.getDouble("AMOUNT");
                }
                double difference = deposit.getAmount() - oldAmount;
                balance.setDouble(1, difference);
                balance.setInt(2, accountId);
                balance.setDouble(3, difference);
                if (balance.executeUpdate() != 1) {
                    throw new SQLException("El saldo de la cuenta no permite modificar el depósito.");
                }
                statement.setDouble(1, deposit.getAmount());
                statement.setInt(2, deposit.getId());
                boolean updated = statement.executeUpdate() == 1;
                connection.commit();
                return updated;
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    public boolean deleteDeposit(int id) throws SQLException {
        String getCurrent = "SELECT ID_AC, AMOUNT FROM DEPOSITS WHERE ID_DEPOSITS = ? FOR UPDATE";
        String adjustBalance = "UPDATE ACCOUNTS SET BALANCE = BALANCE - ? WHERE ID_AC = ? AND BALANCE >= ?";
        String delete = "DELETE FROM DEPOSITS WHERE ID_DEPOSITS = ?";
        try (Connection connection = dbConnect.connect()) {
            connection.setAutoCommit(false);
            try (PreparedStatement lookup = connection.prepareStatement(getCurrent);
                 PreparedStatement balance = connection.prepareStatement(adjustBalance);
                 PreparedStatement statement = connection.prepareStatement(delete)) {
                lookup.setInt(1, id);
                int accountId;
                double amount;
                try (ResultSet result = lookup.executeQuery()) {
                    if (!result.next()) {
                        return rollbackAndReturn(connection);
                    }
                    accountId = result.getInt("ID_AC");
                    amount = result.getDouble("AMOUNT");
                }
                balance.setDouble(1, amount);
                balance.setInt(2, accountId);
                balance.setDouble(3, amount);
                if (balance.executeUpdate() != 1) {
                    throw new SQLException("El depósito no puede eliminarse porque el saldo ya fue utilizado.");
                }
                statement.setInt(1, id);
                boolean deleted = statement.executeUpdate() == 1;
                connection.commit();
                return deleted;
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    private static void requirePositiveAmount(double amount) {
        if (!Double.isFinite(amount) || amount <= 0) {
            throw new IllegalArgumentException("El monto debe ser un número mayor que cero.");
        }
    }

    private static boolean rollbackAndReturn(Connection connection) throws SQLException {
        connection.rollback();
        return false;
    }
}
