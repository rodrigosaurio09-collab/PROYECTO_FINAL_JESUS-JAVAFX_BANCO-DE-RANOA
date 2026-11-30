package com.proyecto.models;

import java.sql.Timestamp;

public class Deposit {

    private int id;
    private int idAc;
    private int idClientCode;
    private double amount;
    private Timestamp date;

    //datos que vienen de DB
    public Deposit(int id, int idAc, int idClientCode, double amount, Timestamp date){

        this.id = id;
        this.idAc = idAc;
        this.idClientCode = idClientCode;
        this.amount = amount;
        this.date = date;
    }

    //datos que creo yo
    public Deposit(int idAc, int idClientCode, double amount){

        this.idAc = idAc;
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

    //idAc
    public int getIdAc(){
        return this.idAc;
    }
    public void setIdAc(int idAc){
        this.idAc = idAc;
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
