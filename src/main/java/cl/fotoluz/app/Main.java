package cl.fotoluz.app;

import cl.fotoluz.exception.ValidacionNegocioException;
import cl.fotoluz.model.*;
import cl.fotoluz.service.GestorSesiones;
import java.time.LocalDate;

public class Main {
    public static void main(String[] args) {
        GestorSesiones gestor = new GestorSesiones();

        Cliente cliente1 = new Cliente("11.111.111-1", "Camila Soto", "987654321", "camila@ejemplo.cl");
        Cliente cliente2 = new Cliente("22.222.222-2", "Matías Rojas", "912345678", "matias@ejemplo.cl");

        try {
            SesionRetrato retrato = new SesionRetrato(
                    "RET-0001", "Retrato estudio familiar", LocalDate.now(),
                    2, cliente1, 3, "blanco"
            );
            SesionEvento evento = new SesionEvento(
                    "EVT-0001", "Matrimonio jardín", LocalDate.now().plusDays(7),
                    5, cliente2, 150, "matrimonio"
            );
            SesionProducto producto = new SesionProducto(
                    "PRD-0001", "Catálogo calzado", LocalDate.now().plusDays(3),
                    2, cliente1, 25, "ambientada"
            );

            gestor.registrarSesion(retrato);
            gestor.registrarSesion(evento);
            gestor.registrarSesion(producto);
            gestor.avanzarEstado("RET-0001");

            for (SesionFotografica s : gestor.listarSesiones()) {
                System.out.println(
                        s.getCodigo() + " | " + s.getTipoSesion() + " | " + s.getEstado()
                                + " | $" + s.calcularPrecio() + " | " + s.getResumenDetalles()
                );
            }
            System.out.println("Horas totales de edición: " + gestor.calcularHorasEdicionTotales() + " h");
        } catch (ValidacionNegocioException e) {
            System.err.println("Error de validación: " + e.getMessage());
        }
    }
}