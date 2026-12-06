package com.infinitygym.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Patrón Singleton para gestionar la conexión segura a MySQL (puerto 3306, BD proyecto_gimnasio_bd).
 */
public final class ConexionBD {

    private static ConexionBD instancia;

    private String host = "localhost";
    private String port = "3306";
    private String dbName = "proyecto_gimnasio_bd";
    private String user = "root";
    private String password = "";
    private String params = "useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Tegucigalpa&characterEncoding=UTF-8";

    private ConexionBD() {
        cargarConfiguracion();
    }

    public static synchronized ConexionBD getInstancia() {
        if (instancia == null) {
            instancia = new ConexionBD();
        }
        return instancia;
    }

    private void cargarConfiguracion() {
        Properties props = new Properties();
        try (InputStream is = getClass().getResourceAsStream("/config/db.properties")) {
            if (is != null) {
                props.load(is);
                this.host = props.getProperty("db.host", host).trim();
                this.port = props.getProperty("db.port", port).trim();
                this.dbName = props.getProperty("db.name", dbName).trim();
                this.user = props.getProperty("db.user", user).trim();
                this.password = props.getProperty("db.password", password);
                this.params = props.getProperty("db.params", params).trim();
            }
        } catch (IOException e) {
            System.err.println("No se pudo cargar /config/db.properties: " + e.getMessage());
        }
    }

    public synchronized void actualizarCredenciales(String host, String port, String dbName, String user, String password) {
        if (host != null && !host.isBlank()) this.host = host.trim();
        if (port != null && !port.isBlank()) this.port = port.trim();
        if (dbName != null && !dbName.isBlank()) this.dbName = dbName.trim();
        if (user != null) this.user = user.trim();
        if (password != null) this.password = password;
    }

    public String getUrl() {
        return String.format("jdbc:mysql://%s:%s/%s?%s", host, port, dbName, params);
    }

    public Connection getConexion() throws SQLException {
        return DriverManager.getConnection(getUrl(), user, password);
    }

    public boolean probarConexion() {
        try (Connection conn = getConexion()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }

    public String getHost() { return host; }
    public String getPort() { return port; }
    public String getDbName() { return dbName; }
    public String getUser() { return user; }
}
