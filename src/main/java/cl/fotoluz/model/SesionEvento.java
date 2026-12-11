package cl.fotoluz.model;

import java.time.LocalDate;

public class SesionEvento extends SesionFotografica {
    private int cantidadInvitados;
    private String tipoEvento;

    public SesionEvento(String codigo, String descripcion, LocalDate fechaSesion,
                        int duracionHoras, Cliente cliente, int cantidadInvitados, String tipoEvento) {
        super(codigo, descripcion, fechaSesion, duracionHoras, cliente);
        this.cantidadInvitados = cantidadInvitados;
        this.tipoEvento = tipoEvento != null ? tipoEvento.trim().toLowerCase() : "";
    }

    @Override
    public String getTipoSesion() {
        return "EVENTO";
    }

    @Override
    public String getPrefijoEsperado() {
        return "EVT";
    }

    @Override
    public int calcularPrecio() {
        int total = getDuracionHoras() * 40000;
        if (cantidadInvitados > 100) {
            total += 10000;
        }
        if ("matrimonio".equalsIgnoreCase(tipoEvento)) {
            total += 20000;
        }
        return total;
    }

    @Override
    public String getResumenDetalles() {
        return "Invitados: " + cantidadInvitados + " | Tipo: " + tipoEvento + " | Edición: por paquete";
    }

    public int getCantidadInvitados() {
        return cantidadInvitados;
    }

    public void setCantidadInvitados(int cantidadInvitados) {
        this.cantidadInvitados = cantidadInvitados;
    }

    public String getTipoEvento() {
        return tipoEvento;
    }

    public void setTipoEvento(String tipoEvento) {
        this.tipoEvento = tipoEvento != null ? tipoEvento.trim().toLowerCase() : "";
    }
}