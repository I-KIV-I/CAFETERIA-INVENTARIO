
package inventario.modelo;

import java.time.LocalDate;

public class Liquido extends Producto {

    // atributo propio

    private boolean conGas;


    // constructor

    public Liquido(int id, String nombre, String marca,
                   LocalDate fechaElaboracion, int cantidad,
                   int consumoMensual, boolean conGas) {

        super(id, nombre, marca, fechaElaboracion,
                cantidad, consumoMensual);

        this.conGas = conGas;
    }


    // getter y setter

    public boolean isConGas() {
        return conGas;
    }

    public void setConGas(boolean conGas) {
        this.conGas = conGas;
    }


    // metodos c/override

    @Override
    public String getTipo() {
        return "Liquido";
    }

    @Override
    public String obtenerDetalle() {
        if (conGas) {
            return "Con gas";
        } else {
            return "Sin gas";
        }
    }
}
