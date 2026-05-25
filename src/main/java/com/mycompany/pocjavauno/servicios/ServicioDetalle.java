/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.pocjavauno.servicios;

import com.mongodb.MongoWriteException;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.IndexOptions;
import com.mycompany.pocjavauno.data.DatabaseConnection;
import com.mycompany.pocjavauno.model.Detalle;
import com.mycompany.pocjavauno.model.Motocicleta;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import org.bson.Document;
import org.bson.types.ObjectId;

/**
 *
 * @author danip
 */
public class ServicioDetalle {
    

    public static boolean grabarDetalle(Detalle detalle) {
    try {
        MongoDatabase db = DatabaseConnection.getDatabase();
        MongoCollection<Document> colDetalles = db.getCollection("Detalles");
        
        IndexOptions opcionesUnicas = new IndexOptions().unique(true);
        colDetalles.createIndex(new Document("placa", 1), opcionesUnicas);

        MongoCollection<Document> colConcesionarios = db.getCollection("Concesionarios");
        Document conceEncontrado = colConcesionarios.find(Filters.eq("nit", detalle.getNit())).first();
        
        if (conceEncontrado == null) {
            return false;
        }
        ObjectId concesionarioId = conceEncontrado.getObjectId("_id");

        MongoCollection<Document> colMotocicletas = db.getCollection("Motocicletas");
        Document motoEncontrada = colMotocicletas.find(Filters.eq("placa", detalle.getPlaca())).first();
        
        if (motoEncontrada == null) {
            return false;
        }
       
        ObjectId nitAsignadoMoto = motoEncontrada.getObjectId("nit");   
        
        if (nitAsignadoMoto == null || !nitAsignadoMoto.equals(concesionarioId)) {
            return false; 
        }
        
        ObjectId motocicletaId = motoEncontrada.getObjectId("_id");

        Document doc = new Document("fechaRegistro", detalle.getFechaRegistro()) 
                .append("estado", detalle.getEstado())
                .append("concesionarioId", concesionarioId)
                .append("motocicletaId", motocicletaId)
                .append("placa", detalle.getPlaca());
                

        colDetalles.insertOne(doc);

        return true;

    } catch (MongoWriteException e) {
        if (e.getError().getCode() == 11000) {
            System.err.println("ERROR: Ya existe un detalle registrado para la placa: " + detalle.getPlaca());
        } else {
            System.err.println("Error de escritura en MongoDB: " + e.getMessage());
        }
        return false;
    } catch (Exception e) {
        System.err.println("Error inesperado: " + e.getMessage());
        return false;
    }
    }
    
    public static List<Document> listarDetalles() {
    List<Document> listaDetalles = new ArrayList<>();

    try {
        MongoDatabase db = DatabaseConnection.getDatabase();
        MongoCollection<Document> colDetalles = db.getCollection("Detalles");

        List<Document> pipeline = Arrays.asList(
            new Document("$lookup", new Document("from", "Motocicletas")
                .append("localField", "motocicletaId")
                .append("foreignField", "_id")
                .append("as", "datosMoto")),
                
            new Document("$lookup", new Document("from", "Concesionarios")
                .append("localField", "concesionarioId")
                .append("foreignField", "_id")
                .append("as", "datosConce"))
        );

        SimpleDateFormat formatoFecha = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        for (Document docDetalle : colDetalles.aggregate(pipeline)) {
            Document detalleEstructurado = new Document();
            
            Date fechaObj = docDetalle.getDate("fechaRegistro");
            String fechaTexto = (fechaObj != null) ? formatoFecha.format(fechaObj) : "Sin fecha";
            
            detalleEstructurado.append("fechaRegistro", fechaTexto);
            detalleEstructurado.append("estado", docDetalle.getString("estado"));

            List<Document> datosMotoList = (List<Document>) docDetalle.get("datosMoto");
            if (datosMotoList != null && !datosMotoList.isEmpty()) {
                Document moto = datosMotoList.get(0);
                detalleEstructurado.append("referenciaMoto", moto.getString("referencia"));
                detalleEstructurado.append("precioMoto", moto.getDouble("precio"));
            } else {
                detalleEstructurado.append("referenciaMoto", "No encontrada");
                detalleEstructurado.append("precioMoto", 0.0);
            }

            List<Document> datosConceList = (List<Document>) docDetalle.get("datosConce");
            if (datosConceList != null && !datosConceList.isEmpty()) {
                Document conce = datosConceList.get(0);
                detalleEstructurado.append("razonSocialConce", conce.getString("razonSocial"));
                detalleEstructurado.append("tallerPropioConce", conce.getBoolean("tallerPropio"));
            } else {
                detalleEstructurado.append("razonSocialConce", "No encontrado");
                detalleEstructurado.append("tallerPropioConce", false);
            }

            listaDetalles.add(detalleEstructurado);
        }

    } catch (Exception ex) {
        System.err.println("Error al listar detalles compuestos: " + ex.getMessage());
        ex.printStackTrace();
    }

    return listaDetalles;
}
    
}
