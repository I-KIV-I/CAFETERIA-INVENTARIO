
package inventario.modelo;

import java.time.LocalDate;

public class Congelado extends Producto {

    // atributo propio

    private String origen;


    // constructor

    public Congelado(int id, String nombre, String marca,
                     LocalDate fechaElaboracion, int cantidad,
                     int consumoMensual, String origen) {

        super(id, nombre, marca, fechaElaboracion,
                cantidad, consumoMensual);

        setOrigen(origen);
    }


    // getter y setter

    public String getOrigen() {
        return origen;
    }

    public void setOrigen(String origen) {
        if (origen == null || origen.isBlank()) {
            throw new IllegalArgumentException(
                    "El origen no puede estar vacio");
        }

        this.origen = origen;
    }


    // metodos c/override

    @Override
    public String getTipo() {
        return "Congelado";
    }

    @Override
    public String obtenerDetalle() {
        return origen;
    }
}
