/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.pocjavauno.model;

/**
 *
 * @author ASUS
 */
public class Motocicleta {
    public static final int TAM_PLACA = 6;
    public static final int TAM_REFERENCIA = 15;
    public static final int TAM_COLOR = 15;
    public static final int TAM_ESTADO = 2;
    public static final int TAM_NIT = 11;
    public static final int TAM_ARCHIVO = 72;
 
    
    private String placa;
    private String referencia;
    private String color;
    private int cilindraje;
    private double precio;
    private boolean impuesto;
    private String estado;
    private String nit;

    public Motocicleta(String placa, String referencia, String color, int cilindraje, double precio, boolean impuesto, String estado, String nit) {
        this.placa = placa;
        this.referencia = referencia;
        this.color = color;
        this.cilindraje = cilindraje;
        this.precio = precio;
        this.impuesto = impuesto;
        this.estado = estado;
        this.nit = nit;
    }

    public String getPlaca() {
        return placa;
    }

    public void setPlaca(String placa) {
        this.placa = placa;
    }

    public String getReferencia() {
        return referencia;
    }

    public void setReferencia(String referencia) {
        this.referencia = referencia;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public int getCilindraje() {
        return cilindraje;
    }

    public void setCilindraje(int cilindraje) {
        this.cilindraje = cilindraje;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    public boolean isImpuesto() {
        return impuesto;
    }

    public void setImpuesto(boolean impuesto) {
        this.impuesto = impuesto;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getNit() {
        return nit;
    }

    public void setNit(String nit) {
        this.nit = nit;
    }

    


}
