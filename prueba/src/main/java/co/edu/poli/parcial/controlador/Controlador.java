package co.edu.poli.parcial.controlador;

import co.edu.poli.parcial.modelo.*;
import co.edu.poli.parcial.servicios.ImplementacionOperacionCRUD;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.beans.property.SimpleStringProperty;

public class Controlador {

    // ==================== COMPONENTES DE LA TABLA ====================
    @FXML private TableView<Vehiculo> tablaVehiculos;
    @FXML private TableColumn<Vehiculo, String> colTipo;
    @FXML private TableColumn<Vehiculo, String> colPlaca;
    @FXML private TableColumn<Vehiculo, String> colMarca;
    @FXML private TableColumn<Vehiculo, String> colModelo;
    @FXML private TableColumn<Vehiculo, String> colCapacidad;
    @FXML private TableColumn<Vehiculo, String> colConductor;
    @FXML private TableColumn<Vehiculo, String> colInfoExtra;

    // ==================== COMPONENTES DEL FORMULARIO ====================
    @FXML private ComboBox<String> comboTipo;
    @FXML private TextField txtPlaca;
    @FXML private TextField txtMarca;
    @FXML private TextField txtModelo;
    @FXML private TextField txtCapacidad;
    @FXML private TextField txtConductorNombre;
    @FXML private TextField txtConductorId;
    @FXML private TextField txtConductorLic;
    @FXML private TextField txtExtra;
    @FXML private Label lblExtra;
    @FXML private Label lblContador;
    @FXML private Label lblEstado;
    @FXML private TextArea txtAreaInfo;

    // ==================== BOTONES ====================
    @FXML private Button btnCrear;
    @FXML private Button btnListar;
    @FXML private Button btnBuscar;
    @FXML private Button btnModificar;
    @FXML private Button btnEliminar;
    @FXML private Button btnSerializar;
    @FXML private Button btnDeserializar;
    @FXML private Button btnSalir;

    // ==================== SERVICIOS Y DATOS ====================
    private final ImplementacionOperacionCRUD servicio = new ImplementacionOperacionCRUD();
    private final ObservableList<Vehiculo> listaVehiculos = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        configurarInterfaz();
        configurarEventos();
        actualizarContador();
        actualizarEstado("se inicia correctamente");
    }

    private void configurarInterfaz() {
        // Configurar ComboBox
        comboTipo.setItems(FXCollections.observableArrayList("Bus", "Camion"));
        comboTipo.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            actualizarLabelExtra();
        });

        // Configurar columnas de la tabla
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getClass().getSimpleName()));
        colPlaca.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPlaca()));
        colMarca.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMarca()));
        colModelo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getModelo()));
        colCapacidad.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getCapacidadCarga())));
        colConductor.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getConductor().getNombre()));
        colInfoExtra.setCellValueFactory(c -> {
            Vehiculo v = c.getValue();
            if (v instanceof Bus) {
                return new SimpleStringProperty("Pasajeros: " + ((Bus) v).getNumPasajeros());
            } else if (v instanceof Camion) {
                return new SimpleStringProperty("Mercancía: " + ((Camion) v).getTipoMercancia());
            }
            return new SimpleStringProperty("N/A");
        });

        tablaVehiculos.setItems(listaVehiculos);
        
        // Evento de selección en la tabla
        tablaVehiculos.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                mostrarInformacionDetallada(newVal);
                llenarFormularioDesdeSeleccion(newVal);
            }
        });
    }

    private void configurarEventos() {
        btnCrear.setOnAction(e -> crearVehiculo());
        btnListar.setOnAction(e -> listarVehiculos());
        btnBuscar.setOnAction(e -> buscarVehiculo());
        btnModificar.setOnAction(e -> modificarVehiculo());
        btnEliminar.setOnAction(e -> eliminarVehiculo());
        btnSerializar.setOnAction(e -> serializar());
        btnDeserializar.setOnAction(e -> deserializar());
        btnSalir.setOnAction(e -> salirAplicacion());
    }

    // ==================== MÉTODOS CRUD ====================

    private void crearVehiculo() {
        if (camposVacios()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Datos Incompletos", "Por favor, complete todos los campos obligatorios.");
            return;
        }

        Vehiculo vehiculo = construirVehiculoDesdeInputs();
        if (vehiculo == null) {
            mostrarAlerta(Alert.AlertType.ERROR, "Datos Inválidos", "Verifique que los datos numéricos sean correctos.");
            return;
        }

        if (servicio.crear(vehiculo)) {
            mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "Vehículo creado correctamente.");
            limpiarFormulario();
            listarVehiculos();
            actualizarEstado("Vehículo creado: " + vehiculo.getPlaca());
        } else {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", "Ya existe un vehículo con esta placa.");
        }
    }

    private void listarVehiculos() {
        listaVehiculos.clear();
        Vehiculo[] vehiculos = servicio.leerTodos();
        if (vehiculos != null) {
            listaVehiculos.addAll(vehiculos);
        }
        actualizarContador();
        actualizarEstado("Listados " + listaVehiculos.size() + " vehículos");
    }

    private void buscarVehiculo() {
        String placa = txtPlaca.getText().trim();
        if (placa.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Búsqueda", "Ingrese una placa para buscar el vehiculo.");
            return;
        }

        Vehiculo vehiculo = servicio.leer(placa);
        if (vehiculo != null) {
            // Seleccionar el vehículo en la tabla
            tablaVehiculos.getSelectionModel().select(vehiculo);
            tablaVehiculos.scrollTo(vehiculo);
            mostrarInformacionDetallada(vehiculo);
            actualizarEstado("Vehículo encontrado: " + placa);
        } else {
            mostrarAlerta(Alert.AlertType.INFORMATION, "Búsqueda", "No se encontró ningún vehículo con la placa: " + placa);
        }
    }

    private void modificarVehiculo() {
        String placa = txtPlaca.getText().trim();
        if (placa.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Modificación", "Ingrese la placa del vehículo a modificar.");
            return;
        }

        // Verificar que el vehículo existe
        Vehiculo existente = servicio.leer(placa);
        if (existente == null) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", "No existe un vehículo con la placa: " + placa);
            return;
        }

        Vehiculo vehiculoActualizado = construirVehiculoDesdeInputs();
        if (vehiculoActualizado == null) {
            mostrarAlerta(Alert.AlertType.ERROR, "Datos Inválidos", "Verifique que los datos numéricos sean correctos por favor.");
            return;
        }

        if (servicio.actualizar(vehiculoActualizado)) {
            mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "Vehículo actualizado correctamente.");
            listarVehiculos();
            actualizarEstado("Vehículo modificado: " + placa);
        } else {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", "Error al actualizar el vehículo.");
        }
    }

    private void eliminarVehiculo() {
        String placa = txtPlaca.getText().trim();
        if (placa.isEmpty()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Eliminación", "Ingrese la placa del vehículo a eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar Eliminación");
        confirmacion.setHeaderText("¿Está seguro de eliminar el vehículo?");
        confirmacion.setContentText("Placa: " + placa + "\nEsta acción no se puede deshacer.");

        if (confirmacion.showAndWait().get() == ButtonType.OK) {
            if (servicio.eliminar(placa)) {
                mostrarAlerta(Alert.AlertType.INFORMATION, "Éxito", "Vehículo eliminado correctamente.");
                limpiarFormulario();
                listarVehiculos();
                actualizarEstado("Vehículo eliminado: " + placa);
            } else {
                mostrarAlerta(Alert.AlertType.ERROR, "Error", "No existe un vehículo con la placa: " + placa);
            }
        }
    }

    // ==================== SERIALIZACIÓN ====================

    private void serializar() {
        if (servicio.serializar()) {
            mostrarAlerta(Alert.AlertType.INFORMATION, "Serialización", 
                "Datos guardados correctamente en el archivo.\nTotal de vehículos guardados: " + servicio.getCantidad());
            actualizarEstado("Datos serializados - " + servicio.getCantidad() + " vehículos guardados");
        } else {
            mostrarAlerta(Alert.AlertType.ERROR, "Error", "No se pudieron guardar los datos en el archivo.");
        }
    }

    private void deserializar() {
        if (servicio.deserializar()) {
            mostrarAlerta(Alert.AlertType.INFORMATION, "Deserialización", 
                "Datos cargados correctamente desde el archivo.\nTotal de vehículos cargados: " + servicio.getCantidad());
            listarVehiculos();
            actualizarEstado("Datos deserializados - " + servicio.getCantidad() + " vehículos cargados");
        } else {
            mostrarAlerta(Alert.AlertType.WARNING, "Advertencia", 
                "No se pudieron cargar datos del archivo. Puede que el archivo no exista o esté vacío.");
        }
    }

    private void salirAplicacion() {
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Salir");
        confirmacion.setHeaderText("¿Está seguro de salir de la aplicación?");
        confirmacion.setContentText("Los datos no guardados se perderán.");

        if (confirmacion.showAndWait().get() == ButtonType.OK) {
            System.exit(0);
        }
    }

    // ==================== MÉTODOS AUXILIARES ====================

    private Vehiculo construirVehiculoDesdeInputs() {
        try {
            String tipo = comboTipo.getValue();
            String placa = txtPlaca.getText().trim();
            String marca = txtMarca.getText().trim();
            String modelo = txtModelo.getText().trim();
            double capacidad = Double.parseDouble(txtCapacidad.getText().trim());

            Conductor conductor = new Conductor(
                txtConductorId.getText().trim(),
                txtConductorNombre.getText().trim(),
                txtConductorLic.getText().trim()
            );

            if ("Bus".equals(tipo)) {
                int pasajeros = Integer.parseInt(txtExtra.getText().trim());
                return new Bus(placa, marca, modelo, capacidad, conductor, pasajeros);
            } else if ("Camion".equals(tipo)) {
                String tipoMercancia = txtExtra.getText().trim();
                return new Camion(placa, marca, modelo, capacidad, conductor, tipoMercancia);
            }

        } catch (NumberFormatException e) {
            return null;
        }
        return null;
    }

    private void actualizarLabelExtra() {
        String tipo = comboTipo.getValue();
        if ("Bus".equals(tipo)) {
            lblExtra.setText("Número de Pasajeros:");
            txtExtra.setPromptText("Ej: 40");
        } else if ("Camion".equals(tipo)) {
            lblExtra.setText("Tipo de Mercancía:");
            txtExtra.setPromptText("Ej: LIGERA, PESADA, PERECEDERA");
        }
    }

    private void llenarFormularioDesdeSeleccion(Vehiculo vehiculo) {
        comboTipo.setValue(vehiculo.getClass().getSimpleName());
        txtPlaca.setText(vehiculo.getPlaca());
        txtMarca.setText(vehiculo.getMarca());
        txtModelo.setText(vehiculo.getModelo());
        txtCapacidad.setText(String.valueOf(vehiculo.getCapacidadCarga()));
        
        Conductor conductor = vehiculo.getConductor();
        txtConductorId.setText(conductor.getId());
        txtConductorNombre.setText(conductor.getNombre());
        txtConductorLic.setText(conductor.getLicencia());

        if (vehiculo instanceof Bus) {
            txtExtra.setText(String.valueOf(((Bus) vehiculo).getNumPasajeros()));
        } else if (vehiculo instanceof Camion) {
            txtExtra.setText(((Camion) vehiculo).getTipoMercancia());
        }
    }

    private void mostrarInformacionDetallada(Vehiculo vehiculo) {
        if (vehiculo != null) {
            txtAreaInfo.setText(vehiculo.mostrarInfo());
        }
    }

    private void limpiarFormulario() {
        txtPlaca.clear();
        txtMarca.clear();
        txtModelo.clear();
        txtCapacidad.clear();
        txtConductorId.clear();
        txtConductorNombre.clear();
        txtConductorLic.clear();
        txtExtra.clear();
        txtAreaInfo.clear();
        tablaVehiculos.getSelectionModel().clearSelection();
    }

    private boolean camposVacios() {
        return comboTipo.getValue() == null ||
               txtPlaca.getText().trim().isEmpty() ||
               txtMarca.getText().trim().isEmpty() ||
               txtModelo.getText().trim().isEmpty() ||
               txtCapacidad.getText().trim().isEmpty() ||
               txtConductorId.getText().trim().isEmpty() ||
               txtConductorNombre.getText().trim().isEmpty() ||
               txtConductorLic.getText().trim().isEmpty() ||
               txtExtra.getText().trim().isEmpty();
    }

    private void actualizarContador() {
        lblContador.setText("Total de vehículos: " + listaVehiculos.size());
    }

    private void actualizarEstado(String mensaje) {
        lblEstado.setText(mensaje + " | Sarah Chaves");
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}