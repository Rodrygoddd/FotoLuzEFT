package cl.fotoluz.app;

import cl.fotoluz.model.Cliente;
import cl.fotoluz.model.SesionEvento;
import cl.fotoluz.model.SesionProducto;
import cl.fotoluz.model.SesionRetrato;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import service.GestorSesiones;

import java.time.LocalDate;

public class Main extends Application {

    private static GestorSesiones gestorCompartido;

    public static GestorSesiones getGestor() {
        return gestorCompartido;
    }

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/fotoluz/view/main-view.fxml"));
        Scene scene = new Scene(loader.load(), 920, 540);
        stage.setTitle("Estudio FotoLuz - Gestión de Sesiones");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        gestorCompartido = new GestorSesiones();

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

            gestorCompartido.registrarSesion(retrato);
            gestorCompartido.registrarSesion(evento);
            gestorCompartido.registrarSesion(producto);
            gestorCompartido.avanzarEstado("RET-0001");
        } catch (Exception e) {
            System.err.println("Error al cargar datos iniciales: " + e.getMessage());
        }

        launch(args);
    }
}