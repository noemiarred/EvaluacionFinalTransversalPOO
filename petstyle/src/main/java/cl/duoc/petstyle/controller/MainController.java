package cl.duoc.petstyle.controller;

import cl.duoc.petstyle.model.Bano;
import cl.duoc.petstyle.model.CortePelo;
import cl.duoc.petstyle.model.Dueno;
import cl.duoc.petstyle.model.Servicio;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.beans.PropertyEditorSupport;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class MainController {

    @FXML
    private Button btnCambiarEstado;

    @FXML
    private Button btnEditar;

    @FXML
    private Button btnEliminar;

    @FXML
    private Button btnNuevaReserva;

    @FXML
    private TableColumn<Servicio, String> colCodigo;

    @FXML
    private TableColumn<Servicio, String> colDueno;

    @FXML
    private TableColumn<Servicio, String> colEstado;

    @FXML
    private TableColumn<Servicio, String> colFecha;

    @FXML
    private TableColumn<Servicio, String> colHora;

    @FXML
    private TableColumn<Servicio, String> colMascota;

    @FXML
    private TableColumn<Servicio, String> colPrecioFinal;

    @FXML
    private TableColumn<Servicio, String> colServicio;

    @FXML
    private Label lblMensaje;

    @FXML
    private Label lblServiciosRegistrados;

    @FXML
    private Label lblTotalPrecio;

    @FXML
    private TableView<Servicio> tableReservas;

    @FXML
    private TextField txtBuscador;

    private ObservableList<Servicio> listaServiciosOriginales = FXCollections.observableArrayList();
    private ObservableList<Servicio> listaServiciosFiltrados = FXCollections.observableArrayList();


    @FXML
    public void initialize() {
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colServicio.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colMascota.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombreMascota()));
        colDueno.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDueno().getNombreCompleto()));
        colFecha.setCellValueFactory(c -> new SimpleStringProperty(formatearFecha(c.getValue().getFechaReserva())));
        colHora.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getHoraReserva()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colPrecioFinal.setCellValueFactory(c -> new SimpleStringProperty(formatearPrecio(c.getValue().calcularPrecio())));

        tableReservas.setItems(listaServiciosFiltrados);

        // ESTA LINEA DESPUES SE DEBE QUITAR PARA LA IMPLEMENTACIÓN CON LA BASE DE DATOS
        cargarEjemplos();

        filtrarServicios("");
        actualizarIndicadores();

        txtBuscador.textProperty().addListener((observable, anterior, nuevo) -> filtrarServicios(nuevo));

    }

    @FXML
    void onCambiarEstado() {

    }

    @FXML
    void onEditar() {

    }

    @FXML
    void onEliminar() {

    }

    @FXML
    void onNuevaReserva() {

    }

    // ESTE METODO DESPUES SE DEBE QUITAR PARA LA IMPLEMENTACIÓN CON LA BASE DE DATOS
    private void cargarEjemplos(){
        Dueno camila = new Dueno("11111111-1", "Camila Ejemplo", 912345678, null);
        Dueno diego =  new Dueno("22222222-2", "Diego Ejemplo", 912345670, null);

        Bano agregarCamila = new Bano("BA-0001", "Luna", "Mestiza", 11, 4, LocalDate.now(), "09:00", camila, true, true);
        CortePelo agregarDiego = new CortePelo("CP-0001","Toby", "Poodle",10,3,LocalDate.now(),"10:30",diego,"Tijera",true);


        listaServiciosOriginales.addAll(agregarCamila,agregarDiego);
    }

    private void filtrarServicios(String textoBuscar){
        String busqueda = textoBuscar.trim().toLowerCase();
        listaServiciosFiltrados.clear();

        for (Servicio servicio : listaServiciosOriginales){
            Dueno dueno = servicio.getDueno();

            if (servicio.getCodigo().toLowerCase().contains(busqueda)
                    || dueno.getNombreCompleto().toLowerCase().contains(busqueda)) {
                listaServiciosFiltrados.add(servicio);
            }
        }
    }

    private void actualizarIndicadores(){
        int precioTotal = 0;

        for (Servicio servicio : listaServiciosOriginales) {
            precioTotal = precioTotal + servicio.calcularPrecio();
        }

        lblServiciosRegistrados.setText(String.valueOf(listaServiciosOriginales.size()));

        lblTotalPrecio.setText(formatearPrecio(precioTotal));

    }

    private String formatearPrecio (int precio){

        NumberFormat formateador = NumberFormat.getCurrencyInstance(new Locale("es","CL"));
        String precioFormateado = formateador.format(precio);


        return precioFormateado;
    }

    private String formatearFecha (LocalDate fecha) {
        DateTimeFormatter formateador = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        String fechaFormateada = fecha.format(formateador);

        return fechaFormateada;
    }
}
