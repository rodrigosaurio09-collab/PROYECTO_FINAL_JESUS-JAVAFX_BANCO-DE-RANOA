package com.proyecto.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import com.proyecto.database.dbConnect;
import com.proyecto.models.Movement;

public class movementsDAO {

    // YYYY-MM-DD HH:MM:SS
    //Final por que obvio no se va a modificar el formato de fecha que se va a usar en la app, y static por que no es necesario crear un objeto para usarlo
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    //Junta depósitos, transferencias enviadas y recibidas de una cuenta
    public List<Movement> getMovementsByAccount(int idAc) {
        List<Movement> movements = new ArrayList<>();

        movements.addAll(getDeposits(idAc));
        movements.addAll(getSentTransfers(idAc));
        movements.addAll(getReceivedTransfers(idAc));

        //Más reciente primero
        movements.sort((a, b) -> b.getDate().compareTo(a.getDate()));

        return movements;
    }

    // Depósitos de la cuenta
    private List<Movement> getDeposits(int idAc) {
        List<Movement> list = new ArrayList<>();

        String query = "SELECT D.AMOUNT AS D_AMOUNT, D.DEPOSIT_DATE AS D_DATE "
                     + "FROM ACCOUNTS A "
                     + "INNER JOIN DEPOSITS D ON A.ID_AC = D.ID_AC "
                     + "WHERE A.ID_AC = ?";

        try (Connection conn = dbConnect.connect();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setInt(1, idAc);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Movement(
                        rs.getTimestamp("D_DATE").toLocalDateTime().format(FORMAT),
                        "Depósito",
                        "Depósito a tu cuenta",
                        rs.getDouble("D_AMOUNT")
                    ));
                }
            }

        } catch (SQLException e) {
            System.out.println("FALLO LA CARGA DE DEPOSITOS");
            e.printStackTrace();
        }
        return list;
    }

    // Transferencias que ENVIÓ la cuenta (el INNER JOIN trae la cuenta destino)
    private List<Movement> getSentTransfers(int idAc) {
        List<Movement> list = new ArrayList<>();

        String query = "SELECT T.AMOUNT AS T_AMOUNT, T.TRANS_DATE AS T_DATE, A.ACCOUNT_NUMBER AS A_NUMBER "
                     + "FROM TRANSFERS T "
                     + "INNER JOIN ACCOUNTS A ON A.ID_AC = T.ID_AC_DEST "
                     + "WHERE T.ID_AC_ORIGIN = ?";

        try (Connection conn = dbConnect.connect();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setInt(1, idAc);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Movement(
                        rs.getTimestamp("T_DATE").toLocalDateTime().format(FORMAT),
                        "Transferencia enviada",
                        "A la cuenta " + rs.getString("A_NUMBER"),
                        -rs.getDouble("T_AMOUNT")   // negativo: sale dinero
                    ));
                }
            }

        } catch (SQLException e) {
            System.out.println("FALLO LA CARGA DE TRANSFERENCIAS ENVIADAS");
            e.printStackTrace();
        }
        return list;
    }

    // Transferencias que RECIBIÓ la cuenta (el INNER JOIN trae la cuenta origen)
    private List<Movement> getReceivedTransfers(int idAc) {
        List<Movement> list = new ArrayList<>();

        String query = "SELECT T.AMOUNT AS T_AMOUNT, T.TRANS_DATE AS T_DATE, A.ACCOUNT_NUMBER AS A_NUMBER "
                     + "FROM TRANSFERS T "
                     + "INNER JOIN ACCOUNTS A ON A.ID_AC = T.ID_AC_ORIGIN "
                     + "WHERE T.ID_AC_DEST = ?";

        try (Connection conn = dbConnect.connect();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setInt(1, idAc);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Movement(
                        rs.getTimestamp("T_DATE").toLocalDateTime().format(FORMAT),
                        "Transferencia recibida",
                        "De la cuenta " + rs.getString("A_NUMBER"),
                        rs.getDouble("T_AMOUNT")    // positivo: entra dinero
                    ));
                }
            }

        } catch (SQLException e) {
            System.out.println("FALLO LA CARGA DE TRANSFERENCIAS RECIBIDAS");
            e.printStackTrace();
        }
        return list;
    }
}