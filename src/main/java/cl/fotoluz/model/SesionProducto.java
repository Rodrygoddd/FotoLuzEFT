package cl.fotoluz.model;

import java.time.LocalDate;

public class SesionProducto extends SesionFotografica implements Retocable {
    private int cantidadProductos;
    private String estiloFoto;

    public SesionProducto(String codigo, String descripcion, LocalDate fechaSesion,
                          int duracionHoras, Cliente cliente, int cantidadProductos, String estiloFoto) {
        super(codigo, descripcion, fechaSesion, duracionHoras, cliente);
        this.cantidadProductos = cantidadProductos;
        this.estiloFoto = estiloFoto != null ? estiloFoto.trim().toLowerCase() : "";
    }

    @Override
    public String getTipoSesion() {
        return "PRODUCTO";
    }

    @Override
    public String getPrefijoEsperado() {
        return "PRD";
    }

    @Override
    public int calcularPrecio() {
        int total = cantidadProductos * 2000;
        if ("ambientada".equalsIgnoreCase(estiloFoto)) {
            total += 10000;
        }
        return total;
    }

    @Override
    public int calcularHorasEdicion() {
        return (int) Math.ceil(cantidadProductos / 10.0);
    }

    @Override
    public String getResumenDetalles() {
        return "Productos: " + cantidadProductos + " | Estilo: " + estiloFoto + " | Edición: " + calcularHorasEdicion() + "h";
    }

    public int getCantidadProductos() {
        return cantidadProductos;
    }

    public void setCantidadProductos(int cantidadProductos) {
        this.cantidadProductos = cantidadProductos;
    }

    public String getEstiloFoto() {
        return estiloFoto;
    }

    public void setEstiloFoto(String estiloFoto) {
        this.estiloFoto = estiloFoto != null ? estiloFoto.trim().toLowerCase() : "";
    }
}