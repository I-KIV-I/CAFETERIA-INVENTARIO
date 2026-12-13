
package inventario.modelo;

import java.util.ArrayList;

public class GestorInventario {

    // atributo

    private ArrayList<Producto> productos;


    // constructor

    public GestorInventario() {
        productos = new ArrayList<>();
    }


    // registrar producto

    public void registrarProducto(Producto producto) {
        if (producto == null) {
            throw new IllegalArgumentException(
                    "El producto no puede ser nulo");
        }

        productos.add(producto);
    }


    // eliminar producto

    public boolean eliminarProducto(int id) {

        for (Producto producto : productos) {

            if (producto.getId() == id) {

                productos.remove(producto);
                return true;
            }
        }

        return false;
    }

    // sobrecarga 1: nombre

    public ArrayList<Producto> buscarProducto(String nombre) {

        ArrayList<Producto> resultados = new ArrayList<>();

        for (Producto producto : productos) {

            if (nombre == null || nombre.isBlank() ||
                    producto.getNombre().toLowerCase()
                            .contains(nombre.toLowerCase())) {

                resultados.add(producto);
            }
        }

        return resultados;
    }


    // sobrecarga 2: nombre y marca

    public ArrayList<Producto> buscarProducto(
            String nombre, String marca) {

        ArrayList<Producto> resultados = new ArrayList<>();

        for (Producto producto : buscarProducto(nombre)) {

            if (marca == null || marca.isBlank() ||
                    producto.getMarca().toLowerCase()
                            .contains(marca.toLowerCase())) {

                resultados.add(producto);
            }
        }

        return resultados;
    }


    // sobrecarga 3: nombre, marca y detalle

    public ArrayList<Producto> buscarProducto(
            String nombre, String marca, String detalle) {

        ArrayList<Producto> resultados = new ArrayList<>();

        for (Producto producto : buscarProducto(nombre, marca)) {

            if (detalle == null || detalle.isBlank() ||
                    producto.obtenerDetalle()
                            .equalsIgnoreCase(detalle)) {

                resultados.add(producto);
            }
        }

        return resultados;
    }
}

