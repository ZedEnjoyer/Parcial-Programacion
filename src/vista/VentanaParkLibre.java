package src.vista;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import src.Excepciones.IdentificadorInvalidoException;
import src.Excepciones.SalidaInvalidaException;
import src.Excepciones.VehiculoYaDentroException;
import src.dao.VehiculoDAO;
import src.factory.CreadorVehiculo;
import src.modelo.Vehiculo;
import src.dao.VehiculoDAOImpl;

import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;

public class VentanaParkLibre extends JFrame {
    private VehiculoDAO vehiculoDAO;
    private final DateTimeFormatter formato = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    // Formulario único para Crear y Editar
    private JComboBox<String> cbTipo;
    private JTextField txtIdentificador;
    private JTextField txtPropietario;
    private JTextField txtFechaIngreso;
    private JTextField txtFechaSalida;
    private JCheckBox chkLavado;

    private JButton btnGuardarNuevo;
    private JButton btnActualizar;
    private JButton btnEliminar;
    private JButton btnLimpiar;

    // Tabla y Consultas
    private JTable tabla;
    private DefaultTableModel modeloTabla;
    private List<Vehiculo> registrosActuales;
    private int idSeleccionado = -1;

    private JTextField txtFechaConsulta;

    public VentanaParkLibre() {
        setTitle("Parqueadero ParkLibre - Gestión");
        setSize(980, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        try {
            vehiculoDAO = new VehiculoDAOImpl();
        } catch (SQLException e) {
            mostrarError("Error al conectar con la base de datos: " + e.getMessage());
        }

        inicializarComponentes();
        cargarTodos();
    }

    private void inicializarComponentes() {
        // --- PANEL FORMULARIO (R6 y R7) ---
        JPanel panelFormulario = new JPanel(new GridBagLayout());
        panelFormulario.setBorder(BorderFactory.createTitledBorder("Datos del Registro (Crear / Editar)"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 8, 5, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        cbTipo = new JComboBox<>(new String[]{"Carro", "Moto", "Bicicleta"});
        txtIdentificador = new JTextField(12);
        txtPropietario = new JTextField(15);
        txtFechaIngreso = new JTextField("2026-11-20 08:10", 15);
        txtFechaSalida = new JTextField("", 15);
        chkLavado = new JCheckBox("Servicio de lavado");

        // Fila 0
        gbc.gridx = 0; gbc.gridy = 0; panelFormulario.add(new JLabel("Tipo:"), gbc);
        gbc.gridx = 1; panelFormulario.add(cbTipo, gbc);
        gbc.gridx = 2; panelFormulario.add(new JLabel("Identificador:"), gbc);
        gbc.gridx = 3; panelFormulario.add(txtIdentificador, gbc);
        gbc.gridx = 4; panelFormulario.add(new JLabel("Propietario:"), gbc);
        gbc.gridx = 5; panelFormulario.add(txtPropietario, gbc);

        // Fila 1
        gbc.gridx = 0; gbc.gridy = 1; panelFormulario.add(new JLabel("Ingreso (yyyy-MM-dd HH:mm):"), gbc);
        gbc.gridx = 1; panelFormulario.add(txtFechaIngreso, gbc);
        gbc.gridx = 2; panelFormulario.add(new JLabel("Salida (vacío si está dentro):"), gbc);
        gbc.gridx = 3; panelFormulario.add(txtFechaSalida, gbc);
        gbc.gridx = 4; gbc.gridwidth = 2; panelFormulario.add(chkLavado, gbc);
        gbc.gridwidth = 1;

        // Fila 2: Botones CRUD
        JPanel panelBotonesCRUD = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 5));
        btnGuardarNuevo = new JButton("Guardar Nuevo");
        btnActualizar = new JButton("Guardar Cambios (Editar)");
        btnEliminar = new JButton("Eliminar Seleccionado");
        btnLimpiar = new JButton("Limpiar Formulario");

        btnActualizar.setEnabled(false);
        btnEliminar.setEnabled(false);

        panelBotonesCRUD.add(btnGuardarNuevo);
        panelBotonesCRUD.add(btnActualizar);
        panelBotonesCRUD.add(btnEliminar);
        panelBotonesCRUD.add(btnLimpiar);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 6;
        panelFormulario.add(panelBotonesCRUD, gbc);

        add(panelFormulario, BorderLayout.NORTH);

        // --- TABLA CENTRAL (R5) ---
        modeloTabla = new DefaultTableModel(new String[]{
            "ID", "Tipo", "Identificador", "Propietario", "Fecha Ingreso", "Fecha Salida", "Lavado", "Total Calculado ($)"
        }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabla = new JTable(modeloTabla);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        // --- PANEL INFERIOR CONSULTAS (R9) ---
        JPanel panelConsultas = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        panelConsultas.setBorder(BorderFactory.createTitledBorder("Consultas de Negocio"));

        JButton btnVerTodos = new JButton("Ver Todos");
        JButton btnConsultaDentro = new JButton("Consulta A: Vehículos Dentro");
        txtFechaConsulta = new JTextField("2026-11-20", 10);
        JButton btnConsultaRecaudo = new JButton("Consulta B: Total Recaudado por Día");

        panelConsultas.add(btnVerTodos);
        panelConsultas.add(btnConsultaDentro);
        panelConsultas.add(new JLabel("Fecha (yyyy-MM-dd):"));
        panelConsultas.add(txtFechaConsulta);
        panelConsultas.add(btnConsultaRecaudo);

        add(panelConsultas, BorderLayout.SOUTH);

        // --- EVENTOS ---
        // R6: Habilitar/deshabilitar campos según el tipo elegido
        cbTipo.addActionListener(e -> actualizarEstadoCamposPorTipo());

        // R7: Cargar datos en el formulario al seleccionar fila
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabla.getSelectedRow() != -1) {
                cargarFilaSeleccionada(tabla.getSelectedRow());
            }
        });

        btnGuardarNuevo.addActionListener(e -> guardarNuevo());
        btnActualizar.addActionListener(e -> guardarEdicion());
        btnEliminar.addActionListener(e -> eliminarSeleccionado());
        btnLimpiar.addActionListener(e -> limpiarFormulario());

        btnVerTodos.addActionListener(e -> cargarTodos());
        btnConsultaDentro.addActionListener(e -> ejecutarConsultaDentro());
        btnConsultaRecaudo.addActionListener(e -> ejecutarConsultaRecaudo());
    }

    private void actualizarEstadoCamposPorTipo() {
        String tipo = (String) cbTipo.getSelectedItem();
        boolean permiteLavado = !"Bicicleta".equals(tipo);
        chkLavado.setEnabled(permiteLavado);
        if (!permiteLavado) {
            chkLavado.setSelected(false);
        }
    }

    private Vehiculo construirVehiculoDesdeFormulario()
            throws IdentificadorInvalidoException, SalidaInvalidaException, DateTimeParseException {
        String tipo = (String) cbTipo.getSelectedItem();
        String id = txtIdentificador.getText();
        String propietario = txtPropietario.getText();
        LocalDateTime ingreso = LocalDateTime.parse(txtFechaIngreso.getText().trim(), formato);

        String salidaTexto = txtFechaSalida.getText().trim();
        LocalDateTime salida = salidaTexto.isEmpty() ? null : LocalDateTime.parse(salidaTexto, formato);
        boolean lavado = chkLavado.isSelected();

        CreadorVehiculo fabrica = CreadorVehiculo.obtenerFabrica(tipo);
        return fabrica.crearVehiculo(id, propietario, ingreso, salida, lavado);
    }

    private void guardarNuevo() {
        try {
            Vehiculo v = construirVehiculoDesdeFormulario();
            vehiculoDAO.guardar(v);
            JOptionPane.showMessageDialog(this, "Registro guardado correctamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            limpiarFormulario();
            cargarTodos();
        } catch (DateTimeParseException ex) {
            mostrarError("Formato de fecha/hora inválido. Use: yyyy-MM-dd HH:mm");
        } catch (IdentificadorInvalidoException | SalidaInvalidaException | VehiculoYaDentroException ex) {
            mostrarError(ex.getMessage());
        } catch (SQLException ex) {
            mostrarError("Error de base de datos al guardar: " + ex.getMessage());
        }
    }

    private void guardarEdicion() {
        if (idSeleccionado == -1) return;
        try {
            Vehiculo v = construirVehiculoDesdeFormulario();
            v.setIdRegistro(idSeleccionado);
            vehiculoDAO.actualizar(v);
            JOptionPane.showMessageDialog(this,
                String.format("Registro actualizado.\nTotal calculado: $%,.0f", v.calcularTotalAPagar()),
                "Edición Exitosa", JOptionPane.INFORMATION_MESSAGE);
            limpiarFormulario();
            cargarTodos();
        } catch (DateTimeParseException ex) {
            mostrarError("Formato de fecha/hora inválido. Use: yyyy-MM-dd HH:mm");
        } catch (IdentificadorInvalidoException | SalidaInvalidaException | VehiculoYaDentroException ex) {
            mostrarError(ex.getMessage());
        } catch (SQLException ex) {
            mostrarError("Error de base de datos al actualizar: " + ex.getMessage());
        }
    }

    private void eliminarSeleccionado() {
        if (idSeleccionado == -1) return;
        int confirmacion = JOptionPane.showConfirmDialog(this,
            "¿Está seguro de eliminar el registro ID " + idSeleccionado + "?",
            "Confirmar Eliminación", JOptionPane.YES_NO_OPTION);

        if (confirmacion == JOptionPane.YES_OPTION) {
            try {
                vehiculoDAO.eliminar(idSeleccionado);
                JOptionPane.showMessageDialog(this, "Registro eliminado.", "Eliminado", JOptionPane.INFORMATION_MESSAGE);
                limpiarFormulario();
                cargarTodos();
            } catch (SQLException ex) {
                mostrarError("Error al eliminar en base de datos: " + ex.getMessage());
            }
        }
    }

    private void cargarFilaSeleccionada(int fila) {
        if (registrosActuales == null || fila < 0 || fila >= registrosActuales.size()) return;
        Vehiculo v = registrosActuales.get(fila);
        idSeleccionado = v.getIdRegistro();

        cbTipo.setSelectedItem(v.getTipo());
        actualizarEstadoCamposPorTipo();
        txtIdentificador.setText(v.getIdentificador());
        txtPropietario.setText(v.getPropietario());
        txtFechaIngreso.setText(v.getFechaIngreso().format(formato));
        txtFechaSalida.setText(v.getFechaSalida() != null ? v.getFechaSalida().format(formato) : "");
        chkLavado.setSelected(v.isConLavado());

        btnActualizar.setEnabled(true);
        btnEliminar.setEnabled(true);
    }

    private void limpiarFormulario() {
        idSeleccionado = -1;
        cbTipo.setSelectedIndex(0);
        actualizarEstadoCamposPorTipo();
        txtIdentificador.setText("");
        txtPropietario.setText("");
        txtFechaIngreso.setText("");
        txtFechaSalida.setText("");
        chkLavado.setSelected(false);
        tabla.clearSelection();

        btnActualizar.setEnabled(false);
        btnEliminar.setEnabled(false);
    }

    private void cargarTodos() {
        try {
            registrosActuales = vehiculoDAO.listarTodos();
            refrescarTabla(registrosActuales);
        } catch (Exception ex) {
            mostrarError("Error al cargar registros: " + ex.getMessage());
        }
    }

    private void ejecutarConsultaDentro() {
        try {
            registrosActuales = vehiculoDAO.consultarVehiculosDentro();
            refrescarTabla(registrosActuales);
            JOptionPane.showMessageDialog(this,
                "Vehículos actualmente dentro: " + registrosActuales.size(),
                "Consulta: Vehículos Dentro", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            mostrarError("Error en consulta: " + ex.getMessage());
        }
    }

    private void ejecutarConsultaRecaudo() {
        try {
            LocalDate fecha = LocalDate.parse(txtFechaConsulta.getText().trim());
            Map<String, Double> recaudo = vehiculoDAO.consultarRecaudoPorDia(fecha);
            StringBuilder sb = new StringBuilder("Total recaudado el " + fecha + ":\n\n");
            double totalDia = 0;
            for (Map.Entry<String, Double> entry : recaudo.entrySet()) {
                sb.append(String.format("• %s: $%,.0f\n", entry.getKey(), entry.getValue()));
                totalDia += entry.getValue();
            }
            sb.append(String.format("\nTotal General: $%,.0f", totalDia));
            JOptionPane.showMessageDialog(this, sb.toString(), "Consulta: Recaudo por Día", JOptionPane.INFORMATION_MESSAGE);
        } catch (DateTimeParseException ex) {
            mostrarError("Formato de fecha inválido. Use: yyyy-MM-dd");
        } catch (Exception ex) {
            mostrarError("Error en consulta de recaudo: " + ex.getMessage());
        }
    }

    private void refrescarTabla(List<Vehiculo> lista) {
        modeloTabla.setRowCount(0);
        for (Vehiculo v : lista) {
            modeloTabla.addRow(new Object[]{
                v.getIdRegistro(),
                v.getTipo(),
                v.getIdentificador(),
                v.getPropietario(),
                v.getFechaIngreso().format(formato),
                v.getFechaSalida() != null ? v.getFechaSalida().format(formato) : "DENTRO",
                v.isConLavado() ? "Sí" : "No",
                String.format("$%,.0f", v.calcularTotalAPagar())
            });
        }
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Aviso / Validación", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new VentanaParkLibre().setVisible(true));
    }
}