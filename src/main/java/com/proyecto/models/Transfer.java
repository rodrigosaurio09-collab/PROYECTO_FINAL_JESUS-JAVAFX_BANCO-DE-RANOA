package com.proyecto.models;

import java.sql.Timestamp;

public class Transfer {

    private int id;
    private int idAcOrigin;
    private int idAcDest;
    private int idClientCode;
    private double amount;
    private Timestamp date;

    //datos que vienen de DB
    public Transfer(int id, int idAcOrigin, int idAcDest, int idClientCode, double amount, Timestamp date){

        this.id = id;
        this.idAcOrigin = idAcOrigin;
        this.idAcDest = idAcDest;
        this.idClientCode = idClientCode;
        this.amount = amount;
        this.date = date;
    }

    //datos que creo yo
    public Transfer(int idAcOrigin, int idAcDest, int idClientCode, double amount){

        this.idAcOrigin = idAcOrigin;
        this.idAcDest = idAcDest;
        this.idClientCode = idClientCode;
        this.amount = amount;
    }

    //getters y setters

    //id
    public int getId(){
        return this.id;
    }
    public void setId(int id){
        this.id = id;
    }

    //idAcOrigin
    public int getIdAcOrigin(){
        return this.idAcOrigin;
    }
    public void setIdAcOrigin(int idAcOrigin){
        this.idAcOrigin = idAcOrigin;
    }

    //idAcDest
    public int getIdAcDest(){
        return this.idAcDest;
    }
    public void setIdAcDest(int idAcDest){
        this.idAcDest = idAcDest;
    }

    //idClientCode
    public int getIdClientCode(){
        return this.idClientCode;
    }
    public void setIdClientCode(int idClientCode){
        this.idClientCode = idClientCode;
    }

    //amount
    public double getAmount(){
        return this.amount;
    }
    public void setAmount(double amount){
        this.amount = amount;
    }

    //date
    public Timestamp getDate(){
        return this.date;
    }
    public void setDate(Timestamp date){
        this.date = date;
    }
}
