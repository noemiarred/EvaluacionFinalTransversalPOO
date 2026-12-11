package cl.duoc.petstyle.controller;

import cl.duoc.petstyle.model.Bano;
import cl.duoc.petstyle.model.CortePelo;
import cl.duoc.petstyle.model.Dueno;
import cl.duoc.petstyle.model.Servicio;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TitledPane;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

public class ReservaController {

    @FXML
    private TitledPane panelBano;

    @FXML
    private TitledPane panelCortePelo;

    @FXML
    private CheckBox chkLimpiezaDental;

    @FXML
    private CheckBox chkTieneNudos;

    @FXML
    private CheckBox chkTienePulgas;

    @FXML
    private ComboBox<Dueno> cmbDueno;

    @FXML
    private ComboBox<String> cmbTipoCorte;

    @FXML
    private ComboBox<String> cmbTipoServicio;

    @FXML
    private DatePicker dpFechaReserva;

    @FXML
    private Label lblMensaje;

    @FXML
    private TextField txtEdad;

    @FXML
    private TextField txtHora;

    @FXML
    private TextField txtNombreMascota;

    @FXML
    private TextField txtPeso;

    @FXML
    private TextField txtRaza;

    private List<Servicio> listaServicios;
    private Servicio servicioOriginal;
    private Servicio servicioGuardado;

    @FXML
    public void initialize() {
        cmbTipoServicio.getItems().addAll(Bano.TIPO, CortePelo.TIPO);
        cmbTipoCorte.getItems().addAll("Rapado", "Corto", "Mediano", "Tijera", "Mixto", "De raza");

        dpFechaReserva.setValue(LocalDate.now());
        dpFechaReserva.setEditable(false);

        mostrarCampos(null);

        cmbTipoServicio.valueProperty().addListener((obs, anterior, nuevo) -> mostrarCampos(nuevo));
    }

    @FXML
    void onCancelarFormulario() {
        cerrarVentana();
    }

    @FXML
    void onGuardarFormulario() {
        try {
            servicioGuardado = crearServicio();
            cerrarVentana();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
        }
    }

    public void configurar(List<Dueno> duenos, List<Servicio> servicios, Servicio original) {
        cmbDueno.getItems().setAll(duenos);
        this.listaServicios = servicios;
        this.servicioOriginal = original;

        if (original == null) {
            return;
        }

        cmbTipoServicio.setValue(original.getTipo());
        cmbTipoServicio.setDisable(true);
        cmbDueno.setValue(original.getDueno());
        txtNombreMascota.setText(original.getNombreMascota());
        txtRaza.setText(original.getRaza());
        txtPeso.setText(String.valueOf(original.getPeso()));
        txtEdad.setText(String.valueOf(original.getEdad()));
        dpFechaReserva.setValue(original.getFechaReserva());
        txtHora.setText(original.getHoraReserva());
        if (original instanceof Bano) {
            Bano bano = (Bano) original;
            chkTienePulgas.setSelected(bano.isConPulgas());
            chkLimpiezaDental.setSelected(bano.isLimpiezaDental());
        } else {
            CortePelo cortePelo = (CortePelo) original;
            cmbTipoCorte.setValue(cortePelo.getTipoCorte());
            chkTieneNudos.setSelected(cortePelo.isConNudos());
        }


    }

    public Servicio getGuardado(){
        return servicioGuardado;
    }

    private Servicio crearServicio() {
        String tipo = cmbTipoServicio.getValue();
        Dueno dueno = cmbDueno.getValue();

        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo de servicio.");
        }

        if (dueno == null) {
            throw new IllegalArgumentException("Selecciona un dueño.");
        }

        String mascota = txtNombreMascota.getText().trim();
        String raza = txtRaza.getText().trim();

        if (mascota.isEmpty() || mascota.length() > 100) {
            throw new IllegalArgumentException(
                    "El nombre de la mascota debe tener entre 1 y 100 caracteres.");
        }

        if (raza.isEmpty() || raza.length() > 50) {
            throw new IllegalArgumentException(
                    "La raza debe tener entre 1 y 50 caracteres.");
        }

        double peso = leerPeso();
        int edad = leerEdad();
        String hora = leerHora();

        LocalDate fecha = dpFechaReserva.getValue();

        if (fecha == null) {
            throw new IllegalArgumentException("Selecciona la fecha de reserva.");
        }

        boolean conservaFecha = servicioOriginal != null
                && fecha.equals(servicioOriginal.getFechaReserva());

        if (fecha.isBefore(LocalDate.now()) && !conservaFecha) {
            throw new IllegalArgumentException("La fecha debe ser de hoy o posterior.");
        }

        String tipoCorte = cmbTipoCorte.getValue();

        if (CortePelo.TIPO.equals(tipo) && tipoCorte == null) {
            throw new IllegalArgumentException("Selecciona el tipo de corte.");
        }

        String codigo;

        if (servicioOriginal == null) {
            codigo = generarCodigo(tipo);
        } else {
            codigo = servicioOriginal.getCodigo();
        }

        Servicio servicio;

        if (Bano.TIPO.equals(tipo)) {
            servicio = new Bano(codigo, mascota, raza, peso, edad, fecha, hora, dueno,
                    chkTienePulgas.isSelected(), chkLimpiezaDental.isSelected());
        } else {
            servicio = new CortePelo(codigo, mascota, raza, peso, edad, fecha, hora,
                    dueno, tipoCorte, chkTieneNudos.isSelected());
        }

        if (servicioOriginal != null) {
            servicio.setEstado(servicioOriginal.getEstado());
        }

        return servicio;
    }

    private void mostrarCampos(String tipo) {
        if (tipo != null){
            boolean esTipoBano = tipo.equals(Bano.TIPO);
            boolean esTipoCortePelo = tipo.equals(CortePelo.TIPO);

            panelBano.setDisable(!esTipoBano);
            panelCortePelo.setDisable(!esTipoCortePelo);
        } else {
            panelBano.setDisable(true);
            panelCortePelo.setDisable(true);
        }


    }

    private double leerPeso() {
        String texto = txtPeso.getText().trim().replace(',', '.');
        int posicionPunto = texto.indexOf('.');

        if (texto.isEmpty() || posicionPunto == 0
                || (posicionPunto >= 0 && posicionPunto != texto.length() - 2)) {
            throw new IllegalArgumentException("Ingresa el peso con hasta un decimal.");
        }

        for (int i = 0; i < texto.length(); i++) {
            char caracter = texto.charAt(i);

            if (i != posicionPunto && (caracter < '0' || caracter > '9')) {
                throw new IllegalArgumentException("Ingresa el peso con hasta un decimal.");
            }
        }

        double peso = Double.parseDouble(texto);

        if (peso < 0.5 || peso > 80) {
            throw new IllegalArgumentException("El peso debe estar entre 0,5 y 80 kg.");
        }

        return peso;
    }

    private int leerEdad() {
        int edad = -1;

        try {
            edad = Integer.parseInt(txtEdad.getText().trim());
        } catch (NumberFormatException e) {
            throw  new IllegalArgumentException("Ingresa la edad en años enteros.");
        }

        if (edad < 0 || edad > 30) {
            throw  new IllegalArgumentException("La edad debe estar entre 0 y 30 años.");
        }
        return edad;
    }

    private String leerHora() {
        String hora = txtHora.getText().trim();

        if (hora.length() != 5 || hora.charAt(2) != ':') {
            throw new IllegalArgumentException("Escribe la hora con formato HH:mm.");
        }

        for (int i = 0; i < hora.length(); i++) {
            char caracter = hora.charAt(i);

            if (i != 2 && (caracter < '0' || caracter > '9')) {
                throw new IllegalArgumentException("Escribe la hora con formato HH:mm.");
            }
        }

        int horas = Integer.parseInt(hora.substring(0, 2));
        int minutos = Integer.parseInt(hora.substring(3, 5));

        if (horas < 9 || horas > 18 || minutos > 59
                || (horas == 18 && minutos > 0)) {
            throw new IllegalArgumentException("Ingresa una hora entre 09:00 y 18:00.");
        }

        return hora;
    }


    private String generarCodigo(String tipo) {
        String prefijo;

        if (Bano.TIPO.equals(tipo)) {
            prefijo = "BA";
        } else {
            prefijo = "CP";
        }

        for (int numero = 1; numero <= 9999; numero++) {
            String candidato = String.format(Locale.ROOT, "%s-%04d", prefijo, numero);
            boolean ocupado = false;

            for (Servicio servicio : listaServicios) {
                if (candidato.equals(servicio.getCodigo())) {
                    ocupado = true;
                    break;
                }
            }

            if (!ocupado) {
                return candidato;
            }
        }

        throw new IllegalArgumentException("Ya no quedan códigos disponibles para ese tipo.");
    }

    private void mostrarError(String mensaje) {
        lblMensaje.setText(mensaje);
        lblMensaje.getStyleClass().set(0, "mensaje-error");
    }

    private void mostrarExito(String mensaje) {
        lblMensaje.setText(mensaje);
        lblMensaje.getStyleClass().set(0, "mensaje-exito");
    }

    private void cerrarVentana() {
        Stage ventana = (Stage) txtNombreMascota.getScene().getWindow();
        ventana.close();
    }

}
