package cl.duoc.petstyle.controller;

import cl.duoc.petstyle.dao.PersistenciaException;
import cl.duoc.petstyle.dao.ServicioJDBCDao;
import cl.duoc.petstyle.model.*;
import cl.duoc.petstyle.repository.ServicioRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.beans.PropertyEditorSupport;
import java.io.IOException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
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
    private List<Dueno> duenos = new ArrayList<>();
    private ServicioRepository repositorio = new ServicioRepository(new ServicioJDBCDao());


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

        cargarDatosDesdeBD();

        txtBuscador.textProperty().addListener((obs, anterior, nuevo) -> filtrarServicios(nuevo));

        actualizarBotonEstado(null);

        tableReservas.getSelectionModel().selectedItemProperty().addListener((obs, anterior, seleccionado) -> actualizarBotonEstado(seleccionado));
    }

    @FXML
    void onCambiarEstado() {
        Servicio seleccionado = tableReservas.getSelectionModel().getSelectedItem();


        if (seleccionado == null || seleccionado.getEstado().equals(Estado.ENTREGADO)){
            return;
        }

        try{
            repositorio.cambiarEstado(seleccionado);
            cargarDatosDesdeBD();
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    void onEditar() throws IOException {
        Servicio seleccionado = tableReservas.getSelectionModel().getSelectedItem();

        if (seleccionado == null) {
            mostrarError("Debes seleccionar primero una reserva.");
            return;
        }

        abrirFormulario(seleccionado);
    }

    @FXML
    void onEliminar() {
        Servicio seleccionado = tableReservas.getSelectionModel().getSelectedItem();

        if (seleccionado==null){
            mostrarError("Debes seleccionar primero una reserva.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.initOwner(tableReservas.getScene().getWindow());
        confirmacion.setTitle("Eliminar reserva");
        confirmacion.setHeaderText(null);
        confirmacion.setContentText("Quieres eliminar la reserva " + seleccionado.getCodigo() + "?");

        ButtonType respuesta = confirmacion.showAndWait().orElse(ButtonType.CANCEL);

        if (respuesta != ButtonType.OK) {
            return;
        }

        try{
            repositorio.eliminar(seleccionado.getCodigo());
            cargarDatosDesdeBD();
        } catch (PersistenciaException e){
            mostrarError(e.getMessage());
        }
    }

    @FXML
    void onNuevaReserva() throws IOException {
        abrirFormulario(null);
    }

    private void filtrarServicios() {
        filtrarServicios(txtBuscador.getText());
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

    private void abrirFormulario(Servicio servicioOriginal) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/duoc/petstyle/view/reserva-view.fxml"));

        Scene escena = new Scene(loader.load());
        ReservaController controller = loader.getController();
        controller.configurar(duenos,listaServiciosOriginales,servicioOriginal);

        Stage ventana = new Stage();
        if (servicioOriginal == null) {
            ventana.setTitle("Nueva Reserva");
        } else {
            ventana.setTitle("Editar Reserva");
        }

        ventana.initOwner(tableReservas.getScene().getWindow());
        ventana.initModality(Modality.APPLICATION_MODAL);
        ventana.setScene(escena);
        ventana.showAndWait();

        Servicio guardado = controller.getGuardado();
        if (guardado == null) {
            return;
        }

        try {
            if ( servicioOriginal == null){
                repositorio.insertar(guardado);
            } else{
                repositorio.actualizar(guardado);
            }

           cargarDatosDesdeBD();

        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }

    }

    private void cargarDatosDesdeBD() {
        try {
            List<Servicio> reservas = repositorio.obtenerTodos();
            List<Dueno> duenosCargados = repositorio.obtenerDuenos();

            listaServiciosOriginales.setAll(reservas);

            duenos.clear();
            duenos.addAll(duenosCargados);

            filtrarServicios();
            actualizarIndicadores();
            lblMensaje.setText("");

        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    private void actualizarBotonEstado(Servicio servicioSeleccionado) {
        if (servicioSeleccionado == null) {
            btnCambiarEstado.setText("Cambiar estado");
            btnCambiarEstado.setDisable(true);
            return;
        }

        String estado = servicioSeleccionado.getEstado();

        if (estado.equals(Estado.RESERVADO)){
            btnCambiarEstado.setText("Iniciar atención");
            btnCambiarEstado.setDisable(false);
        } else if (estado.equals(Estado.EN_PROCESO)){
            btnCambiarEstado.setText("Marcar listo");
            btnCambiarEstado.setDisable(false);
        } else if (estado.equals(Estado.LISTO_PARA_ENTREGA)){
            btnCambiarEstado.setText("Confirmar entrega");
            btnCambiarEstado.setDisable(false);
        } else if (estado.equals(Estado.ENTREGADO)){
            btnCambiarEstado.setText("Atención finalizada");
            btnCambiarEstado.setDisable(true);
        } else {
            btnCambiarEstado.setText("Cambiar estado");
            btnCambiarEstado.setDisable(true);
        }
    }

    private void mostrarError(String mensaje) {
        lblMensaje.setText(mensaje);
        lblMensaje.getStyleClass().set(0,"mensaje-error");
    }

    private void mostrarExito(String mensaje) {
        lblMensaje.setText(mensaje);
        lblMensaje.getStyleClass().set(0,"mensaje-exito");
    }
}
