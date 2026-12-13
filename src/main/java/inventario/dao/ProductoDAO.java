package inventario.dao;

import inventario.modelo.Producto;
import java.util.ArrayList;
import java.sql.SQLException;

public interface ProductoDAO {

    // registrar producto
    void registrarProducto(Producto producto) throws SQLException;

    // listar productos
    ArrayList<Producto> listarProductos() throws SQLException;

    // actualizar producto
    boolean actualizarProducto(Producto producto) throws SQLException;

    // eliminar producto
    boolean eliminarProducto(int id) throws SQLException;
}