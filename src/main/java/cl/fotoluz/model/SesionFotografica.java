package cl.fotoluz.model;

import java.time.LocalDate;
import java.util.Objects;

public abstract class SesionFotografica {
    private final String codigo;
    private String descripcion;
    private LocalDate fechaSesion;
    private int duracionHoras;
    private EstadoSesion estado;
    private Cliente cliente;

    protected SesionFotografica(String codigo, String descripcion, LocalDate fechaSesion,
                                int duracionHoras, Cliente cliente) {
        this.codigo = codigo != null ? codigo.trim().toUpperCase() : "";
        setDescripcion(descripcion);
        setFechaSesion(fechaSesion);
        setDuracionHoras(duracionHoras);
        this.estado = EstadoSesion.AGENDADA;
        setCliente(cliente);
    }

    public abstract String getTipoSesion();

    public abstract String getPrefijoEsperado();

    public abstract int calcularPrecio();

    public int calcularPrecio(int descuentoPesos) {
        int total = calcularPrecio() - Math.max(0, descuentoPesos);
        return Math.max(0, total);
    }

    public abstract String getResumenDetalles();

    public String getCodigo() {
        return codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion != null ? descripcion.trim() : "";
    }

    public LocalDate getFechaSesion() {
        return fechaSesion;
    }

    public void setFechaSesion(LocalDate fechaSesion) {
        this.fechaSesion = fechaSesion;
    }

    public int getDuracionHoras() {
        return duracionHoras;
    }

    public void setDuracionHoras(int duracionHoras) {
        this.duracionHoras = duracionHoras;
    }

    public EstadoSesion getEstado() {
        return estado;
    }

    public void setEstado(EstadoSesion estado) {
        this.estado = estado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SesionFotografica that)) return false;
        return Objects.equals(codigo, that.codigo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigo);
    }
}