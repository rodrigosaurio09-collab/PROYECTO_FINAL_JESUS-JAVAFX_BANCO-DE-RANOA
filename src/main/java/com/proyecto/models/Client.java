package com.proyecto.models;

public class Client {

    private int id;
    private String name;
    private String password;
    private String phone;

    //datos que vienen de DB
    public Client(int id, String name, String password, String phone){

        this.id = id;
        this.name = name;
        this.password = password;
        this.phone = phone;
    }

    //datos que creo yo
    public Client(String name, String password, String phone){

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

    @Override
    public String toString() {
        return name + " (ID " + id + ")";
    }
}
