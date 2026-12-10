package cl.duoc.petstyle.model;

import java.time.LocalDate;

public class CortePelo extends Servicio implements Recargo {
    public static final String TIPO = "Corte de pelo";

    private String tipoCorte;
    private boolean conNudos;

    public CortePelo(String codigo, String nombreMascota, String raza, double peso, int edad, LocalDate fechaReserva, String horaReserva, Dueno dueno, String tipoCorte, boolean conNudos) {
        super(codigo, nombreMascota, raza, peso, edad, fechaReserva, horaReserva, dueno);
        setTipoCorte(tipoCorte);
        setConNudos(conNudos);
    }

    public String getTipoCorte() {
        return tipoCorte;
    }

    public void setTipoCorte(String tipoCorte) {
        if (tipoCorte == null || tipoCorte.isBlank() || tipoCorte.length() > 150){
            throw new IllegalArgumentException("El tipo de corte no puede ser vacio ni sobrepasar 150 caracteres.");
        }
        this.tipoCorte = tipoCorte;
    }

    public boolean isConNudos() {
        return conNudos;
    }

    public void setConNudos(boolean conNudos) {
        this.conNudos = conNudos;
    }

    @Override
    public int calcularRecargo() {
        int recargo = 0;

        if (conNudos){
            recargo = recargo + 5000;
        }
        return recargo;
    }

    @Override
    public int calcularPrecio() {
        int precioBase;

        if (getPeso() <= 10){
            precioBase = 10000;
        } else {
            precioBase = 15000;
        }
        return precioBase+calcularRecargo();
    }

    @Override
    public String getTipo() {
        return TIPO;
    }
}
