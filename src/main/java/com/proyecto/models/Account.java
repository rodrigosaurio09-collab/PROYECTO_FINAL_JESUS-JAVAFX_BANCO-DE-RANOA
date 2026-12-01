package com.proyecto.models;

public class Account {

    private int id;
    private int idClient;
    private String accountNumber;
    private double balance;

    //datos que vienen de DB
    public Account(int id, int idClient, String accountNumber, double balance){

        this.id = id;
        this.idClient = idClient;
        this.accountNumber = accountNumber;
        this.balance = balance;
    }

    //datos que creo yo
    public Account(int idClient, String accountNumber, double balance){

        this.idClient = idClient;
        this.accountNumber = accountNumber;
        this.balance = balance;
    }

    //getters y setters

    //id
    public int getId(){
        return this.id;
    }
    public void setId(int id){
        this.id = id;
    }

    //idClient
    public int getIdClient(){
        return this.idClient;
    }
    public void setIdClient(int idClient){
        this.idClient = idClient;
    }

    //accountNumber
    public String getAccountNumber(){
        return this.accountNumber;
    }
    public void setAccountNumber(String accountNumber){
        this.accountNumber = accountNumber;
    }

    //balance
    public double getBalance(){
        return this.balance;
    }
    public void setBalance(double balance){
        this.balance = balance;
    }

    @Override
    public String toString() {
        return accountNumber + " (ID " + id + ")";
    }
}
