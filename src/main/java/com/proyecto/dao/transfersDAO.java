package com.proyecto.dao;

import com.proyecto.database.dbConnect;
import com.proyecto.models.Transfer;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class transfersDAO {

    public boolean insertTransfer(Transfer transfer) throws SQLException {
        requirePositiveAmount(transfer.getAmount());
        if (transfer.getIdAcOrigin() == transfer.getIdAcDest()) {
            throw new IllegalArgumentException("Las cuentas de origen y destino deben ser diferentes.");
        }
        String checkCode = "SELECT 1 FROM ACCOUNTS A JOIN CLIENTS_CODES C ON C.ID_CLIENT = A.ID_CLIENT "
                + "WHERE A.ID_AC = ? AND C.ID_CLIENT_CODE = ? AND C.USED = 0 FOR UPDATE";
        String useCode = "UPDATE CLIENTS_CODES SET USED = 1 WHERE ID_CLIENT_CODE = ? AND USED = 0";
        String debit = "UPDATE ACCOUNTS SET BALANCE = BALANCE - ? WHERE ID_AC = ? AND BALANCE >= ?";
        String credit = "UPDATE ACCOUNTS SET BALANCE = BALANCE + ? WHERE ID_AC = ?";
        String insert = "INSERT INTO TRANSFERS (ID_AC_ORIGIN, ID_AC_DEST, ID_CLIENT_CODE, AMOUNT) "
                + "VALUES (?, ?, ?, ?)";
        try (Connection connection = dbConnect.connect()) {
            connection.setAutoCommit(false);
            try (PreparedStatement verify = connection.prepareStatement(checkCode);
                 PreparedStatement consume = connection.prepareStatement(useCode);
                 PreparedStatement subtract = connection.prepareStatement(debit);
                 PreparedStatement add = connection.prepareStatement(credit);
                 PreparedStatement statement = connection.prepareStatement(insert)) {
                verify.setInt(1, transfer.getIdAcOrigin());
                verify.setInt(2, transfer.getIdClientCode());
                try (ResultSet result = verify.executeQuery()) {
                    if (!result.next()) {
                        throw new SQLException("El código debe estar disponible y pertenecer al titular de la cuenta de origen.");
                    }
                }
                consume.setInt(1, transfer.getIdClientCode());
                if (consume.executeUpdate() != 1) {
                    throw new SQLException("El código del cliente ya fue utilizado.");
                }
                subtract.setDouble(1, transfer.getAmount());
                subtract.setInt(2, transfer.getIdAcOrigin());
                subtract.setDouble(3, transfer.getAmount());
                if (subtract.executeUpdate() != 1) {
                    throw new SQLException("La cuenta de origen no existe o no tiene saldo suficiente.");
                }
                add.setDouble(1, transfer.getAmount());
                add.setInt(2, transfer.getIdAcDest());
                if (add.executeUpdate() != 1) {
                    throw new SQLException("La cuenta de destino no existe.");
                }
                statement.setInt(1, transfer.getIdAcOrigin());
                statement.setInt(2, transfer.getIdAcDest());
                statement.setInt(3, transfer.getIdClientCode());
                statement.setDouble(4, transfer.getAmount());
                boolean inserted = statement.executeUpdate() == 1;
                connection.commit();
                return inserted;
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    public List<Transfer> getAllTransfers() throws SQLException {
        List<Transfer> transfers = new ArrayList<>();
        String query = "SELECT ID_TRANS, ID_AC_ORIGIN, ID_AC_DEST, ID_CLIENT_CODE, AMOUNT, TRANS_DATE "
                + "FROM TRANSFERS ORDER BY ID_TRANS";
        try (Connection connection = dbConnect.connect();
             PreparedStatement statement = connection.prepareStatement(query);
             ResultSet results = statement.executeQuery()) {
            while (results.next()) {
                transfers.add(new Transfer(results.getInt("ID_TRANS"), results.getInt("ID_AC_ORIGIN"),
                        results.getInt("ID_AC_DEST"), results.getInt("ID_CLIENT_CODE"),
                        results.getDouble("AMOUNT"), results.getTimestamp("TRANS_DATE")));
            }
        }
        return transfers;
    }

    public boolean updateTransfer(Transfer transfer) throws SQLException {
        requirePositiveAmount(transfer.getAmount());
        String getCurrent = "SELECT ID_AC_ORIGIN, ID_AC_DEST, AMOUNT FROM TRANSFERS WHERE ID_TRANS = ? FOR UPDATE";
        String adjustOrigin = "UPDATE ACCOUNTS SET BALANCE = BALANCE - ? "
                + "WHERE ID_AC = ? AND BALANCE - ? >= 0";
        String adjustDestination = "UPDATE ACCOUNTS SET BALANCE = BALANCE + ? "
                + "WHERE ID_AC = ? AND BALANCE + ? >= 0";
        String update = "UPDATE TRANSFERS SET AMOUNT = ? WHERE ID_TRANS = ?";
        try (Connection connection = dbConnect.connect()) {
            connection.setAutoCommit(false);
            try (PreparedStatement lookup = connection.prepareStatement(getCurrent);
                 PreparedStatement origin = connection.prepareStatement(adjustOrigin);
                 PreparedStatement destination = connection.prepareStatement(adjustDestination);
                 PreparedStatement statement = connection.prepareStatement(update)) {
                lookup.setInt(1, transfer.getId());
                int originId;
                int destinationId;
                double oldAmount;
                try (ResultSet result = lookup.executeQuery()) {
                    if (!result.next()) {
                        return rollbackAndReturn(connection);
                    }
                    originId = result.getInt("ID_AC_ORIGIN");
                    destinationId = result.getInt("ID_AC_DEST");
                    oldAmount = result.getDouble("AMOUNT");
                }
                double difference = transfer.getAmount() - oldAmount;
                origin.setDouble(1, difference);
                origin.setInt(2, originId);
                origin.setDouble(3, difference);
                if (origin.executeUpdate() != 1) {
                    throw new SQLException("El saldo de origen no permite modificar la transferencia.");
                }
                destination.setDouble(1, difference);
                destination.setInt(2, destinationId);
                destination.setDouble(3, difference);
                if (destination.executeUpdate() != 1) {
                    throw new SQLException("El saldo de destino no permite modificar la transferencia.");
                }
                statement.setDouble(1, transfer.getAmount());
                statement.setInt(2, transfer.getId());
                boolean updated = statement.executeUpdate() == 1;
                connection.commit();
                return updated;
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    public boolean deleteTransfer(int id) throws SQLException {
        String getCurrent = "SELECT ID_AC_ORIGIN, ID_AC_DEST, AMOUNT FROM TRANSFERS WHERE ID_TRANS = ? FOR UPDATE";
        String creditOrigin = "UPDATE ACCOUNTS SET BALANCE = BALANCE + ? WHERE ID_AC = ?";
        String debitDestination = "UPDATE ACCOUNTS SET BALANCE = BALANCE - ? WHERE ID_AC = ? AND BALANCE >= ?";
        String delete = "DELETE FROM TRANSFERS WHERE ID_TRANS = ?";
        try (Connection connection = dbConnect.connect()) {
            connection.setAutoCommit(false);
            try (PreparedStatement lookup = connection.prepareStatement(getCurrent);
                 PreparedStatement origin = connection.prepareStatement(creditOrigin);
                 PreparedStatement destination = connection.prepareStatement(debitDestination);
                 PreparedStatement statement = connection.prepareStatement(delete)) {
                lookup.setInt(1, id);
                int originId;
                int destinationId;
                double amount;
                try (ResultSet result = lookup.executeQuery()) {
                    if (!result.next()) {
                        return rollbackAndReturn(connection);
                    }
                    originId = result.getInt("ID_AC_ORIGIN");
                    destinationId = result.getInt("ID_AC_DEST");
                    amount = result.getDouble("AMOUNT");
                }
                origin.setDouble(1, amount);
                origin.setInt(2, originId);
                if (origin.executeUpdate() != 1) {
                    throw new SQLException("No se pudo restaurar el saldo de origen.");
                }
                destination.setDouble(1, amount);
                destination.setInt(2, destinationId);
                destination.setDouble(3, amount);
                if (destination.executeUpdate() != 1) {
                    throw new SQLException("La transferencia no puede eliminarse porque el saldo de destino ya fue utilizado.");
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
