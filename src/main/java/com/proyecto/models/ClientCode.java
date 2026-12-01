package com.proyecto.models;

public class ClientCode {

    private int id;
    private int idClient;
    private String code;
    private int used;

    //datos que vienen de DB
    public ClientCode(int id, int idClient, String code, int used){

        this.id = id;
        this.idClient = idClient;
        this.code = code;
        this.used = used;
    }

    //datos que creo yo
    public ClientCode(int idClient, String code, int used){

        this.idClient = idClient;
        this.code = code;
        this.used = used;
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

    //code
    public String getCode(){
        return this.code;
    }
    public void setCode(String code){
        this.code = code;
    }

    //used
    public int getUsed(){
        return this.used;
    }
    public void setUsed(int used){
        this.used = used;
    }

    @Override
    public String toString() {
        return code + " (ID " + id + (used == 0 ? ", disponible)" : ", utilizado)");
    }
}
