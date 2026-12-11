package cl.fotoluz.model;

import java.time.LocalDate;

public class SesionRetrato extends SesionFotografica implements Retocable {
    private int cantidadPersonas;
    private String tipoFondo;

    public SesionRetrato(String codigo, String descripcion, LocalDate fechaSesion,
                         int duracionHoras, Cliente cliente, int cantidadPersonas, String tipoFondo) {
        super(codigo, descripcion, fechaSesion, duracionHoras, cliente);
        this.cantidadPersonas = cantidadPersonas;
        this.tipoFondo = tipoFondo != null ? tipoFondo.trim().toLowerCase() : "";
    }

    @Override
    public String getTipoSesion() {
        return "RETRATO";
    }

    @Override
    public String getPrefijoEsperado() {
        return "RET";
    }

    @Override
    public int calcularPrecio() {
        int adicionales = Math.max(0, cantidadPersonas - 1);
        return (getDuracionHoras() * 25000) + (adicionales * 5000);
    }

    @Override
    public int calcularHorasEdicion() {
        return (int) Math.ceil(cantidadPersonas / 2.0);
    }

    @Override
    public String getResumenDetalles() {
        return "Personas: " + cantidadPersonas + " | Fondo: " + tipoFondo + " | Edición: " + calcularHorasEdicion() + "h";
    }

    public int getCantidadPersonas() {
        return cantidadPersonas;
    }

    public void setCantidadPersonas(int cantidadPersonas) {
        this.cantidadPersonas = cantidadPersonas;
    }

    public String getTipoFondo() {
        return tipoFondo;
    }

    public void setTipoFondo(String tipoFondo) {
        this.tipoFondo = tipoFondo != null ? tipoFondo.trim().toLowerCase() : "";
    }
}