package controlador;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.ListView;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.Label;

public class MenuControlador {

    @FXML
    public void initialize(){
        System.out.println("Controlador cargado");
        cboTipoProducto.getItems().addAll("Liquido","Congelado");
        cboOrigen.getItems().addAll("Animal","Vegetal","Otro");
        cboTipoProducto.setOnAction(e -> actualizarCamposPorTipo());
        actualizarCamposPorTipo();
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
    private TableView<?> tblContenido;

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

}

