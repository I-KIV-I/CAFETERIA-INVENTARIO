package inventario.dao;

import inventario.conexion.ConexionBD;
import inventario.modelo.Producto;
import inventario.modelo.Liquido;
import inventario.modelo.Congelado;

import java.sql.*;
import java.util.ArrayList;

public class ProductoDAOMySQL implements ProductoDAO {

    // registrar producto

    @Override
    public void registrarProducto(Producto producto) throws SQLException {

        if (producto == null) {
            throw new IllegalArgumentException(
                    "El producto no puede ser nulo");
        }

        if (!(producto instanceof Liquido) &&
                !(producto instanceof Congelado)) {
            throw new IllegalArgumentException(
                    "Tipo de producto no valido");
        }

        String sql = "INSERT INTO producto " +
                "(nombre, marca, fecha_elaboracion, cantidad, " +
                "consumo_mensual, tipo) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conexion = ConexionBD.obtenerConexion()) {

            conexion.setAutoCommit(false);

            try {
                int id;

                // insertar en la tabla producto

                try (PreparedStatement ps = conexion.prepareStatement(
                        sql, Statement.RETURN_GENERATED_KEYS)) {

                    ps.setString(1, producto.getNombre());
                    ps.setString(2, producto.getMarca());
                    ps.setDate(3, Date.valueOf(producto.getFechaElaboracion()));
                    ps.setInt(4, producto.getCantidad());
                    ps.setInt(5, producto.getConsumoMensual());
                    ps.setString(6, producto.getTipo());

                    ps.executeUpdate();

                    // recuperar ID generado

                    try (ResultSet rs = ps.getGeneratedKeys()) {

                        if (rs.next()) {
                            id = rs.getInt(1);
                        } else {
                            throw new SQLException(
                                    "No se pudo obtener el ID");
                        }
                    }
                }

                // insertar si es liquido

                if (producto instanceof Liquido liquido) {

                    String sqlLiquido = "INSERT INTO liquido " +
                            "(id_producto, con_gas) VALUES (?, ?)";

                    try (PreparedStatement ps =
                                 conexion.prepareStatement(sqlLiquido)) {

                        ps.setInt(1, id);
                        ps.setBoolean(2, liquido.isConGas());

                        ps.executeUpdate();
                    }
                }

                // insertar si es congelado

                else if (producto instanceof Congelado congelado) {

                    String sqlCongelado = "INSERT INTO congelado " +
                            "(id_producto, origen) VALUES (?, ?)";

                    try (PreparedStatement ps =
                                 conexion.prepareStatement(sqlCongelado)) {

                        ps.setInt(1, id);
                        ps.setString(2, congelado.getOrigen());

                        ps.executeUpdate();
                    }
                }

                conexion.commit();
                producto.setId(id);

            } catch (SQLException | RuntimeException e) {

                conexion.rollback();
                throw e;
            }
        }
    }

    // listar productos

    @Override
    public ArrayList<Producto> listarProductos() throws SQLException {

        ArrayList<Producto> productos = new ArrayList<>();

        String sql = "SELECT p.*, l.con_gas, c.origen " +
                "FROM producto p " +
                "LEFT JOIN liquido l ON p.id_producto = l.id_producto " +
                "LEFT JOIN congelado c ON p.id_producto = c.id_producto " +
                "ORDER BY p.id_producto";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Producto producto;

                if (rs.getString("tipo").equals("Liquido")) {

                    producto = new Liquido(
                            rs.getInt("id_producto"),
                            rs.getString("nombre"),
                            rs.getString("marca"),
                            rs.getDate("fecha_elaboracion").toLocalDate(),
                            rs.getInt("cantidad"),
                            rs.getInt("consumo_mensual"),
                            rs.getBoolean("con_gas")
                    );

                } else if (rs.getString("tipo").equals("Congelado")) {

                    producto = new Congelado(
                            rs.getInt("id_producto"),
                            rs.getString("nombre"),
                            rs.getString("marca"),
                            rs.getDate("fecha_elaboracion").toLocalDate(),
                            rs.getInt("cantidad"),
                            rs.getInt("consumo_mensual"),
                            rs.getString("origen")
                    );

                } else {
                    throw new SQLException("Tipo de producto desconocido");
                }

                productos.add(producto);
            }
        }

        return productos;
    }

    // actualizar producto

    @Override
    public boolean actualizarProducto(Producto producto) throws SQLException {

        if (producto == null) {
            throw new IllegalArgumentException(
                    "El producto no puede ser nulo");
        }

        if (!(producto instanceof Liquido) &&
                !(producto instanceof Congelado)) {
            throw new IllegalArgumentException(
                    "Tipo de producto no valido");
        }

        String sql = "UPDATE producto SET nombre = ?, marca = ?, " +
                "fecha_elaboracion = ?, cantidad = ?, " +
                "consumo_mensual = ? WHERE id_producto = ? AND tipo = ?";

        try (Connection conexion = ConexionBD.obtenerConexion()) {

            conexion.setAutoCommit(false);

            try {

                // actualizar tabla producto

                try (PreparedStatement ps =
                             conexion.prepareStatement(sql)) {

                    ps.setString(1, producto.getNombre());
                    ps.setString(2, producto.getMarca());
                    ps.setDate(3, Date.valueOf(producto.getFechaElaboracion()));
                    ps.setInt(4, producto.getCantidad());
                    ps.setInt(5, producto.getConsumoMensual());
                    ps.setInt(6, producto.getId());
                    ps.setString(7, producto.getTipo());

                    if (ps.executeUpdate() == 0) {
                        conexion.rollback();
                        return false;
                    }
                }

                // actualizar si es liquido

                if (producto instanceof Liquido liquido) {

                    String sqlLiquido = "UPDATE liquido SET con_gas = ? " +
                            "WHERE id_producto = ?";

                    try (PreparedStatement ps =
                                 conexion.prepareStatement(sqlLiquido)) {

                        ps.setBoolean(1, liquido.isConGas());
                        ps.setInt(2, producto.getId());

                        if (ps.executeUpdate() == 0) {
                            throw new SQLException("Liquido no encontrado");
                        }
                    }
                }

                // actualizar si es congelado

                else if (producto instanceof Congelado congelado) {

                    String sqlCongelado = "UPDATE congelado SET origen = ? " +
                            "WHERE id_producto = ?";

                    try (PreparedStatement ps =
                                 conexion.prepareStatement(sqlCongelado)) {

                        ps.setString(1, congelado.getOrigen());
                        ps.setInt(2, producto.getId());

                        if (ps.executeUpdate() == 0) {
                            throw new SQLException("Congelado no encontrado");
                        }
                    }
                }

                conexion.commit();
                return true;

            } catch (SQLException | RuntimeException e) {

                conexion.rollback();
                throw e;
            }
        }
    }

    // eliminar producto

    @Override
    public boolean eliminarProducto(int id) throws SQLException {

        String sql = "DELETE FROM producto WHERE id_producto = ?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, id);

            return ps.executeUpdate() > 0;
        }
    }

}