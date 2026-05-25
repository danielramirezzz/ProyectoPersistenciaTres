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
import com.mongodb.client.model.Updates;
import com.mongodb.client.result.UpdateResult;
import com.mycompany.pocjavauno.data.DatabaseConnection;
import com.mycompany.pocjavauno.gui.GUIPrincipal;
import com.mycompany.pocjavauno.model.Motocicleta;
import com.mycompany.pocjavauno.model.Concesionario;
import com.mycompany.pocjavauno.servicios.ServicioMotocicleta;
import static com.mycompany.pocjavauno.servicios.ServicioMotocicleta.NOM_ARCHIVO_MOTOCICLETA;
import static com.mycompany.pocjavauno.servicios.ServicioMotocicleta.formatString;
import java.io.RandomAccessFile;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JOptionPane;
import org.bson.Document;
import org.bson.conversions.Bson;

/**
 *
 * @author danip
 */
public class ServicioConcesionario {

    private static Connection conn = null;
    private static Statement stmt = null;
    private static ResultSet rs = null;

    public static final String NOM_ARCHIVO_CONCESIONARIO = "data//concesionario.txt";

    public static List<Concesionario> listarConcesionarios() {
        List<Concesionario> concesionarios = new ArrayList<>();

        try {
            MongoDatabase db = DatabaseConnection.getDatabase();
            MongoCollection<Document> coleccion = db.getCollection("Concesionarios");

            for (Document docConce : coleccion.find()) {
                String nit = docConce.getString("nit");
                String razonSocial = docConce.getString("razonSocial");
                boolean propio = docConce.getBoolean("tallerPropio");
                int empleados = docConce.getInteger("empleados");
                String estado = docConce.getString("estado");

                Concesionario conce = new Concesionario(nit, razonSocial, propio, empleados, estado);
                concesionarios.add(conce);
            }

        } catch (Exception ex) {
            System.err.println("Error al listar concesionarios en MongoDB: " + ex.getMessage());
            ex.printStackTrace();
        }

        return concesionarios;
    }

    public static boolean grabarConcesionario(Concesionario conce) {
        if (conce.getEmpleados() < 0) {
            return false;
        }
        try {

            MongoDatabase db = DatabaseConnection.getDatabase();

            MongoCollection<Document> coleccion = db.getCollection("Concesionarios");

            IndexOptions opcionesUnicas = new IndexOptions().unique(true);
            coleccion.createIndex(new Document("nit", 1), opcionesUnicas);

            Document doc = new Document("nit", conce.getNit())
                    .append("razonSocial", conce.getRazonSocial())
                    .append("tallerPropio", conce.isPropio())
                    .append("empleados", conce.getEmpleados())
                    .append("estado", conce.getEstado());

            coleccion.insertOne(doc);

            return true;

        } catch (MongoWriteException e) {

            if (e.getError().getCode() == 11000) {
                return false;
            } else {
                System.err.println("Error de escritura en MongoDB: " + e.getMessage());
            }
            return false;

        } catch (Exception e) {
            return false;
        }
    }

    public static Concesionario buscarConcesionario(String buscarNit) {
        Concesionario concesionario = null;

        try {

            MongoDatabase db = DatabaseConnection.getDatabase();
            MongoCollection<Document> colConcesionarios = db.getCollection("Concesionarios");

            Document docConce = colConcesionarios.find(Filters.eq("nit", buscarNit.trim())).first();

            if (docConce != null) {
                String nit = docConce.getString("nit");
                String razonSocial = docConce.getString("razonSocial");
                boolean propio = docConce.getBoolean("tallerPropio");
                int empleados = docConce.getInteger("empleados");
                String estado = docConce.getString("estado");
                concesionario = new Concesionario(nit, razonSocial, propio, empleados, estado);
            }

        } catch (Exception ex) {
            System.err.println("Error al buscar el concesionario en MongoDB: " + ex.getMessage());
            ex.printStackTrace();
        }
        return concesionario;
    }

    public static boolean actualizarConcesionario(String nitAct, String razonSocialAct, boolean propioAct, int empleadosAct) {
        if (empleadosAct < 0) {
            return false;
        }
        try {

            MongoDatabase db = DatabaseConnection.getDatabase();
            MongoCollection<Document> coleccion = db.getCollection("Concesionarios");

            Bson filtro = Filters.eq("nit", nitAct.trim());

            Bson modificaciones = Updates.combine(
                    Updates.set("razonSocial", razonSocialAct),
                    Updates.set("tallerPropio", propioAct),
                    Updates.set("empleados", empleadosAct)
            );

            UpdateResult resultado = coleccion.updateOne(filtro, modificaciones);

            if (resultado.getModifiedCount() > 0) {
                System.out.println("Concesionario con NIT " + nitAct + " actualizado correctamente.");
                return true;
            } else {
                System.out.println("No se realizaron cambios (el NIT no existe o los datos eran idénticos).");
                return false;
            }

        } catch (Exception ex) {
            System.err.println("Error al actualizar el concesionario en MongoDB: " + ex.getMessage());
            ex.printStackTrace();
            return false;
        }
    }

    public static boolean eliminarConcesionario(String eliminarNit) {
        try {

            MongoDatabase db = DatabaseConnection.getDatabase();
            MongoCollection<Document> coleccion = db.getCollection("Concesionarios");

            Bson filtro = Filters.eq("nit", eliminarNit.trim());

            Bson modificacion = Updates.set("estado", " IN ");

            UpdateResult resultado = coleccion.updateOne(filtro, modificacion);

            if (resultado.getModifiedCount() > 0) {
                System.out.println("Concesionario con NIT " + eliminarNit + " deshabilitado (borrado lógico) correctamente.");
                return true;
            } else {
                System.out.println("No se pudo deshabilitar (el NIT no existe o ya estaba inactivo).");
                return false;
            }

        } catch (Exception ex) {
            System.err.println("Error al realizar el borrado lógico en MongoDB: " + ex.getMessage());
            ex.printStackTrace();
            return false;
        }
    }

    public static String formatString(String cad, int tam) {
        if (cad.length() < tam) {
            cad = cad + " ".repeat(tam - cad.length());
        } else {
            cad = cad.substring(0, tam);
        }

        return cad;
    }

}
