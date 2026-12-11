package cl.duoc.puntopixel.conexion;

import java.sql.*;

public class ConexionBD {
    // Valores locales como en AutoFix. Las variables de entorno tienen prioridad.
    private static final String URL = System.getenv().getOrDefault("PIXEL_URL",
            "jdbc:mysql://localhost:3306/puntopixel?connectTimeout=4000&socketTimeout=8000");
    private static final String USUARIO = System.getenv().getOrDefault("PIXEL_USER", "root");
    private static final String CLAVE = System.getenv().getOrDefault("PIXEL_PASS", "");

    private ConexionBD() {}

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }
}
