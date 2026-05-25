/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.pocjavauno.servicios;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mycompany.pocjavauno.data.DatabaseConnection;
import com.mycompany.pocjavauno.gui.GUIPrincipal;
import com.mycompany.pocjavauno.model.Concesionario;
import com.mycompany.pocjavauno.model.Motocicleta;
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
import com.mongodb.MongoWriteException;
import com.mongodb.client.FindIterable;
import com.mongodb.client.model.Accumulators;
import com.mongodb.client.model.Aggregates;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.IndexOptions;
import com.mongodb.client.model.Updates;
import com.mongodb.client.result.UpdateResult;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import org.bson.conversions.Bson;
import org.bson.types.ObjectId;
import com.mongodb.client.FindIterable;

/**
 *
 * @author Unibague
 */
public class ServicioMotocicleta {

    private static Connection conn = null;
    private static Statement stmt = null;
    private static ResultSet rs = null;

    public static final String NOM_ARCHIVO_MOTOCICLETA = "data//motocicleta.txt";

    public static List<Motocicleta> listarMotocicletas() {
        List<Motocicleta> motocicletas = new ArrayList<>();

        try {
            MongoDatabase db = DatabaseConnection.getDatabase();
            MongoCollection<Document> colMotocicletas = db.getCollection("Motocicletas");
            MongoCollection<Document> colConcesionarios = db.getCollection("Concesionarios");

            Map<ObjectId, String> mapaConcesionarios = new HashMap<>();
            for (Document docConce : colConcesionarios.find()) {
                mapaConcesionarios.put(docConce.getObjectId("_id"), docConce.getString("nit"));
            }

            FindIterable<Document> cursor = colMotocicletas.find();

            for (Document docMoto : cursor) {
                String placa = docMoto.getString("placa");
                String referencia = docMoto.getString("referencia");
                String color = docMoto.getString("color");
                int cilindraje = docMoto.getInteger("cilindraje");
                double precio = docMoto.getDouble("precio");
                boolean impuesto = docMoto.getBoolean("impuesto");
                String estado = docMoto.getString("estado");

                ObjectId concesionarioId = docMoto.getObjectId("nit");
                String nit = "";
                if (concesionarioId != null && mapaConcesionarios.containsKey(concesionarioId)) {
                    nit = mapaConcesionarios.get(concesionarioId);
                }

                Motocicleta moto = new Motocicleta(placa, referencia, color, cilindraje, precio, impuesto, estado, nit);
                motocicletas.add(moto);
            }

        } catch (Exception ex) {

            ex.printStackTrace();
        }

        return motocicletas;
    }

    public static boolean grabarMotocicleta(Motocicleta moto) {
        
        if (moto.getCilindraje() < 0 || moto.getPrecio() < 0){
            return false;
        }

        try {

            MongoDatabase db = DatabaseConnection.getDatabase();
            MongoCollection<Document> colConcesionarios = db.getCollection("Concesionarios");

            Document conceEncontrado = colConcesionarios.find(Filters.eq("nit", moto.getNit())).first();

            if (conceEncontrado == null) {
                System.err.println("ERROR: El concesionario con NIT " + moto.getNit() + " no existe.");
                return false;
            }
            String estadoConce = conceEncontrado.getString("estado");
            if (estadoConce != null && estadoConce.equals(" IN ")) {
                System.err.println("No se puede registrar la moto: El concesionario está inactivo (IN).");
                return false;
            }
            ObjectId concesionarioId = conceEncontrado.getObjectId("_id");

            // 2. Obtener la colección "Motocicletas"
            MongoCollection<Document> coleccion = db.getCollection("Motocicletas");

            // 3. Configurar el índice único para la placa
            // Esto asegura que MongoDB Compass lo vea como un índice y bloquee duplicados
            IndexOptions opcionesUnicas = new IndexOptions().unique(true);
            coleccion.createIndex(new Document("placa", 1), opcionesUnicas);

            // 4. Crear el documento con los datos del objeto Motocicleta
            Document doc = new Document("placa", moto.getPlaca())
                    .append("referencia", moto.getReferencia())
                    .append("color", moto.getColor())
                    .append("cilindraje", moto.getCilindraje())
                    .append("precio", moto.getPrecio())
                    .append("impuesto", moto.isImpuesto())
                    .append("estado", moto.getEstado())
                    .append("nit", concesionarioId);

            // 5. Insertar el documento en la colección
            coleccion.insertOne(doc);

            System.out.println("Motocicleta insertada correctamente. Placa: " + moto.getPlaca());
            return true;

        } catch (MongoWriteException e) {
            // El código 11000 indica que se intentó insertar una llave duplicada (la placa)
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

    public static Motocicleta buscarMoto(String placaBuscar) {
        Motocicleta moto = null;

        try {

            MongoDatabase db = DatabaseConnection.getDatabase();
            MongoCollection<Document> colMotocicletas = db.getCollection("Motocicletas");

            Document docMoto = colMotocicletas.find(Filters.eq("placa", placaBuscar.trim())).first();

            if (docMoto != null) {
                String placa = docMoto.getString("placa");
                String referencia = docMoto.getString("referencia");
                String color = docMoto.getString("color");
                int cilindraje = docMoto.getInteger("cilindraje");
                double precio = docMoto.getDouble("precio");
                boolean impuesto = docMoto.getBoolean("impuesto");
                String estado = docMoto.getString("estado");

                ObjectId concesionarioId = docMoto.getObjectId("nit");
                String nit = "";

                if (concesionarioId != null) {
                    MongoCollection<Document> colConcesionarios = db.getCollection("Concesionarios");
                    Document docConce = colConcesionarios.find(Filters.eq("_id", concesionarioId)).first();
                    if (docConce != null) {
                        nit = docConce.getString("nit");
                    }
                }
                moto = new Motocicleta(placa, referencia, color, cilindraje, precio, impuesto, estado, nit);
            }

        } catch (Exception ex) {
            System.err.println("Error al buscar la motocicleta en MongoDB: " + ex.getMessage());
            ex.printStackTrace();
        }

        return moto;
    }

    public static boolean actualizarMoto(String placaAct, String referenciaAct, String colorAct, int cilindrajeAct, double precioAct, boolean impuestoAct, String nitAct) {
         if (cilindrajeAct < 0 || precioAct < 0){
            return false;
        }
        
        
        try {

            MongoDatabase db = DatabaseConnection.getDatabase();

            MongoCollection<Document> colConcesionarios = db.getCollection("Concesionarios");
            Document conceEncontrado = colConcesionarios.find(Filters.eq("nit", nitAct.trim())).first();

            if (conceEncontrado == null) {
                System.err.println("ERROR: El concesionario con NIT " + nitAct + " no existe. No se puede trasladar la moto.");
                return false;
            }

            ObjectId nuevoConcesionarioId = conceEncontrado.getObjectId("_id");

            MongoCollection<Document> colMotocicletas = db.getCollection("Motocicletas");
            Bson filtro = Filters.eq("placa", placaAct.trim());

            Bson modificaciones = Updates.combine(
                    Updates.set("referencia", referenciaAct),
                    Updates.set("color", colorAct),
                    Updates.set("cilindraje", cilindrajeAct),
                    Updates.set("precio", precioAct),
                    Updates.set("impuesto", impuestoAct),
                    Updates.set("concesionarioId", nuevoConcesionarioId)
            );

            UpdateResult resultado = colMotocicletas.updateOne(filtro, modificaciones);

            if (resultado.getModifiedCount() > 0) {
                System.out.println("Motocicleta con placa " + placaAct + " actualizada correctamente.");
                return true;
            } else {
                System.out.println("No se realizaron cambios (la placa no existe o los datos ingresados eran idénticos).");
                return false;
            }

        } catch (Exception ex) {
            System.err.println("Error al actualizar la motocicleta en MongoDB: " + ex.getMessage());
            ex.printStackTrace();
            return false;
        }
    }

    public static boolean eliminarMoto(String eliminarPlaca) {
        try {
            MongoDatabase db = DatabaseConnection.getDatabase();
            MongoCollection<Document> coleccion = db.getCollection("Motocicletas");

            Bson filtro = Filters.eq("placa", eliminarPlaca.trim());
            Bson modificacion = Updates.set("estado", " IN ");

            UpdateResult resultado = coleccion.updateOne(filtro, modificacion);

            return resultado.getModifiedCount() > 0;

        } catch (Exception ex) {
            System.err.println("Error al eliminar la motocicleta: " + ex.getMessage());
            ex.printStackTrace();
            return false;
        }
    }

    public static double sumatoriaPrecios() {
        double sumatoria = 0;
        try {
            MongoDatabase db = DatabaseConnection.getDatabase();
            MongoCollection<Document> coleccion = db.getCollection("Motocicletas");

            Document resultado = coleccion.aggregate(Arrays.asList(
                    Aggregates.group(null, Accumulators.sum("totalPrecio", "$precio"))
            )).first();

            if (resultado != null && resultado.get("totalPrecio") != null) {
                sumatoria = resultado.getDouble("totalPrecio");
            }

        } catch (Exception ex) {
            System.err.println("Error al calcular la sumatoria de precios: " + ex.getMessage());
            ex.printStackTrace();
        }
        return sumatoria;
    }

    public static String formatString(String cad, int tam) {
        if (cad.length() < tam) {
            cad = cad + " ".repeat(tam - cad.length());
        } else {
            cad = cad.substring(0, tam);
        }

        return cad;
    }

    public static int contarMotosPorNit(String nitMoto) {
        int contador = 0;

        try {
            MongoDatabase db = DatabaseConnection.getDatabase();

            MongoCollection<Document> colConcesionarios = db.getCollection("Concesionarios");
            Document conceEncontrado = colConcesionarios.find(Filters.eq("nit", nitMoto.trim())).first();

            if (conceEncontrado != null) {
                ObjectId concesionarioId = conceEncontrado.getObjectId("_id");
                MongoCollection<Document> colMotocicletas = db.getCollection("Motocicletas");

                long total = colMotocicletas.countDocuments(Filters.eq("nit", concesionarioId));

                contador = (int) total;
            }

        } catch (Exception ex) {
            System.err.println("Error al contar motocicletas en MongoDB: " + ex.getMessage());
            ex.printStackTrace();
        }

        return contador;
    }

    public static boolean actualizarNit(String nitAct, String placaAct) {
        try {
            MongoDatabase db = DatabaseConnection.getDatabase();

            MongoCollection<Document> colConcesionarios = db.getCollection("Concesionarios");
            Document conceEncontrado = colConcesionarios.find(Filters.eq("nit", nitAct.trim())).first();

            if (conceEncontrado == null) {
                return false;
            }

            ObjectId nuevoConcesionarioId = conceEncontrado.getObjectId("_id");

            MongoCollection<Document> colMotocicletas = db.getCollection("Motocicletas");
            Bson filtro = Filters.eq("placa", placaAct.trim());
            Bson modificacion = Updates.set("nit", nuevoConcesionarioId);

            UpdateResult resultado = colMotocicletas.updateOne(filtro, modificacion);

            return resultado.getModifiedCount() > 0;

        } catch (Exception ex) {

            ex.printStackTrace();
            return false;
        }
    }
}
