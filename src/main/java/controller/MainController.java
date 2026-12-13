package controller;

import cl.fotoluz.app.Main;
import cl.fotoluz.model.EstadoSesion;
import cl.fotoluz.model.Retocable;
import cl.fotoluz.model.SesionFotografica;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;
import service.GestorSesiones;

import java.io.IOException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MainController {

    @FXML private TextField txtBuscar;
    @FXML private TableView<SesionFotografica> tabla;
    @FXML private TableColumn<SesionFotografica, String> colCodigo;
    @FXML private TableColumn<SesionFotografica, String> colTipo;
    @FXML private TableColumn<SesionFotografica, String> colCliente;
    @FXML private TableColumn<SesionFotografica, String> colFecha;
    @FXML private TableColumn<SesionFotografica, String> colEstado;
    @FXML private TableColumn<SesionFotografica, String> colEdicion;
    @FXML private TableColumn<SesionFotografica, String> colPrecio;
    @FXML private Label lblMensaje;

    private final GestorSesiones gestor = Main.getGestor();
    private final ObservableList<SesionFotografica> datos = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(valorSeguro(c.getValue().getCodigo())));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(valorSeguro(c.getValue().getTipoSesion())));
        colCliente.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getCliente() != null ? valorSeguro(c.getValue().getCliente().getNombreCompleto()) : ""
        ));
        colFecha.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getFechaSesion() != null ? c.getValue().getFechaSesion().toString() : ""
        ));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getEstado() != null ? c.getValue().getEstado().name() : EstadoSesion.AGENDADA.name()
        ));
        colEdicion.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue() instanceof Retocable retocable
                        ? retocable.calcularHorasEdicion() + " h"
                        : "0 h"
        ));
        colPrecio.setCellValueFactory(c -> new SimpleStringProperty(formatearPrecio(c.getValue())));

        tabla.setItems(datos);
        cargarSesiones("");
    }

    private void cargarSesiones(String filtro) {
        try {
            if (gestor == null) {
                datos.clear();
                lblMensaje.setText("Sesiones cargadas: 0 | Horas edición totales: 0 h");
                return;
            }
            List<SesionFotografica> lista = new ArrayList<>(gestor.listarSesiones());
            String texto = filtro == null ? "" : filtro.trim().toLowerCase();
            List<SesionFotografica> filtradas = lista.stream()
                    .filter(s -> texto.isEmpty()
                            || (s.getCodigo() != null && s.getCodigo().toLowerCase().contains(texto))
                            || (s.getTipoSesion() != null && s.getTipoSesion().toLowerCase().contains(texto))
                            || (s.getCliente() != null && s.getCliente().getNombreCompleto() != null
                            && s.getCliente().getNombreCompleto().toLowerCase().contains(texto)))
                    .toList();
            datos.setAll(filtradas);
            lblMensaje.setText("Sesiones cargadas: " + datos.size() + " | Horas edición totales: " + gestor.calcularHorasEdicionTotales() + " h");
        } catch (Exception e) {
            lblMensaje.setText("Error al cargar sesiones: " + e.getMessage());
        }
    }

    @FXML
    private void onBuscar() {
        cargarSesiones(txtBuscar.getText());
    }

    @FXML
    private void onRefrescar() {
        cargarSesiones(txtBuscar.getText());
    }

    @FXML
    private void onAbrirRegistro() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/fotoluz/view/registro-view.fxml"));
            Stage dialog = new Stage();
            dialog.setTitle("Nueva Sesión - Estudio FotoLuz");
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.setScene(new Scene(loader.load()));
            dialog.showAndWait();
            cargarSesiones(txtBuscar.getText());
        } catch (IOException e) {
            lblMensaje.setText("Error al abrir registro: " + e.getMessage());
        }
    }

    @FXML
    private void onAvanzarEstado() {
        SesionFotografica seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            lblMensaje.setText("Selecciona una sesión en la tabla para avanzar su estado.");
            return;
        }
        try {
            gestor.avanzarEstado(seleccionada.getCodigo());
            cargarSesiones(txtBuscar.getText());
            lblMensaje.setText("Estado actualizado para la sesión " + seleccionada.getCodigo() + ".");
        } catch (Exception e) {
            lblMensaje.setText("No se pudo avanzar el estado: " + e.getMessage());
        }
    }

    @FXML
    private void onEliminar() {
        SesionFotografica seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            lblMensaje.setText("Selecciona una sesión en la tabla para eliminar.");
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Quitar la sesión " + seleccionada.getCodigo() + " de la lista actual?", ButtonType.OK, ButtonType.CANCEL);
        confirmacion.setHeaderText(null);
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            datos.remove(seleccionada);
            lblMensaje.setText("Sesión " + seleccionada.getCodigo() + " quitada de la vista.");
        }
    }

    private String formatearPrecio(SesionFotografica sesion) {
        for (String nombreMetodo : List.of("calcularPrecio", "calcularPrecioFinal")) {
            try {
                Method metodo = sesion.getClass().getMethod(nombreMetodo);
                Object valor = metodo.invoke(sesion);
                if (valor instanceof Number num) {
                    return "$" + String.format("%,.0f", num.doubleValue());
                }
            } catch (Exception ignored) {
            }
        }
        return "-";
    }

    private String valorSeguro(String s) {
        return s == null ? "" : s;
    }
}