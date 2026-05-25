/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.pocjavauno.model;

/**
 *
 * @author danip
 */
public class Concesionario {
    public static final int TAM_NIT = 11;
    public static final int TAM_RAZON_SOCIAL = 15;
    public static final int TAM_ESTADO = 2;
    public static final int TAM_ARCHIVO_CONCESIONARIO = 39;
 
    
    private String nit;
    private String razonSocial;
    private boolean propio;
    private int empleados;
    private String estado;

    public Concesionario(String nit, String razonSocial, boolean propio, int empleados, String estado) {
        this.nit = nit;
        this.razonSocial = razonSocial;
        this.propio = propio;
        this.empleados = empleados;
        this.estado = estado;
    }

    public String getNit() {
        return nit;
    }

    public void setNit(String nit) {
        this.nit = nit;
    }

    public String getRazonSocial() {
        return razonSocial;
    }

    public void setRazonSocial(String razonSocial) {
        this.razonSocial = razonSocial;
    }

    public boolean isPropio() {
        return propio;
    }

    public void setPropio(boolean propio) {
        this.propio = propio;
    }

    public int getEmpleados() {
        return empleados;
    }

    public void setEmpleados(int empleados) {
        this.empleados = empleados;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
    
    
    
}
