package cl.fotoluz.model;

import java.util.Objects;

public class Cliente {
    private String rut;
    private String nombreCompleto;
    private String telefono;
    private String correo;

    public Cliente() {
    }

    public Cliente(String rut, String nombreCompleto, String telefono, String correo) {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
        setCorreo(correo);
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        this.rut = rut != null ? rut.trim() : "";
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto != null ? nombreCompleto.trim() : "";
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono != null ? telefono.trim() : "";
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo != null ? correo.trim() : "";
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Cliente cliente)) return false;
        return Objects.equals(rut, cliente.rut);
    }

    @Override
    public int hashCode() {
        return Objects.hash(rut);
    }
}