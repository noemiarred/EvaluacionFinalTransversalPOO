package cl.duoc.petstyle.model;

import java.time.LocalDate;

public abstract class Servicio {
    private String codigo;
    private String nombreMascota;
    private String raza;
    private double peso;
    private int edad;
    private LocalDate fechaReserva;
    private String horaReserva;
    private Dueno dueno;
    private String estado;

    protected Servicio(String codigo, String nombreMascota, String raza, double peso, int edad, LocalDate fechaReserva, String horaReserva, Dueno dueno) {
        setCodigo(codigo);
        setNombreMascota(nombreMascota);
        setRaza(raza);
        setPeso(peso);
        setEdad(edad);
        setFechaReserva(fechaReserva);
        setHoraReserva(horaReserva);
        setDueno(dueno);
        setEstado(Estado.RESERVADO);
    }


    public abstract  int calcularPrecio();
    public abstract String getTipo();

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El código no puede estar vacío.");
        }
        String[] codigoDividido = codigo.split("-");
        if (!codigoDividido[0].equals("BA") && !codigoDividido[0].equals("CP")){
            throw new IllegalArgumentException("El codigo debe empezar por BA si es baño o CP si es corte de pelo.");
        }
        if (codigoDividido[1].length() != 4){
            throw new IllegalArgumentException(("Debe tener 4 digitos despues del guión"));
        }
        this.codigo = codigo;
    }

    public String getNombreMascota() {
        return nombreMascota;
    }

    public void setNombreMascota(String nombreMascota) {
        if (nombreMascota == null || nombreMascota.isBlank() || nombreMascota.length() > 100){
            throw new IllegalArgumentException("El nombre de mascota no puede ser vacio ni sobrepasar 100 caracteres.");
        }

        this.nombreMascota = nombreMascota;
    }

    public String getRaza() {
        return raza;
    }

    public void setRaza(String raza) {
        if (raza == null || raza.isBlank() || raza.length() > 50){
            throw new IllegalArgumentException("La raza de mascota no puede ser vacio ni sobrepasar 50 caracteres.");
        }
        this.raza = raza;
    }

    public double getPeso() {
        return peso;
    }

    public void setPeso(double peso) {
        if (peso < 0.5 || peso > 80) {
            throw new IllegalArgumentException("El peso de la mascota no puede ser menor a 0.5 kg o mayor a 80 kg.");
        }
        this.peso = peso;
    }

    public int getEdad() {
        return edad;
    }

    public void setEdad(int edad) {
        if (edad < 0 || edad > 30){
            throw new IllegalArgumentException("La edad la mascota no puede ser menor a 0 o mayor a 30.");
        }
        this.edad = edad;
    }

    public LocalDate getFechaReserva() {
        return fechaReserva;
    }

    public void setFechaReserva(LocalDate fechaReserva) {
        this.fechaReserva = fechaReserva;
    }

    public String getHoraReserva() {
        return horaReserva;
    }

    public void setHoraReserva(String horaReserva) {
        if (horaReserva == null || horaReserva.isBlank() ||  horaReserva.length() != 5)
        {
            throw new IllegalArgumentException("La hora de reserva no puede ser vacia, debe tener formato HH:mm.");
        }
        String[] horaReservaDividida = horaReserva.split(":");
        int horas = 0;
        int minutos = 0;
        try {
            horas = Integer.valueOf(horaReservaDividida[0]);
            minutos = Integer.valueOf(horaReservaDividida[1]);
        } catch (Exception e) {
            throw new IllegalArgumentException("El formato de hora de reserva debe ser HH:mm.");
        }

        if (horas <9 || horas >18 || (horas == 18 && minutos > 0)){
            throw new IllegalArgumentException("Las horas deben estar entre 09 hrs y 18 hrs en punto.");
        }
        if (minutos < 0 || minutos >= 60) {
            throw new IllegalArgumentException("Los minutos deben estar entre 0 y 59.");
        }


        this.horaReserva = horaReserva;
    }

    public Dueno getDueno() {
        return dueno;
    }

    public void setDueno(Dueno dueno) {
        this.dueno = dueno;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (estado == null || estado.isBlank()){
            throw new IllegalArgumentException("El estado no puede ser vacío.");
        }
        this.estado = estado;
    }
}
