package co.saborgourmet.conexion;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Administra la conexión a la base de datos MySQL.
 *
 * Patrón de diseño aplicado: SINGLETON — garantiza una única instancia
 * responsable de leer la configuración y entregar conexiones JDBC,
 * evitando múltiples lecturas de configuración y centralizando el
 * manejo de credenciales.
 *
 * La configuración se externaliza en /WEB-INF/classes/db.properties
 * para separar el código de los datos de ambiente (buenas prácticas,
 * 12-factor: config fuera del código fuente).
 *
 * Capa: Persistencia / Infraestructura
 */
public final class ConexionBD {

    private static final Logger LOG = Logger.getLogger(ConexionBD.class.getName());
    private static ConexionBD instancia;

    private String url;
    private String usuario;
    private String password;
    private String driver;

    private ConexionBD() {
        cargarConfiguracion();
    }

    /** Punto de acceso único a la instancia (Singleton clásico con doble verificación). */
    public static synchronized ConexionBD getInstancia() {
        if (instancia == null) {
            instancia = new ConexionBD();
        }
        return instancia;
    }

    private void cargarConfiguracion() {
        Properties props = new Properties();
        try (InputStream in = getClass().getClassLoader().getResourceAsStream("db.properties")) {
            if (in == null) {
                throw new IllegalStateException("No se encontró db.properties en el classpath");
            }
            props.load(in);
            this.driver = props.getProperty("db.driver", "com.mysql.cj.jdbc.Driver");
            this.url = props.getProperty("db.url");
            this.usuario = props.getProperty("db.user");
            this.password = props.getProperty("db.password");
            Class.forName(this.driver);
        } catch (Exception e) {
            LOG.log(Level.SEVERE, "Error cargando configuración de base de datos", e);
            throw new RuntimeException("No fue posible inicializar la conexión a la BD", e);
        }
    }

    /**
     * Entrega una nueva conexión JDBC. Se retorna una conexión nueva por
     * cada llamado (no se comparte la misma Connection entre hilos);
     * el patrón Singleton aplica a la fábrica de configuración, no al
     * objeto Connection, que no es thread-safe.
     */
    public Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(url, usuario, password);
    }
}
