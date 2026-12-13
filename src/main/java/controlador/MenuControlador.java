package controlador;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.ListView;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class MenuControlador {

    @FXML
    public void initialize(){
        System.out.println("Controlador cargado");
    }

    @FXML
    private ComboBox<?> cboBusquedaDetalle;

    @FXML
    private ComboBox<?> cboOrigen;

    @FXML
    private ComboBox<?> cboTipoProducto;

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

