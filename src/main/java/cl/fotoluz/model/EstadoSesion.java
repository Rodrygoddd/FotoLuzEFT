package cl.fotoluz.model;

public enum EstadoSesion {
    AGENDADA("Agendada"),
    EN_EDICION("En edición"),
    ENTREGADA("Entregada");

    private final String etiqueta;

    EstadoSesion(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public EstadoSesion siguienteEstado() {
        return switch (this) {
            case AGENDADA -> EN_EDICION;
            case EN_EDICION -> ENTREGADA;
            case ENTREGADA -> throw new IllegalStateException("La sesión ya se encuentra Entregada.");
        };
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}