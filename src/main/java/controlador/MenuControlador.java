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
    private final ObservableList<Producto> resultadosBusqueda =
            FXCollections.observableArrayList();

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
    private ListView<Producto> listViewResBusqueda;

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

        tblContenido.getSelectionModel().selectedItemProperty().addListener(
                (obs, anterior, seleccionado) -> {
                    if (seleccionado != null) {
                        cargarEnFormulario(seleccionado);
                    }
                });

        cboBusquedaDetalle.getItems().addAll(
                "Todos", "Con gas", "Sin gas", "Animal", "Vegetal", "Otro");
        cboBusquedaDetalle.setValue("Todos");

        listViewResBusqueda.setItems(resultadosBusqueda);

        // Buscar automáticamente cada vez que cambie algo
        txtBusquedaNombre.textProperty().addListener((obs, anterior, nuevo) -> buscar());
        txtBusquedaMarca.textProperty().addListener((obs, anterior, nuevo) -> buscar());
        cboBusquedaDetalle.setOnAction(e -> buscar());

        buscar();   // muestra todo al abrir

        actualizarCamposPorTipo();
    }

    @FXML
    void btnAgregar(ActionEvent event) {
        if (tblContenido.getSelectionModel().getSelectedItem() != null) {
            mostrarError("Hay un producto seleccionado. Pulsa Cancelar para ingresar uno nuevo.");
            return;
        }
        try {
            String tipo = cboTipoProducto.getValue();
            if (tipo == null) {
                mostrarError("Debes elegir el tipo de producto.");
                return;
            }

            Producto producto = crearProductoDesdeFormulario(siguienteId, tipo);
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
        Producto seleccionado = tblContenido.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un producto de la tabla para borrarlo.");
            return;
        }

        boolean confirmado = confirmar("¿Eliminar \"" + seleccionado.getNombre()
                + "\" (" + seleccionado.getMarca() + ")?");
        if (!confirmado) {
            return;
        }

        boolean eliminado = gestor.eliminarProducto(seleccionado.getId());
        if (!eliminado) {
            mostrarError("No se encontró el producto para eliminarlo.");
            return;
        }

        actualizarTabla();
        limpiarFormulario();
    }

    @FXML
    void btnEditar(ActionEvent event) {
        Producto seleccionado = tblContenido.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un producto de la tabla para editarlo.");
            return;
        }

        try {
            // 1) Probar: crear un producto temporal con los datos nuevos.
            //    Si algo es inválido, falla aquí y el original queda intacto.
            Producto nuevo = crearProductoDesdeFormulario(
                    seleccionado.getId(), seleccionado.getTipo());

            // 2) Copiar los datos ya validados al producto original
            seleccionado.setNombre(nuevo.getNombre());
            seleccionado.setMarca(nuevo.getMarca());
            seleccionado.setFechaElaboracion(nuevo.getFechaElaboracion());
            seleccionado.setCantidad(nuevo.getCantidad());
            seleccionado.setConsumoMensual(nuevo.getConsumoMensual());

            if (seleccionado instanceof Liquido liquidoOriginal
                    && nuevo instanceof Liquido liquidoNuevo) {
                liquidoOriginal.setConGas(liquidoNuevo.isConGas());
            } else if (seleccionado instanceof Congelado congeladoOriginal
                    && nuevo instanceof Congelado congeladoNuevo) {
                congeladoOriginal.setOrigen(congeladoNuevo.getOrigen());
            }

            actualizarTabla();
            limpiarFormulario();

        } catch (NumberFormatException e) {
            mostrarError("Cantidad y consumo mensual deben ser números enteros.");
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
        }
    }
    @FXML
    void btnCancelar(ActionEvent event) {
        limpiarFormulario();
    }

    @FXML
    void btnLimpiarBusqueda(ActionEvent event) {
        txtBusquedaNombre.clear();
        txtBusquedaMarca.clear();
        cboBusquedaDetalle.setValue("Todos");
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

    private boolean confirmar(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle("Confirmar");
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        return alerta.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }

    private Producto crearProductoDesdeFormulario(int id, String tipo) {
        String nombre = txtNombre.getText();
        String marca = txtMarca.getText();
        LocalDate fecha = dateFechaElaboracion.getValue();
        int cantidad = Integer.parseInt(txtCantidad.getText().trim());
        int consumo = Integer.parseInt(txtConsumoMensual.getText().trim());

        if (tipo.equals("Liquido")) {
            return new Liquido(id, nombre, marca, fecha,
                    cantidad, consumo, checkGasificado.isSelected());
        } else {
            return new Congelado(id, nombre, marca, fecha,
                    cantidad, consumo, cboOrigen.getValue());
        }
    }
    private void limpiarFormulario() {
        tblContenido.getSelectionModel().clearSelection();
        cboTipoProducto.setDisable(false);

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
        buscar();
    }

    private void cargarEnFormulario(Producto p) {
        cboTipoProducto.setValue(p.getTipo());
        actualizarCamposPorTipo();
        cboTipoProducto.setDisable(true);      // el tipo no se puede cambiar al editar

        txtNombre.setText(p.getNombre());
        txtMarca.setText(p.getMarca());
        dateFechaElaboracion.setValue(p.getFechaElaboracion());
        txtCantidad.setText(String.valueOf(p.getCantidad()));
        txtConsumoMensual.setText(String.valueOf(p.getConsumoMensual()));

        if (p instanceof Liquido liquido) {
            checkGasificado.setSelected(liquido.isConGas());
        } else if (p instanceof Congelado congelado) {
            cboOrigen.setValue(congelado.getOrigen());
        }

    }
    private void buscar() {
        String detalle = cboBusquedaDetalle.getValue();
        if (detalle == null || detalle.equals("Todos")) {
            detalle = "";   // vacío significa "no filtrar por detalle"
        }

        resultadosBusqueda.setAll(gestor.buscarProducto(
                txtBusquedaNombre.getText(),
                txtBusquedaMarca.getText(),
                detalle));
    }
}

