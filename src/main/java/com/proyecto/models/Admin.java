package com.proyecto.models;

public class Admin {

    private int id;
    private int idAdminCode;
    private String name;
    private String password;
    private String phone;

    //datos que vienen de DB
    public Admin(int id, int idAdminCode, String name, String password, String phone){

        this.id = id;
        this.idAdminCode = idAdminCode;
        this.name = name;
        this.password = password;
        this.phone = phone;
    }

    //datos que creo yo
    public Admin(int idAdminCode, String name, String password, String phone){

        this.idAdminCode = idAdminCode;
        this.name = name;
        this.password = password;
        this.phone = phone;
    }

    //getters y setters

    //id
    public int getId(){
        return this.id;
    }
    public void setId(int id){
        this.id = id;
    }

    //idAdminCode
    public int getIdAdminCode(){
        return this.idAdminCode;
    }
    public void setIdAdminCode(int idAdminCode){
        this.idAdminCode = idAdminCode;
    }

    //name
    public String getName(){
        return this.name;
    }
    public void setName(String name){
        this.name = name;
    }

    //password
    public String getPassword(){
        return this.password;
    }
    public void setPassword(String password){
        this.password = password;
    }

    //phone
    public String getPhone(){
        return this.phone;
    }
    public void setPhone(String phone){
        this.phone = phone;
    }
}
