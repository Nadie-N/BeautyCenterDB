/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package Vista;

import Conexion.ConexionDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;


/**
 *
 * @author nekom
 */
public class FrmRegistrarPago extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(FrmRegistrarPago.class.getName());

    // Guardamos los IDs reales asociados a cada texto visible en los combos
    private final Map<String, Integer> mapaClientes = new HashMap<>();
    private final Map<String, Integer> mapaCitas = new HashMap<>();
    private final Map<Integer, DatosCita> datosCitas = new HashMap<>();

   

    private static class DatosCita {
        final String servicio;
        final double precio;

        DatosCita(String servicio, double precio) {
            this.servicio = servicio;
            this.precio = precio;
        }
    }
    
    /**
     * Creates new form FrmRegistrarPago
     */
    public FrmRegistrarPago() {
        initComponents();
        setLocationRelativeTo(null);
        configurarFormulario();
        cargarClientes();
    }

    private void configurarFormulario() {
        txtServicio.setEditable(false);
        txtPrecio.setEditable(false);
        txtTotal.setEditable(false);
        txtDescuento.setText("0.00");
        txtTotal.setText("0.00");

        // Evento al cambiar el cliente seleccionado
        cmbCliente.addActionListener(e -> {
            String seleccionado = (String) cmbCliente.getSelectedItem();
            limpiarDatosCita();

            if (seleccionado != null && mapaClientes.containsKey(seleccionado)) {
                int idCliente = mapaClientes.get(seleccionado);
                cargarCitasPorCliente(idCliente);
            } else {
                cmbCita.setModel(new DefaultComboBoxModel<>(new String[]{"Seleccione una cita"}));
            }
        });

        // Evento al cambiar la cita seleccionada
        cmbCita.addActionListener(e -> {
            String seleccionada = (String) cmbCita.getSelectedItem();
            if (seleccionada != null && mapaCitas.containsKey(seleccionada)) {
                int idCita = mapaCitas.get(seleccionada);
                DatosCita info = datosCitas.get(idCita);
                if (info != null) {
                    txtServicio.setText(info.servicio);
                    txtPrecio.setText(String.format("%.2f", info.precio));
                    calcularTotal();
                }
            } else {
                limpiarDatosCita();
            }
        });
    }

    private void limpiarDatosCita() {
        txtServicio.setText("");
        txtPrecio.setText("");
        txtDescuento.setText("0.00");
        txtTotal.setText("0.00");
    }

    private void cargarClientes() {
    DefaultComboBoxModel<String> modelo = new DefaultComboBoxModel<>();
    modelo.addElement("Seleccione un cliente");
    mapaClientes.clear();

      String sql = "SELECT IdClientes, Nombre, Apellido FROM Clientes WHERE Estado = 1 ORDER BY Nombre, Apellido";

      try (Connection con = ConexionDB.getConnection();
         PreparedStatement ps = con.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        while (rs.next()) {
            int id = rs.getInt("IdClientes");
            String nombreCompleto = rs.getString("Nombre") + " " + rs.getString("Apellido");
            modelo.addElement(nombreCompleto);
            mapaClientes.put(nombreCompleto, id);
        }
        cmbCliente.setModel(modelo);

      } catch (SQLException e) {
        JOptionPane.showMessageDialog(this, "Error al cargar clientes: " + e.getMessage());
       }
    }

             private void cargarCitasPorCliente(int idCliente) {
        DefaultComboBoxModel<String> modelo = new DefaultComboBoxModel<>();
        modelo.addElement("Seleccione una cita");
        mapaCitas.clear();
        datosCitas.clear();

        // Usamos LEFT JOIN y LTRIM(RTRIM()) para que no falle si hay espacios
        String sql = "SELECT c.IdCita, c.FechaCita, c.HoraCita, "
                   + "STRING_AGG(s.NombreServicio, ', ') AS Servicios, "
                   + "SUM(dc.Precio * dc.Cantidad) AS Subtotal "
                   + "FROM Citas c "
                   + "LEFT JOIN DetalleCita dc ON c.IdCita = dc.IdCita "
                   + "LEFT JOIN Servicios s ON dc.IdServicio = s.IdServicio "
                   + "WHERE c.IdCliente = ? AND LTRIM(RTRIM(c.Estado)) = 'Pendiente' "
                   + "GROUP BY c.IdCita, c.FechaCita, c.HoraCita";

        try (Connection con = ConexionDB.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idCliente);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int idCita = rs.getInt("IdCita");
                    String fecha = rs.getString("FechaCita");
                    String hora = rs.getString("HoraCita");
                    String etiqueta = "Cita #" + idCita + " - " + fecha + " " + hora;
                    
                    String servicios = rs.getString("Servicios");
                    if (servicios == null) servicios = "Sin servicios";
                    
                    double precio = rs.getDouble("Subtotal");
                    if (rs.wasNull()) precio = 0.0;

                    modelo.addElement(etiqueta);
                    mapaCitas.put(etiqueta, idCita);
                    datosCitas.put(idCita, new DatosCita(servicios, precio));
                }
            }
            cmbCita.setModel(modelo);

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al cargar citas: " + e.getMessage());
        }
    }

    private double calcularTotal() {
        try {
            if (txtPrecio.getText().trim().isEmpty()) {
                txtTotal.setText("0.00");
                return 0.0;
            }

            double precio = Double.parseDouble(txtPrecio.getText().trim());
            String textoDescuento = txtDescuento.getText().trim();
            double descuento = textoDescuento.isEmpty() ? 0.0 : Double.parseDouble(textoDescuento);

            if (descuento < 0) {
                JOptionPane.showMessageDialog(this, "El descuento no puede ser negativo.");
                txtDescuento.setText("0.00");
                descuento = 0.0;
            }

            if (descuento > precio) {
                JOptionPane.showMessageDialog(this, "El descuento no puede ser mayor al precio del servicio.");
                return -1;
            }

            double total = precio - descuento;
            txtTotal.setText(String.format("%.2f", total));
            return total;

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Ingresa un valor numérico válido en Descuento.");
            return -1;
        }
    }

    private void limpiarFormulario() {
        if (cmbCliente.getItemCount() > 0) {
            cmbCliente.setSelectedIndex(0);
        }
        cmbCita.setModel(new DefaultComboBoxModel<>(new String[]{"Seleccione una cita"}));
        if (cmbMetodoPago.getItemCount() > 0) {
            cmbMetodoPago.setSelectedIndex(0);
        }
        limpiarDatosCita();
    }
    
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        cmbCliente = new javax.swing.JComboBox<>();
        jLabel1 = new javax.swing.JLabel();
        btnGuardar = new javax.swing.JButton();
        jPanel3 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        btnCalcular = new javax.swing.JButton();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        cmbCita = new javax.swing.JComboBox<>();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        txtServicio = new javax.swing.JTextField();
        jLabel9 = new javax.swing.JLabel();
        txtDescuento = new javax.swing.JTextField();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        txtPrecio = new javax.swing.JTextField();
        cmbMetodoPago = new javax.swing.JComboBox<>();
        txtTotal = new javax.swing.JTextField();
        btnLimpiar = new javax.swing.JButton();
        btnCancelar = new javax.swing.JButton();

        jPanel1.setBackground(new java.awt.Color(254, 233, 233));

        cmbCliente.setBackground(new java.awt.Color(220, 97, 97));
        cmbCliente.setForeground(new java.awt.Color(255, 255, 255));
        cmbCliente.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Seleccione un cliente" }));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(194, 31, 31));
        jLabel1.setText("REGISTRO DE PAGOS");

        btnGuardar.setBackground(new java.awt.Color(220, 97, 97));
        btnGuardar.setForeground(new java.awt.Color(255, 255, 255));
        btnGuardar.setText("Guardar");
        btnGuardar.addActionListener(this::btnGuardarActionPerformed);

        jPanel3.setBackground(new java.awt.Color(220, 97, 97));

        jLabel2.setFont(new java.awt.Font("Serif", 1, 18)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(255, 255, 255));
        jLabel2.setText("BEAUTY CENTER");

        jLabel3.setFont(new java.awt.Font("Segoe UI Light", 1, 14)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(255, 255, 255));
        jLabel3.setText("Bienvenido Empleado");

        jLabel6.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/60instagramhighlighticons57_112079 (1).png"))); // NOI18N

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel6)
                .addGap(16, 16, 16))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jLabel2)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel3))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(14, 14, 14)
                        .addComponent(jLabel6)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        btnCalcular.setBackground(new java.awt.Color(220, 97, 97));
        btnCalcular.setForeground(new java.awt.Color(255, 255, 255));
        btnCalcular.setText("Calcular");
        btnCalcular.addActionListener(this::btnCalcularActionPerformed);

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(194, 31, 31));
        jLabel4.setText("Cita");

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(194, 31, 31));
        jLabel5.setText("Cliente");

        cmbCita.setBackground(new java.awt.Color(220, 97, 97));
        cmbCita.setForeground(new java.awt.Color(255, 255, 255));
        cmbCita.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Seleccione una cita" }));

        jLabel7.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(194, 31, 31));

        jLabel8.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(194, 31, 31));
        jLabel8.setText("Servicio");

        jLabel9.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(194, 31, 31));
        jLabel9.setText("Precio");

        jLabel10.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(194, 31, 31));
        jLabel10.setText("Descuento");

        jLabel11.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel11.setForeground(new java.awt.Color(194, 31, 31));
        jLabel11.setText("Método de pago");

        cmbMetodoPago.setBackground(new java.awt.Color(220, 97, 97));
        cmbMetodoPago.setForeground(new java.awt.Color(255, 255, 255));
        cmbMetodoPago.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Seleccione método de pago", "Efectivo", "Tarjeta", "Transferencia bancaria" }));

        txtTotal.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        txtTotal.setForeground(new java.awt.Color(194, 31, 31));
        txtTotal.setText("TOTAL A PAGAR");

        btnLimpiar.setBackground(new java.awt.Color(220, 97, 97));
        btnLimpiar.setForeground(new java.awt.Color(255, 255, 255));
        btnLimpiar.setText("Limpiar");
        btnLimpiar.addActionListener(this::btnLimpiarActionPerformed);

        btnCancelar.setBackground(new java.awt.Color(220, 97, 97));
        btnCancelar.setForeground(new java.awt.Color(255, 255, 255));
        btnCancelar.setText("Cancelar");
        btnCancelar.addActionListener(this::btnCancelarActionPerformed);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(32, 32, 32)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel1Layout.createSequentialGroup()
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(jLabel8)
                                    .addComponent(txtServicio, javax.swing.GroupLayout.DEFAULT_SIZE, 252, Short.MAX_VALUE)
                                    .addComponent(jLabel10)
                                    .addComponent(txtDescuento))
                                .addGap(18, 18, 18)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(jLabel11)
                                            .addComponent(jLabel9))
                                        .addGap(0, 0, Short.MAX_VALUE))
                                    .addComponent(txtPrecio)
                                    .addComponent(cmbMetodoPago, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                            .addComponent(jLabel1, javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel4, javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(cmbCliente, javax.swing.GroupLayout.Alignment.LEADING, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel5, javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(cmbCita, javax.swing.GroupLayout.Alignment.LEADING, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel7, javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtTotal, javax.swing.GroupLayout.Alignment.LEADING))
                        .addGap(16, 16, 16)))
                .addContainerGap())
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(49, 49, 49)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnGuardar, javax.swing.GroupLayout.PREFERRED_SIZE, 176, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnLimpiar, javax.swing.GroupLayout.PREFERRED_SIZE, 176, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 87, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(btnCancelar, javax.swing.GroupLayout.DEFAULT_SIZE, 176, Short.MAX_VALUE)
                    .addComponent(btnCalcular, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(77, 77, 77))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(13, 13, 13)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel5)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cmbCliente, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cmbCita, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel8)
                    .addComponent(jLabel9))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtServicio, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtPrecio, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel7)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel10)
                    .addComponent(jLabel11))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtDescuento, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbMetodoPago, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(txtTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnGuardar, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCalcular, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnLimpiar, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCancelar, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(0, 10, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnCalcularActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCalcularActionPerformed
        // TODO add your handling code here:
        calcularTotal();
    }//GEN-LAST:event_btnCalcularActionPerformed

    private void btnGuardarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarActionPerformed
                                       
        String clienteSel = (String) cmbCliente.getSelectedItem();
        String citaSel = (String) cmbCita.getSelectedItem();
        String metodoPago = (String) cmbMetodoPago.getSelectedItem();

        if (clienteSel == null || !mapaClientes.containsKey(clienteSel)) { JOptionPane.showMessageDialog(this, "Selecciona un cliente."); return; }
        if (citaSel == null || !mapaCitas.containsKey(citaSel)) { JOptionPane.showMessageDialog(this, "Selecciona una cita."); return; }
        if (metodoPago == null || "Seleccione método de pago".equals(metodoPago)) { JOptionPane.showMessageDialog(this, "Selecciona un método de pago."); return; }

        double total = calcularTotal();
        if (total < 0) return;

        int idCita = mapaCitas.get(citaSel);
        String textoDescuento = txtDescuento.getText().trim();
        double descuento = textoDescuento.isEmpty() ? 0.0 : Double.parseDouble(textoDescuento);

        String sqlInsert = "INSERT INTO Pagos (IdCita, FechaPago, Descuento, Total, MetodoPago, Estado) VALUES (?, GETDATE(), ?, ?, ?, 'Pagado')";
        String sqlUpdateCita = "UPDATE Citas SET Estado = 'Pagada' WHERE IdCita = ?";

        try (Connection con = ConexionDB.getConnection()) {
            try (PreparedStatement ps = con.prepareStatement(sqlInsert)) {
                ps.setInt(1, idCita);
                ps.setDouble(2, descuento);
                ps.setDouble(3, total);
                ps.setString(4, metodoPago);
                ps.executeUpdate();
            }

            try (PreparedStatement psUpdate = con.prepareStatement(sqlUpdateCita)) {
                psUpdate.setInt(1, idCita);
                psUpdate.executeUpdate();
            }

            JOptionPane.showMessageDialog(this, "¡Pago registrado correctamente!");
            limpiarFormulario();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error al guardar el pago: " + e.getMessage());
        }
          
    }//GEN-LAST:event_btnGuardarActionPerformed

    private void btnLimpiarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarActionPerformed
        // TODO add your handling code here:
        limpiarFormulario();
    }//GEN-LAST:event_btnLimpiarActionPerformed

    private void btnCancelarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelarActionPerformed
        // TODO add your handling code here:
        dispose();
    }//GEN-LAST:event_btnCancelarActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new FrmRegistrarPago().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCalcular;
    private javax.swing.JButton btnCancelar;
    private javax.swing.JButton btnGuardar;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JComboBox<String> cmbCita;
    private javax.swing.JComboBox<String> cmbCliente;
    private javax.swing.JComboBox<String> cmbMetodoPago;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JTextField txtDescuento;
    private javax.swing.JTextField txtPrecio;
    private javax.swing.JTextField txtServicio;
    private javax.swing.JTextField txtTotal;
    // End of variables declaration//GEN-END:variables

    public FrmRegistrarPago(int idClientePreseleccionado, int idCitaPreseleccionada) {
    this();
    seleccionarClienteYCita(idClientePreseleccionado, idCitaPreseleccionada);
     }

    private void seleccionarClienteYCita(int idCliente, int idCita) {
        for (Map.Entry<String, Integer> entry : mapaClientes.entrySet()) {
             if (entry.getValue() == idCliente) {
             cmbCliente.setSelectedItem(entry.getKey());
             break;
             }
            }
        for (Map.Entry<String, Integer> entry : mapaCitas.entrySet()) {
             if (entry.getValue() == idCita) {
             cmbCita.setSelectedItem(entry.getKey());
             break;
             }
         }
    }  

}


