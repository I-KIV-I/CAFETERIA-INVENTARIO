package controlador;

import inventario.modelo.GestorInventario;
import inventario.modelo.Liquido;
import inventario.modelo.Producto;
import inventario.modelo.Congelado;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.time.LocalDate;

public class MenuControlador {

    private final GestorInventario gestor = new GestorInventario();
    private final ObservableList<Producto> listaProductos = FXCollections.observableArrayList();
    private int siguienteId = 1;

    @FXML
    public void initialize(){
        System.out.println("Controlador cargado");
        cboTipoProducto.getItems().addAll("Liquido","Congelado");
        cboOrigen.getItems().addAll("Animal","Vegetal","Otro");
        cboTipoProducto.setOnAction(e -> actualizarCamposPorTipo());

        colId.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getId()).asObject());
        colNombre.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNombre()));
        colMarca.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getMarca()));
        colFecha.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getFechaElaboracion().toString()));
        colStock.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().obtenerEstadoStock()));
        colCantidad.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getCantidad()).asObject());
        colConsumo.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getConsumoMensual()).asObject());
        colTipo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTipo()));
        colDetalle.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().obtenerDetalle()));
        colReposicion.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().necesitaReposicion() ? "Sí" : "No"));

        tblContenido.setItems(listaProductos);

        actualizarCamposPorTipo();

        listaProductos.add(new Liquido(1, "Agua mineral", "Cachantun",
                LocalDate.of(2026, 1, 10), 15, 30, true));
    }


    @FXML
    private ComboBox<String> cboBusquedaDetalle;

    @FXML
    private ComboBox<String> cboOrigen;

    @FXML
    private Label lblOrigen;

    @FXML
    private ComboBox<String> cboTipoProducto;

    @FXML
    private CheckBox checkGasificado;

    @FXML
    private DatePicker dateFechaElaboracion;

    @FXML
    private ListView<?> listViewResBusqueda;

    @FXML
    private TableView<Producto> tblContenido;
    @FXML
    private TableColumn<Producto, Integer> colId;
    @FXML
    private TableColumn<Producto, String>  colNombre;
    @FXML
    private TableColumn<Producto, String> colMarca;
    @FXML
    private TableColumn<Producto, String>  colFecha;
    @FXML
    private TableColumn<Producto, Integer> colCantidad;
    @FXML
    private TableColumn<Producto, Integer> colConsumo;
    @FXML
    private TableColumn<Producto, String>  colTipo;
    @FXML
    private TableColumn<Producto, String>  colDetalle;
    @FXML
    private TableColumn<Producto, String>  colReposicion;
    @FXML
    private TableColumn<Producto, String>  colStock;


    @FXML
    private TextField txtBusquedaMarca;

    @FXML
    private TextField txtBusquedaNombre;

    @FXML
    private TextField txtCantidad;

    @FXML
    private TextField txtConsumoMensual;

    @FXML
    private TextField txtMarca;

    @FXML
    private TextField txtNombre;

    @FXML
    void btnAgregar(ActionEvent event) {
        try {
            String tipo = cboTipoProducto.getValue();
            if (tipo == null) {
                mostrarError("Debes elegir el tipo de producto.");
                return;
            }

            // 1) Leer los campos comunes
            String nombre = txtNombre.getText();
            String marca = txtMarca.getText();
            LocalDate fecha = dateFechaElaboracion.getValue();
            int cantidad = Integer.parseInt(txtCantidad.getText().trim());
            int consumo = Integer.parseInt(txtConsumoMensual.getText().trim());

            // 2) Crear el objeto según el tipo
            Producto producto;
            if (tipo.equals("Liquido")) {
                producto = new Liquido(siguienteId, nombre, marca, fecha,
                        cantidad, consumo, checkGasificado.isSelected());
            } else {
                producto = new Congelado(siguienteId, nombre, marca, fecha,
                        cantidad, consumo, cboOrigen.getValue());
            }

            // 3) Guardar, refrescar y limpiar
            gestor.registrarProducto(producto);
            siguienteId++;
            actualizarTabla();
            limpiarFormulario();

        } catch (NumberFormatException e) {
            mostrarError("Cantidad y consumo mensual deben ser números enteros.");
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    void btnBorrar(ActionEvent event) {

    }

    @FXML
    void btnEditar(ActionEvent event) {

    }

    @FXML
    void btnLimpiarBusqueda(ActionEvent event) {

    }

    private void actualizarCamposPorTipo() {
        String tipo = cboTipoProducto.getValue();   // lo que eligió el usuario (o null)

        boolean esLiquido = "Liquido".equals(tipo);
        boolean esCongelado = "Congelado".equals(tipo);

        checkGasificado.setDisable(!esLiquido);
        if(!esLiquido){
            checkGasificado.setSelected(false);
        }

        lblOrigen.setDisable(!esCongelado);
        cboOrigen.setDisable(!esCongelado);
        if (!esCongelado){
            cboOrigen.setValue(null);
        }


    }
    private void mostrarError(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle("Error");
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    private void limpiarFormulario() {
        cboTipoProducto.setValue(null);
        txtNombre.clear();
        txtMarca.clear();
        dateFechaElaboracion.setValue(null);
        txtCantidad.clear();
        txtConsumoMensual.clear();
        checkGasificado.setSelected(false);
        cboOrigen.setValue(null);
        actualizarCamposPorTipo();
    }

    private void actualizarTabla() {
        // buscarProducto("") devuelve todos los productos
        listaProductos.setAll(gestor.buscarProducto(""));
    }

}

