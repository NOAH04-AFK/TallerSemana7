package zodiaco;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class MainFrameGUI {
    private JPanel panel;
    private JTabbedPane tabbedPane1;
    private JTextField txtID;
    private JTextField txtNombre;
    private JComboBox cmbRango;
    private JTextField textField1;
    private JSpinner spnPoder;
    private JTextField txtMision;
    private JSpinner spnDificultad;
    private JTextField txtRecompensa;
    private JButton btnRegistrar;
    private JButton btnModificar;
    private JButton btnEliminar;
    private JButton btnLimpiar;
    private JButton btnCargarID;
    private JTable tabla;
    private JButton btnRefrescar;
    private JTextArea txtInforme;
    private JButton generarInformeButton;
    private JLabel txtConstelacion;
    private CaballeroRepository repo = new CaballeroRepository();
    private NumberFormat nf = NumberFormat.getNumberInstance(new Locale("es", "EC"));
    private DefaultTableModel modeloTabla;

    public MainFrameGUI() {
        inicializarTabla();
        configurarSpinnersYCombos();
        cargarDatosDemo();
        btnRegistrar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    String id = txtID.getText().trim();
                    String nombre = txtNombre.getText().trim();
                    String constelacion = textField1.getText().trim();
                    String mision = txtMision.getText().trim();
                    String rango = (String) cmbRango.getSelectedItem();

                    int poder = (int) spnPoder.getValue();
                    int dificultad = (int) spnDificultad.getValue();

                    if(id.isEmpty()) throw new Exception("El ID es obligatorion.");
                    if (nombre.isEmpty()) throw new Exception("El nombre es Obligatorio");

                    double rec = Double.parseDouble(txtRecompensa.getText().trim().replace(",", "."));

                    Caballero c = new Caballero(id,nombre,rango,constelacion,poder,mision,dificultad,rec);

                    if (!repo.registrar(c)) {
                        JOptionPane.showMessageDialog(null,"El ID" + c.getId() + "ya existe", "Error",JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    refrescarTabla();
                    limpiarFormulario();
                    JOptionPane.showMessageDialog(null,"Registrado exitosamente.","Error", JOptionPane.INFORMATION_MESSAGE);

                } catch (Exception ex){
                    JOptionPane.showMessageDialog(null,"Error:" + ex.getMessage(), "Validacion", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        btnModificar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    String id = txtID.getText().trim();
                    if (id.isEmpty()) throw new Exception("Ingrese el ID a modificar.");
                    if (!repo.existeId(id)) throw new Exception("ID no encontrado: " + id);

                    String nombre = txtNombre.getText().trim();
                    String cons = txtConstelacion.getText().trim();
                    String mision = txtMision.getText().trim();
                    String rango = (String) cmbRango.getSelectedItem();
                    int poder = (int) spnPoder.getValue();
                    int dific = (int) spnDificultad.getValue();

                    double rec = Double.parseDouble(txtRecompensa.getText().trim().replace(",", "."));

                    repo.modificar(id, nombre, rango, cons, poder, mision, dific, rec);

                    refrescarTabla();
                    limpiarFormulario();
                    JOptionPane.showMessageDialog(null, "Modificado correctamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);

                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(null, "Error: " + ex.getMessage(), "Validación", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        btnEliminar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String id = txtID.getText().trim();
                if (id.isEmpty()) {
                    JOptionPane.showMessageDialog(null, "Ingrese el ID a eliminar.", "Aviso", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                int confirm = JOptionPane.showConfirmDialog(null, "¿Eliminar a: " + id + "?", "Confirmar", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    if (repo.eliminar(id)) {
                        refrescarTabla();
                        limpiarFormulario();
                        JOptionPane.showMessageDialog(null, "Eliminado.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(null, "ID no encontrado.", "Aviso", JOptionPane.WARNING_MESSAGE);
                    }
                }
            }
        });
        btnCargarID.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String id = JOptionPane.showInputDialog(null, "Ingrese el ID:", "Buscar", JOptionPane.QUESTION_MESSAGE);
                if (id == null || id.trim().isEmpty()) return;

                Caballero c = repo.buscarPorId(id.trim());
                if (c == null) {
                    JOptionPane.showMessageDialog(null, "No se encontró el ID.", "Aviso", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                txtID.setText(c.getId());
                txtNombre.setText(c.getNombre());
                cmbRango.setSelectedItem(c.getRango());
                txtConstelacion.setText(c.getConstelacion());
                spnPoder.setValue(c.getNivelPoder());
                txtMision.setText(c.getMision());
                spnDificultad.setValue(c.getNivelDificultad());
                txtRecompensa.setText(String.valueOf(c.getRecompensa()));
            }
        });
        btnLimpiar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                limpiarFormulario();
                JOptionPane.showMessageDialog(null,"Todos los campos han sido limpiados","Limpiar",JOptionPane.INFORMATION_MESSAGE);
            }
        });
        btnRefrescar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refrescarTabla();
                JOptionPane.showMessageDialog(null,"Tabla ha sido actualizada con los ultimos datos","Refrescado",JOptionPane.INFORMATION_MESSAGE);
            }
        });
        generarInformeButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                List<Caballero> lista = repo.listar();
                if (lista.isEmpty()) {
                    txtInforme.setText("No hay caballeros registrados.");
                    return;
                }

                StringBuilder sb = new StringBuilder();
                String sep = "═".repeat(100) + "\n";
                sb.append(sep).append(String.format("%-35s", "  INFORME FINANCIERO DEL SANTUARIO DE ATENA")).append("\n").append(sep);

                String fmt = "%-6s %-20s %-8s %-14s %-5s %-20s %12s %12s %12s %12s%n";
                sb.append(String.format(fmt, "ID", "Nombre", "Rango", "Constel.", "Poder", "Misión", "Recompensa", "Fondo", "Impuesto", "Neta"));
                sb.append("─".repeat(100)).append("\n");

                double tRec = 0, tFon = 0, tImp = 0, tNet = 0;

                for (Caballero c : lista) {
                    double fon = c.calcularAporteFondo();
                    double imp = c.calcularImpuesto();
                    double net = c.calcularRecompensaNeta();

                    String nombreCorto = c.getNombre().length() > 19 ? c.getNombre().substring(0, 18) + "…" : c.getNombre();
                    String consCorta = c.getConstelacion().length() > 13 ? c.getConstelacion().substring(0, 12) + "…" : c.getConstelacion();
                    String misionCorta = c.getMision().length() > 19 ? c.getMision().substring(0, 18) + "…" : c.getMision();

                    nf.setMaximumFractionDigits(2); nf.setMinimumFractionDigits(2);

                    sb.append(String.format(fmt, c.getId(), nombreCorto, c.getRango(), consCorta,
                            c.getNivelPoder(), misionCorta, nf.format(c.getRecompensa()),
                            nf.format(fon), nf.format(imp), nf.format(net)));

                    tRec += c.getRecompensa(); tFon += fon; tImp += imp; tNet += net;
                }

                sb.append("─".repeat(100)).append("\n");
                sb.append(String.format(fmt, "", "TOTALES", "", "", "", "", nf.format(tRec), nf.format(tFon), nf.format(tImp), nf.format(tNet)));
                sb.append(sep).append("  Total registrados: ").append(lista.size()).append("\n").append(sep);

                txtInforme.setText(sb.toString());
            }
        });
    }

    private void inicializarTabla() {
        String[] cols = {"ID", "Nombre", "Rango", "Constelación", "Poder", "Misión", "Dific.", "Recompensa"};
        modeloTabla = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tabla.setModel(modeloTabla);
        tabla.setRowHeight(24);

        // 1. Fuente en Negrita (Bold)
        tabla.getTableHeader().setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 13));
        // 2. Color de letra dorado (RGB: 184, 134, 11)
        tabla.getTableHeader().setForeground(new java.awt.Color(184, 134, 11));
        // 3. Color de fondo blanco/gris claro
        tabla.getTableHeader().setBackground(new java.awt.Color(250, 250, 250));

        tabla.getTableHeader().setReorderingAllowed(false);
    }

    private void configurarSpinnersYCombos() {
        spnPoder.setModel(new SpinnerNumberModel(5, 1, 10, 1));
        spnDificultad.setModel(new SpinnerNumberModel(3, 1, 5, 1));

        if (cmbRango.getItemCount() == 0) {
            cmbRango.setModel(new DefaultComboBoxModel<>(new String[]{"Bronce", "Plata", "Oro"}));
        }
    }

    private void refrescarTabla() {
        modeloTabla.setRowCount(0);
        nf.setMaximumFractionDigits(2);
        nf.setMinimumFractionDigits(2);
        for (Caballero c : repo.listar()) {
            modeloTabla.addRow(new Object[]{
                    c.getId(), c.getNombre(), c.getRango(), c.getConstelacion(),
                    c.getNivelPoder(), c.getMision(), c.getNivelDificultad(),
                    nf.format(c.getRecompensa())
            });
        }
    }

    private void limpiarFormulario() {
        txtID.setText(""); txtNombre.setText(""); txtConstelacion.setText(""); txtMision.setText(""); txtRecompensa.setText("");
        cmbRango.setSelectedIndex(0); spnPoder.setValue(5); spnDificultad.setValue(3);
    }

    private void cargarDatosDemo() {
        // Datos para CP-01 y CP-03 (Recompensa 150,000 - Impuesto normal)
        repo.registrar(new Caballero("C001", "Seiya de Pegaso", "Bronce", "Pegaso", 7, "Proteger a Saori", 4, 150000));

        // Datos para CP-06 (Recompensa 80,000 - Sin impuesto porque es menor a 100,000)
        repo.registrar(new Caballero("C003", "Hyoga del Cisne", "Bronce", "Cisne", 6, "Infiltrar el Santuario", 3, 80000));
        // Datos para CP-04 (Recompensa 500,000 - Caballero de Oro con impuesto alto)
        repo.registrar(new Caballero("C004", "Shaka de Virgo", "Oro", "Virgo", 10, "Defender las 12 Casas", 5, 500000));
        refrescarTabla();
    }


    public static void main(String[] args) {
        JFrame frame = new JFrame("MainFrameGUI");
        frame.setContentPane(new MainFrameGUI().panel);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.pack();
        frame.setVisible(true);
    }
}
