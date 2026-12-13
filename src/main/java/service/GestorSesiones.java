package service;

import cl.fotoluz.model.EstadoSesion;
import cl.fotoluz.model.Retocable;
import cl.fotoluz.model.SesionEvento;
import cl.fotoluz.model.SesionFotografica;
import cl.fotoluz.model.SesionProducto;
import cl.fotoluz.model.SesionRetrato;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GestorSesiones {
    private final List<SesionFotografica> sesiones = new ArrayList<>();

    public void registrarSesion(SesionFotografica sesion) throws Exception {
        validarSesion(sesion);

        boolean existeCodigo = sesiones.stream()
                .anyMatch(s -> s.getCodigo().equalsIgnoreCase(sesion.getCodigo()));
        if (existeCodigo) {
            throw new Exception("El código '" + sesion.getCodigo() + "' ya existe.");
        }

        long sesionesCliente = sesiones.stream()
                .filter(s -> s.getCliente().equals(sesion.getCliente()))
                .count();
        if (sesionesCliente >= 4) {
            throw new Exception("El cliente ya tiene el máximo de 4 sesiones (R2).");
        }

        long noEntregadasTipo = sesiones.stream()
                .filter(s -> s.getEstado() != EstadoSesion.ENTREGADA)
                .filter(s -> s.getTipoSesion().equalsIgnoreCase(sesion.getTipoSesion()))
                .count();

        int limiteNoEntregadas = switch (sesion.getTipoSesion()) {
            case "RETRATO" -> 5;
            case "EVENTO" -> 3;
            case "PRODUCTO" -> 6;
            default -> 0;
        };

        if (noEntregadasTipo >= limiteNoEntregadas) {
            throw new Exception(
                    "Se alcanzó el límite de " + limiteNoEntregadas + " sesiones no entregadas para " + sesion.getTipoSesion() + " (R3)."
            );
        }

        sesion.setEstado(EstadoSesion.AGENDADA);
        sesiones.add(sesion);
    }

    public void avanzarEstado(String codigo) throws Exception {
        SesionFotografica sesion = buscarPorCodigo(codigo);
        try {
            sesion.setEstado(sesion.getEstado().siguienteEstado());
        } catch (IllegalStateException ex) {
            throw new Exception(ex.getMessage());
        }
    }

    public SesionFotografica buscarPorCodigo(String codigo) throws Exception {
        return sesiones.stream()
                .filter(s -> s.getCodigo().equalsIgnoreCase(codigo != null ? codigo.trim() : ""))
                .findFirst()
                .orElseThrow(() -> new Exception("No se encontró la sesión con código: " + codigo));
    }

    public List<SesionFotografica> listarSesiones() {
        return Collections.unmodifiableList(sesiones);
    }

    public int calcularHorasEdicionTotales() {
        int total = 0;
        for (SesionFotografica sesion : sesiones) {
            if (sesion instanceof Retocable retocable) {
                total += retocable.calcularHorasEdicion();
            }
        }
        return total;
    }

    private void validarSesion(SesionFotografica s) throws Exception {
        if (s == null) {
            throw new Exception("La sesión no puede ser nula.");
        }
        String regexCodigo = "^" + s.getPrefijoEsperado() + "-[0-9]{4}$";
        if (!s.getCodigo().matches(regexCodigo)) {
            throw new Exception(
                    "El código debe seguir el formato " + s.getPrefijoEsperado() + "-0000."
            );
        }
        if (s.getDescripcion().isBlank() || s.getDescripcion().length() > 60) {
            throw new Exception("La descripción es obligatoria y debe tener máximo 60 caracteres.");
        }
        if (s.getFechaSesion() == null) {
            throw new Exception("La fecha de la sesión es obligatoria.");
        }
        if (s.getDuracionHoras() < 1 || s.getDuracionHoras() > 8) {
            throw new Exception("La duración debe estar entre 1 y 8 horas.");
        }
        if (s.getCliente() == null || s.getCliente().getRut().isBlank() || s.getCliente().getNombreCompleto().isBlank()) {
            throw new Exception("La sesión requiere un cliente válido con RUT y nombre.");
        }
        if (!s.getCliente().getTelefono().matches("^[0-9]{9}$")) {
            throw new Exception("El teléfono del cliente debe tener 9 dígitos.");
        }
        if (s.getCliente().getCorreo().isBlank() || !s.getCliente().getCorreo().contains("@")) {
            throw new Exception("El correo del cliente no es válido.");
        }

        if (s instanceof SesionRetrato r) {
            if (r.getCantidadPersonas() < 1 || r.getCantidadPersonas() > 10) {
                throw new Exception("Retrato: cantidad de personas debe estar entre 1 y 10.");
            }
            if (!List.of("blanco", "color", "natural").contains(r.getTipoFondo())) {
                throw new Exception("Retrato: fondo debe ser blanco, color o natural.");
            }
        } else if (s instanceof SesionEvento e) {
            if (e.getCantidadInvitados() < 10 || e.getCantidadInvitados() > 500) {
                throw new Exception("Evento: cantidad de invitados debe estar entre 10 y 500.");
            }
            if (!List.of("matrimonio", "cumpleaños", "corporativo").contains(e.getTipoEvento())) {
                throw new Exception("Evento: tipo debe ser matrimonio, cumpleaños o corporativo.");
            }
        } else if (s instanceof SesionProducto p) {
            if (p.getCantidadProductos() < 1 || p.getCantidadProductos() > 100) {
                throw new Exception("Producto: cantidad de productos debe estar entre 1 y 100.");
            }
            if (!List.of("fondo blanco", "ambientada").contains(p.getEstiloFoto())) {
                throw new Exception("Producto: estilo debe ser fondo blanco o ambientada.");
            }
        }
    }
}
