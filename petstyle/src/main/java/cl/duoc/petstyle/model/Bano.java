package cl.duoc.petstyle.model;

import java.time.LocalDate;

public class Bano extends Servicio implements Recargo{
    public static final String TIPO = "Baño";

    private boolean conPulgas;
    private boolean limpiezaDental;

    public Bano(String codigo, String nombreMascota, String raza, double peso, int edad, LocalDate fechaReserva, String horaReserva, Dueno dueno, boolean conPulgas, boolean limpiezaDental) {
        super(codigo, nombreMascota, raza, peso, edad, fechaReserva, horaReserva, dueno);
        setConPulgas(conPulgas);
        setLimpiezaDental(limpiezaDental);
    }

    public boolean isConPulgas() {
        return conPulgas;
    }

    public void setConPulgas(boolean conPulgas) {
        this.conPulgas = conPulgas;
    }

    public boolean isLimpiezaDental() {
        return limpiezaDental;
    }

    public void setLimpiezaDental(boolean limpiezaDental) {
        this.limpiezaDental = limpiezaDental;
    }

    @Override
    public int calcularRecargo() {
        int recargo = 0;

        if (conPulgas){
            recargo = recargo + 5000;
        }
        if (limpiezaDental){
            recargo = recargo + 3000;
        }
        return recargo;
    }

    @Override
    public int calcularPrecio() {
        int precioBase;

        if (getPeso() <=10) {
            precioBase=5000;
        } else {
            precioBase= 8000;
        }
        return precioBase+calcularRecargo();
    }

    @Override
    public String getTipo() {
        return TIPO;
    }
}
