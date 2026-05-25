/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.pocjavauno.model;

import java.time.LocalDateTime;

/**
 *
 * @author danip
 */
public class Detalle {
    private LocalDateTime fechaRegistro;
    private String estado;
    private String nit;
    private String placa;

    public Detalle(LocalDateTime fechaRegistro, String estado, String nit, String placa) {
        this.fechaRegistro = fechaRegistro;
        this.estado = estado;
        this.nit = nit;
        this.placa = placa;
    }

  

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDateTime fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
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

    public String getPlaca() {
        return placa;
    }

    public void setPlaca(String placa) {
        this.placa = placa;
    }
}