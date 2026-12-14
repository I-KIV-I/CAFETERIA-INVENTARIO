package inventario.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class ConexionBD {

    private static final String URL_SERVIDOR =
            "jdbc:mysql://localhost:3306/";

    private static final String URL =
            "jdbc:mysql://localhost:3306/cafeteria";

    private static final String USUARIO = "root";
    private static final String CLAVE = "";

    public static Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }

    public static void crearBaseSiNoExiste() throws SQLException {

        try (Connection conexion = DriverManager.getConnection(
                URL_SERVIDOR, USUARIO, CLAVE);
             Statement stmt = conexion.createStatement()) {

            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS cafeteria");
        }
    }

    public static void crearTablas() throws SQLException {

        try (Connection conexion = obtenerConexion();
             Statement stmt = conexion.createStatement()) {

            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS producto (
                    id_producto INT AUTO_INCREMENT PRIMARY KEY,
                    nombre VARCHAR(60) NOT NULL,
                    marca VARCHAR(50) NOT NULL,
                    fecha_elaboracion DATE NOT NULL,
                    cantidad INT NOT NULL CHECK (cantidad >= 0),
                    consumo_mensual INT NOT NULL CHECK (consumo_mensual >= 0),
                    tipo VARCHAR(15) NOT NULL
                        CHECK (tipo IN ('Liquido', 'Congelado'))
                )
                """);

            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS liquido (
                    id_producto INT PRIMARY KEY,
                    con_gas BOOLEAN NOT NULL,
                    CONSTRAINT fk_liquido_producto
                        FOREIGN KEY (id_producto)
                        REFERENCES producto(id_producto)
                        ON DELETE CASCADE
                )
                """);

            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS congelado (
                    id_producto INT PRIMARY KEY,
                    origen VARCHAR(50) NOT NULL,
                    CONSTRAINT fk_congelado_producto
                        FOREIGN KEY (id_producto)
                        REFERENCES producto(id_producto)
                        ON DELETE CASCADE
                )
                """);
        }
    }

}