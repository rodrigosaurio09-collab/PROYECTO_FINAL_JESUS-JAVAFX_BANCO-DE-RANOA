package com.proyecto.models;

public class AdminCode {

    private final int id;
    private final String code;
    private final int used;

    //datos que vienen de DB
    public AdminCode(int id, String code, int used){

        this.id = id;
        this.code = code;
        this.used = used;
    }

    public int getId(){
        return this.id;
    }

    public String getCode(){
        return this.code;
    }

    public int getUsed(){
        return this.used;
    }

    @Override
    public String toString() {
        return code + (used == 0 ? " (disponible)" : " (utilizado)");
    }
}
