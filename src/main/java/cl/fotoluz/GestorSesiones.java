package cl.fotoluz.service;

import cl.fotoluz.exception.ValidacionNegocioException;
import cl.fotoluz.model.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GestorSesiones {
    private final List<SesionFotografica> sesiones = new ArrayList<>();

    public void registrarSesion(SesionFotografica sesion) throws ValidacionNegocioException {
        validarSesion(sesion);

        boolean existeCodigo = sesiones.stream()
                .anyMatch(s -> s.getCodigo().equalsIgnoreCase(sesion.getCodigo()));
        if (existeCodigo) {
            throw new ValidacionNegocioException("El código '" + sesion.getCodigo() + "' ya existe.");
        }

        long sesionesCliente = sesiones.stream()
                .filter(s -> s.getCliente().equals(sesion.getCliente()))
                .count();
        if (sesionesCliente >= 4) {
            throw new ValidacionNegocioException("El cliente ya tiene el máximo de 4 sesiones (R2).");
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
            throw new ValidacionNegocioException(
                    "Se alcanzó el límite de " + limiteNoEntregadas + " sesiones no entregadas para " + sesion.getTipoSesion() + " (R3)."
            );
        }

        sesion.setEstado(EstadoSesion.AGENDADA);
        sesiones.add(sesion);
    }

    public void avanzarEstado(String codigo) throws ValidacionNegocioException {
        SesionFotografica sesion = buscarPorCodigo(codigo);
        try {
            sesion.setEstado(sesion.getEstado().siguienteEstado());
        } catch (IllegalStateException ex) {
            throw new ValidacionNegocioException(ex.getMessage());
        }
    }

    public SesionFotografica buscarPorCodigo(String codigo) throws ValidacionNegocioException {
        return sesiones.stream()
                .filter(s -> s.getCodigo().equalsIgnoreCase(codigo != null ? codigo.trim() : ""))
                .findFirst()
                .orElseThrow(() -> new ValidacionNegocioException("No se encontró la sesión con código: " + codigo));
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

    private void validarSesion(SesionFotografica s) throws ValidacionNegocioException {
        if (s == null) {
            throw new ValidacionNegocioException("La sesión no puede ser nula.");
        }
        String regexCodigo = "^" + s.getPrefijoEsperado() + "-[0-9]{4}$";
        if (!s.getCodigo().matches(regexCodigo)) {
            throw new ValidacionNegocioException(
                    "El código debe seguir el formato " + s.getPrefijoEsperado() + "-0000."
            );
        }
        if (s.getDescripcion().isBlank() || s.getDescripcion().length() > 60) {
            throw new ValidacionNegocioException("La descripción es obligatoria y debe tener máximo 60 caracteres.");
        }
        if (s.getFechaSesion() == null) {
            throw new ValidacionNegocioException("La fecha de la sesión es obligatoria.");
        }
        if (s.getDuracionHoras() < 1 || s.getDuracionHoras() > 8) {
            throw new ValidacionNegocioException("La duración debe estar entre 1 y 8 horas.");
        }
        if (s.getCliente() == null || s.getCliente().getRut().isBlank() || s.getCliente().getNombreCompleto().isBlank()) {
            throw new ValidacionNegocioException("La sesión requiere un cliente válido con RUT y nombre.");
        }
        if (!s.getCliente().getTelefono().matches("^[0-9]{9}$")) {
            throw new ValidacionNegocioException("El teléfono del cliente debe tener 9 dígitos.");
        }
        if (s.getCliente().getCorreo().isBlank() || !s.getCliente().getCorreo().contains("@")) {
            throw new ValidacionNegocioException("El correo del cliente no es válido.");
        }

        if (s instanceof SesionRetrato r) {
            if (r.getCantidadPersonas() < 1 || r.getCantidadPersonas() > 10) {
                throw new ValidacionNegocioException("Retrato: cantidad de personas debe estar entre 1 y 10.");
            }
            if (!List.of("blanco", "color", "natural").contains(r.getTipoFondo())) {
                throw new ValidacionNegocioException("Retrato: fondo debe ser blanco, color o natural.");
            }
        } else if (s instanceof SesionEvento e) {
            if (e.getCantidadInvitados() < 10 || e.getCantidadInvitados() > 500) {
                throw new ValidacionNegocioException("Evento: cantidad de invitados debe estar entre 10 y 500.");
            }
            if (!List.of("matrimonio", "cumpleaños", "corporativo").contains(e.getTipoEvento())) {
                throw new ValidacionNegocioException("Evento: tipo debe ser matrimonio, cumpleaños o corporativo.");
            }
        } else if (s instanceof SesionProducto p) {
            if (p.getCantidadProductos() < 1 || p.getCantidadProductos() > 100) {
                throw new ValidacionNegocioException("Producto: cantidad de productos debe estar entre 1 y 100.");
            }
            if (!List.of("fondo blanco", "ambientada").contains(p.getEstiloFoto())) {
                throw new ValidacionNegocioException("Producto: estilo debe ser fondo blanco o ambientada.");
            }
        }
    }
}