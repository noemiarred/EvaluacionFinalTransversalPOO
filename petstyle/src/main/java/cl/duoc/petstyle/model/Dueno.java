package cl.duoc.petstyle.model;

public class Dueno {
    private String rut;
    private String nombreCompleto;
    private int telefono;
    private Integer segundoTelefono;

    public Dueno(String rut, String nombreCompleto, int telefono, Integer segundoTelefono) {
        this.rut = rut;
        this.nombreCompleto = nombreCompleto;
        this.telefono = telefono;
        this.segundoTelefono = segundoTelefono;
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        this.rut = rut;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }

    public int getTelefono() {
        return telefono;
    }

    public void setTelefono(int telefono) {
        this.telefono = telefono;
    }

    public Integer getSegundoTelefono() {
        return segundoTelefono;
    }

    public void setSegundoTelefono(Integer segundoTelefono) {
        this.segundoTelefono = segundoTelefono;
    }

    @Override
    public String toString() {
        return this.nombreCompleto + " (" + this.rut + ")";
    }
}
