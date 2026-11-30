package com.proyecto.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import java.util.ArrayList;
import java.util.List;

import com.proyecto.database.dbConnect;
import com.proyecto.models.Transfer;

public class transfersDAO {


//Create
    public boolean insertTransfer (Transfer tr){

        //TRANS_DATE se llena sola (CURRENT_TIMESTAMP)
        String query = "INSERT INTO TRANSFERS (ID_AC_ORIGIN, ID_AC_DEST, ID_CLIENT_CODE, AMOUNT) VALUES (?,?,?,?)";

        try {

            Connection conn = dbConnect.connect();
            PreparedStatement ps = conn.prepareStatement(query);

            ps.setInt(1, tr.getIdAcOrigin());
            ps.setInt(2, tr.getIdAcDest());
            ps.setInt(3, tr.getIdClientCode());
            ps.setDouble(4, tr.getAmount());

            return ps.executeUpdate() > 0;

        }catch (SQLException e){
            System.out.println("FALLO AL INSERTAR TRANSFERENCIA");
            e.printStackTrace();
            return false;
        }
    }
//Read
    public List<Transfer> getAllTransfers(){
        List<Transfer> transfers = new ArrayList<>();
        String query = "SELECT * FROM TRANSFERS";

        try{

            Connection conn = dbConnect.connect();
            PreparedStatement ps = conn.prepareStatement(query);

            ResultSet rs = ps.executeQuery();

            while(rs.next()){
                Transfer tr = new Transfer(rs.getInt("ID_TRANS"), rs.getInt("ID_AC_ORIGIN"), rs.getInt("ID_AC_DEST"), rs.getInt("ID_CLIENT_CODE"), rs.getDouble("AMOUNT"), rs.getTimestamp("TRANS_DATE"));
                transfers.add(tr);
            }

        }catch(SQLException e) {
            System.out.println("FALLO LA CARGA DE TRANSFERENCIAS");
            e.printStackTrace();
        }
        return transfers;
    }
//Update
    public boolean updateTransfer(Transfer tr){
        String query = "UPDATE TRANSFERS SET ID_AC_ORIGIN = ?, ID_AC_DEST = ?, ID_CLIENT_CODE = ?, AMOUNT = ? WHERE ID_TRANS = ?";
        try {

            Connection conn = dbConnect.connect();
            PreparedStatement ps = conn.prepareStatement(query);

            ps.setInt(1, tr.getIdAcOrigin());
            ps.setInt(2, tr.getIdAcDest());
            ps.setInt(3, tr.getIdClientCode());
            ps.setDouble(4, tr.getAmount());
            ps.setInt(5, tr.getId());

            return ps.executeUpdate() > 0;

        }catch (SQLException e){
            System.out.println("FALLO AL ACTUALIZAR TRANSFERENCIA");
            e.printStackTrace();
            return false;
        }
    }
//Delete
    public boolean deleteTransfer(int id){
        String query = "DELETE FROM TRANSFERS WHERE ID_TRANS = ?";
        try {

            Connection conn = dbConnect.connect();
            PreparedStatement ps = conn.prepareStatement(query);

            ps.setInt(1, id);

            return ps.executeUpdate() > 0;

        }catch (SQLException e){
            System.out.println("FALLO AL ELIMINAR TRANSFERENCIA");
            e.printStackTrace();
            return false;
        }
    }

}
