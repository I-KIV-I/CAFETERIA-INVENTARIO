package inventario.repository;

import inventario.conexion.ConexionBD;
import inventario.dao.ProductoDAO;
import inventario.modelo.GestorInventario;
import inventario.modelo.Producto;

import java.sql.SQLException;
import java.util.ArrayList;

public class ProductoRepository {

    private final ProductoDAO dao;
    private GestorInventario gestor = new GestorInventario();

    public ProductoRepository(ProductoDAO dao) {
        this.dao = dao;
    }

    // Crea la base y las tablas si no existen, y carga los productos
    public void inicializar() throws PersistenciaException {
        try {
            ConexionBD.crearBaseSiNoExiste();
            ConexionBD.crearTablas();
            recargar();
        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudo conectar con la base de datos.", e);
        }
    }

    public void registrar(Producto producto) throws PersistenciaException {
        try {
            dao.registrarProducto(producto);
            recargar();
        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudo registrar el producto.", e);
        }
    }

    public void actualizar(Producto producto) throws PersistenciaException {
        try {
            if (!dao.actualizarProducto(producto)) {
                throw new PersistenciaException(
                        "El producto ya no existe en la base de datos.");
            }
            recargar();
        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudo actualizar el producto.", e);
        }
    }

    public void eliminar(int id) throws PersistenciaException {
        try {
            if (!dao.eliminarProducto(id)) {
                throw new PersistenciaException(
                        "El producto ya no existe en la base de datos.");
            }
            recargar();
        } catch (SQLException e) {
            throw new PersistenciaException(
                    "No se pudo eliminar el producto.", e);
        }
    }

    // Consultas: se resuelven con el gestor, que ya está sincronizado
    public ArrayList<Producto> obtenerTodos() {
        return gestor.buscarProducto("");
    }

    public ArrayList<Producto> buscar(String nombre, String marca, String detalle) {
        return gestor.buscarProducto(nombre, marca, detalle);
    }

    // Vuelve a leer todo desde MySQL y reconstruye el gestor
    private void recargar() throws SQLException {
        GestorInventario nuevo = new GestorInventario();
        for (Producto producto : dao.listarProductos()) {
            nuevo.registrarProducto(producto);
        }
        gestor = nuevo;
    }
}