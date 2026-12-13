package cl.duoc.puntopixel.controller;

import cl.duoc.puntopixel.dao.*;
import cl.duoc.puntopixel.model.*;
import javafx.beans.InvalidationListener;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import java.text.NumberFormat;
import java.util.Locale;

public class MainController {
    private final SesionDAO dao = new MySqlSesionDAO();
    private final ObservableList<Sesion> sesiones = FXCollections.observableArrayList();
    private final NumberFormat formato = NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-CL"));
    private int idEdicion; // Cero indica un registro nuevo.

    @FXML private TextField codigo, bn, color, buscar;
    @FXML private ComboBox<String> tipo, estado, gama, plataforma;
    @FXML private ComboBox<Integer> horas, controles;
    @FXML private CheckBox audifonos, cupon;
    @FXML private VBox gamer, oficina, consola;
    @FXML private Label tituloForm, total, detalle, mensaje, contador;
    @FXML private Button guardar, limpiar, editar, eliminar;
    @FXML private TableView<Sesion> tabla;
    @FXML private TableColumn<Sesion, String> colCodigo, colTipo, colEstado, colCupon;
    @FXML private TableColumn<Sesion, Integer> colHoras, colTotal;

    @FXML
    private void initialize() {
        tipo.getItems().setAll("PC gamer", "PC de oficina", "Consola");
        estado.getItems().setAll("Registrada", "En uso", "Finalizada");
        gama.getItems().setAll("Clásica", "Pro");
        plataforma.getItems().setAll("PlayStation", "Xbox");
        horas.getItems().setAll(1, 2, 3, 4, 5, 6);
        controles.getItems().setAll(1, 2, 3, 4);
        configurarTabla();
        reiniciar();

        tipo.valueProperty().addListener((obs, antes, ahora) -> mostrarCampos());
        InvalidationListener recalcular = obs -> calcularTotal();
        for (ComboBox<?> combo : new ComboBox<?>[]{tipo, horas, gama, plataforma, controles}) {
            combo.valueProperty().addListener(recalcular);
        }
        bn.textProperty().addListener(recalcular);
        color.textProperty().addListener(recalcular);
        audifonos.selectedProperty().addListener(recalcular);
        cupon.selectedProperty().addListener(recalcular);
        recargar();
    }

    private void configurarTabla() {
        colCodigo.setCellValueFactory(f -> new ReadOnlyObjectWrapper<>(f.getValue().getCodigo()));
        colTipo.setCellValueFactory(f -> new ReadOnlyObjectWrapper<>(f.getValue().getTipo()));
        colHoras.setCellValueFactory(f -> new ReadOnlyObjectWrapper<>(f.getValue().getHoras()));
        colEstado.setCellValueFactory(f -> new ReadOnlyObjectWrapper<>(estado.getItems().get(f.getValue().getEstado().ordinal())));
        colCupon.setCellValueFactory(f -> new ReadOnlyObjectWrapper<>(f.getValue().isUsaCupon() ? "20 %" : "—"));
        colTotal.setCellValueFactory(f -> new ReadOnlyObjectWrapper<>(precio(f.getValue())));
        colTotal.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(Integer valor, boolean vacia) {
                super.updateItem(valor, vacia);
                setText(vacia || valor == null ? null : pesos(valor));
            }
        });
        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        FilteredList<Sesion> filtro = new FilteredList<>(sesiones);
        buscar.textProperty().addListener((obs, antes, texto) ->
                filtro.setPredicate(s -> s.getCodigo().contains(texto.trim().toUpperCase(Locale.ROOT))));
        SortedList<Sesion> ordenadas = new SortedList<>(filtro);
        ordenadas.comparatorProperty().bind(tabla.comparatorProperty());
        tabla.setItems(ordenadas);
        tabla.getSelectionModel().selectedItemProperty().addListener((obs, antes, s) -> mostrarDetalle(s));
    }

    private String pesos(int monto) {
        return "$" + formato.format(monto);
    }

    private int precio(Sesion s) {
        return s instanceof Promocionable p ? p.aplicarCupon() : s.calcularSubtotal();
    }

    private void mostrarDetalle(Sesion s) {
        editar.setDisable(s == null || idEdicion != 0);
        eliminar.setDisable(s == null || idEdicion != 0);
        if (s == null) {
            detalle.setText("Selecciona una sesión para ver sus detalles.");
            return;
        }
        String datos = switch (s) {
            case SesionGamer g -> gama.getItems().get(g.getGama().ordinal())
                    + (g.isArriendaAudifonos() ? " con audífonos" : " sin audífonos");
            case SesionOficina o -> o.getPaginasBlancoNegro() + " pág. B/N y " + o.getPaginasColor() + " a color";
            case SesionConsola c -> plataforma.getItems().get(c.getConsola().ordinal())
                    + " · Controles " + c.getCantidadControles();
            default -> s.getTipo();
        };
        detalle.setText(datos + "    ·    Subtotal " + pesos(s.calcularSubtotal())
                + "    ·    Descuento " + pesos(s.calcularSubtotal() - precio(s)));
    }

    private void mostrarCampos() {
        gamer.setVisible("PC gamer".equals(tipo.getValue()));
        oficina.setVisible("PC de oficina".equals(tipo.getValue()));
        consola.setVisible("Consola".equals(tipo.getValue()));
        for (VBox panel : new VBox[]{gamer, oficina, consola}) {
            panel.setManaged(panel.isVisible());
        }
    }

    private int paginas(TextField campo) {
        try {
            return Integer.parseInt(campo.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Ingresa las páginas como números enteros. Usa 0 si no hay impresiones.");
        }
    }

    // El modelo valida los rangos y calcula las tarifas.
    private Sesion leerFormulario(String clave) {
        int h = horas.getValue();
        boolean descuento = cupon.isSelected();
        Sesion s = switch (tipo.getValue()) {
            case "PC gamer" -> new SesionGamer(clave, h, descuento,
                    SesionGamer.Gama.values()[gama.getSelectionModel().getSelectedIndex()], audifonos.isSelected());
            case "PC de oficina" -> new SesionOficina(clave, h, descuento, paginas(bn), paginas(color));
            case "Consola" -> new SesionConsola(clave, h, descuento,
                    SesionConsola.Consola.values()[plataforma.getSelectionModel().getSelectedIndex()], controles.getValue());
            default -> throw new IllegalArgumentException("Selecciona un equipo.");
        };
        s.setEstado(Sesion.Estado.values()[estado.getSelectionModel().getSelectedIndex()]);
        s.setId(idEdicion);
        return s;
    }

    private void calcularTotal() {
        try {
            // La vista previa se calcula incluso antes de escribir el código.
            total.setText(pesos(precio(leerFormulario("SES-0000"))));
        } catch (IllegalArgumentException e) {
            total.setText("—");
        }
    }

    @FXML private void recargar() {
        cargar("Lista actualizada.");
    }

    private void cargar(String aviso) {
        try {
            sesiones.setAll(dao.obtenerTodos());
            contador.setText(sesiones.size() + (sesiones.size() == 1 ? " sesión" : " sesiones"));
            informar(aviso, false);
        } catch (PersistenciaException e) {
            contador.setText("Lista sin actualizar");
            informar((aviso.startsWith("Sesión") ? aviso + " " : "") + e.getMessage(), true);
        }
    }

    @FXML private void registrar() {
        try {
            Sesion s = leerFormulario(codigo.getText());
            boolean nueva = idEdicion == 0;
            if (nueva) dao.insertar(s);
            else dao.actualizar(s);
            buscar.clear();
            reiniciar();
            cargar("Sesión " + s.getCodigo() + (nueva ? " registrada." : " actualizada."));
        } catch (IllegalArgumentException | PersistenciaException e) {
            informar(e.getMessage(), true);
        }
    }

    @FXML private void editarSesion() {
        Sesion s = tabla.getSelectionModel().getSelectedItem();
        if (s == null) return;
        idEdicion = s.getId();
        tituloForm.setText("Editar sesión");
        guardar.setText("Guardar cambios");
        limpiar.setText("Cancelar");
        codigo.setText(s.getCodigo());
        horas.setValue(s.getHoras());
        estado.getSelectionModel().select(s.getEstado().ordinal());
        cupon.setSelected(s.isUsaCupon());
        if (s instanceof SesionGamer g) {
            tipo.setValue("PC gamer");
            gama.getSelectionModel().select(g.getGama().ordinal());
            audifonos.setSelected(g.isArriendaAudifonos());
        } else if (s instanceof SesionOficina o) {
            tipo.setValue("PC de oficina");
            bn.setText(String.valueOf(o.getPaginasBlancoNegro()));
            color.setText(String.valueOf(o.getPaginasColor()));
        } else if (s instanceof SesionConsola c) {
            tipo.setValue("Consola");
            plataforma.getSelectionModel().select(c.getConsola().ordinal());
            controles.setValue(c.getCantidadControles());
        }
        mostrarDetalle(s);
        calcularTotal();
        informar("Editando " + s.getCodigo(), false);
    }

    @FXML private void eliminarSesion() {
        Sesion s = tabla.getSelectionModel().getSelectedItem();
        if (s == null) return;
        Alert aviso = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar la sesión " + s.getCodigo() + "?", ButtonType.YES, ButtonType.NO);
        aviso.initOwner(tabla.getScene().getWindow());
        aviso.setHeaderText("Esta acción no se puede deshacer.");
        if (aviso.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) return;
        try {
            dao.eliminar(s.getId());
            cargar("Sesión eliminada correctamente.");
        } catch (PersistenciaException e) {
            informar(e.getMessage(), true);
        }
    }

    private void reiniciar() {
        idEdicion = 0;
        tabla.getSelectionModel().clearSelection();
        mostrarDetalle(null);
        tituloForm.setText("Nueva sesión");
        guardar.setText("Registrar");
        limpiar.setText("Limpiar");
        codigo.clear();
        for (ComboBox<?> combo : new ComboBox<?>[]{estado, horas, gama, plataforma, controles, tipo}) {
            combo.getSelectionModel().selectFirst();
        }
        bn.setText("0");
        color.setText("0");
        audifonos.setSelected(false);
        cupon.setSelected(false);
        mostrarCampos();
        calcularTotal();
    }

    @FXML private void cancelar() {
        reiniciar();
        informar("", false);
        codigo.requestFocus();
    }

    private void informar(String texto, boolean error) {
        mensaje.setText(texto);
        mensaje.setStyle(error ? "-fx-text-fill: #ad2045;" : "-fx-text-fill: #126550;");
    }
}
