package inventario.modelo;

import java.time.LocalDate;

    public abstract class Producto implements Inventariable {

        // atributos

        private int id;
        private String nombre;
        private String marca;
        private LocalDate fechaElaboracion;
        private int cantidad;
        private int consumoMensual;


        // constructor

        public Producto(int id, String nombre, String marca,
                        LocalDate fechaElaboracion, int cantidad,
                        int consumoMensual) {

            setId(id);
            setNombre(nombre);
            setMarca(marca);
            setFechaElaboracion(fechaElaboracion);
            setCantidad(cantidad);
            setConsumoMensual(consumoMensual);
        }



        // getters y setters

        public int getId() {
            return id;
        }

        public void setId(int id) {
            if (id < 0) {
                throw new IllegalArgumentException(
                        "El ID no puede ser negativo");
            }
            this.id = id;
        }


        public String getNombre() {
            return nombre;
        }

        public void setNombre(String nombre) {
            if (nombre == null || nombre.isBlank()) {
                throw new IllegalArgumentException(
                        "El nombre no puede estar vacio");
            }
            this.nombre = nombre;
        }


        public String getMarca() {
            return marca;
        }

        public void setMarca(String marca) {
            if (marca == null || marca.isBlank()) {
                throw new IllegalArgumentException(
                        "La marca no puede estar vacia");
            }
            this.marca = marca;
        }


        public LocalDate getFechaElaboracion() {
            return fechaElaboracion;
        }

        public void setFechaElaboracion(LocalDate fechaElaboracion) {
            if (fechaElaboracion == null ||
                    fechaElaboracion.isAfter(LocalDate.now())) {
                throw new IllegalArgumentException(
                        "La fecha de elaboracion no es valida");
            }
            this.fechaElaboracion = fechaElaboracion;
        }


        public int getCantidad() {
            return cantidad;
        }

        public void setCantidad(int cantidad) {
            if (cantidad < 0) {
                throw new IllegalArgumentException(
                        "La cantidad no puede ser negativa");
            }
            this.cantidad = cantidad;
        }


        public int getConsumoMensual() {
            return consumoMensual;
        }

        public void setConsumoMensual(int consumoMensual) {
            if (consumoMensual < 0) {
                throw new IllegalArgumentException(
                        "El consumo mensual no puede ser negativo");
            }
            this.consumoMensual = consumoMensual;
        }


        // metodos abstractos

        public abstract String getTipo();

        public abstract String obtenerDetalle();


        // estado del stock

        public String obtenerEstadoStock() {
            if (cantidad == 0) {
                return "Sin stock";
            } else if (cantidad < 10) {
                return "Stock bajo";
            } else {
                return "Disponible";
            }
        }


        // meter la interfaz

        @Override
        public boolean necesitaReposicion() {
            return cantidad < consumoMensual;
        }


        // to string

        @Override
        public String toString() {
            return "ID: " + id +
                    ", Nombre: " + nombre +
                    ", Marca: " + marca +
                    ", Fecha de elaboracion: " + fechaElaboracion +
                    ", Cantidad: " + cantidad +
                    ", Consumo mensual: " + consumoMensual +
                    ", Tipo: " + getTipo() +
                    ", Detalle: " + obtenerDetalle() +
                    ", Estado: " + obtenerEstadoStock() +
                    ", Necesita reposicion: " + necesitaReposicion();
        }
    }



