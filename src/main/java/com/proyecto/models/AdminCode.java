package com.proyecto.models;

public class AdminCode {

    private int id;
    private String code;
    private int used;

    //datos que vienen de DB
    public AdminCode(int id, String code, int used){

        this.id = id;
        this.code = code;
        this.used = used;
    }

    //datos que creo yo
    public AdminCode(String code, int used){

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
}
