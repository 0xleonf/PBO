package com.keuangan.ui;

import com.formdev.flatlaf.FlatClientProperties;
import com.keuangan.config.DatabaseConfig;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.IOException;
import java.sql.SQLException;

public class DatabaseSettingsDialog extends JDialog {
    private final JTextField txtHost = new JTextField(DatabaseConfig.getHost(), 22);
    private final JTextField txtPort = new JTextField(DatabaseConfig.getPort(), 22);
    private final JTextField txtDatabase = new JTextField(DatabaseConfig.getDatabase(), 22);
    private final JTextField txtUsername = new JTextField(DatabaseConfig.getUsername(), 22);
    private final JPasswordField txtPassword = new JPasswordField(DatabaseConfig.getPassword(), 22);
    private JButton btnCancel;
    private JButton btnSaveAndConnect;
    private JLabel lblStatus;
    private boolean connected = false;

    public DatabaseSettingsDialog(Frame owner) {
        super(owner, "MySQL Connection Settings", true);
        initUI();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(Color.WHITE);
        root.setBorder(new EmptyBorder(20, 22, 18, 22));

        JLabel title = new JLabel("MySQL Database Connection");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        title.setForeground(new Color(17, 24, 39));

        JLabel subtitle = new JLabel("Configuration is saved to db.properties");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitle.setForeground(new Color(107, 114, 128));

        JPanel header = new JPanel(new GridLayout(2, 1, 0, 2));
        header.setOpaque(false);
        header.add(title);
        header.add(subtitle);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 0, 6, 12);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addRow(formPanel, gbc, 0, "Host", txtHost);
        addRow(formPanel, gbc, 1, "Port", txtPort);
        addRow(formPanel, gbc, 2, "Database", txtDatabase);
        addRow(formPanel, gbc, 3, "Username", txtUsername);
        addRow(formPanel, gbc, 4, "Password", txtPassword);

        txtPassword.putClientProperty(FlatClientProperties.STYLE, "showRevealButton: true");

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttonPanel.setOpaque(false);

        lblStatus = new JLabel("");
        lblStatus.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblStatus.setForeground(new Color(107, 114, 128));

        btnCancel = new JButton("Cancel");
        btnCancel.setPreferredSize(new Dimension(88, 34));
        btnCancel.addActionListener(e -> dispose());

        btnSaveAndConnect = new JButton("Save & Connect");
        btnSaveAndConnect.setPreferredSize(new Dimension(165, 34));
        btnSaveAndConnect.putClientProperty(FlatClientProperties.STYLE,
            "background: #111827; foreground: #FFFFFF; font: bold; borderWidth: 0");
        btnSaveAndConnect.addActionListener(e -> saveAndConnect());

        buttonPanel.add(lblStatus);
        buttonPanel.add(btnCancel);
        buttonPanel.add(btnSaveAndConnect);

        root.add(header, BorderLayout.NORTH);
        root.add(formPanel, BorderLayout.CENTER);
        root.add(buttonPanel, BorderLayout.SOUTH);

        setContentPane(root);
        pack();
        setResizable(false);
        setLocationRelativeTo(getOwner());
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, JComponent field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lbl.setForeground(new Color(55, 65, 81));
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(6, 0, 6, 0);
        field.setPreferredSize(new Dimension(230, 34));
        panel.add(field, gbc);
        gbc.insets = new Insets(6, 0, 6, 12);
    }

    private void saveAndConnect() {
        String host = txtHost.getText().trim();
        String port = txtPort.getText().trim();
        String db = txtDatabase.getText().trim();
        String user = txtUsername.getText().trim();
        String pass = new String(txtPassword.getPassword());

        if (host.isEmpty() || port.isEmpty() || db.isEmpty() || user.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Host, Port, Database Name, and Username are required.",
                "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        btnSaveAndConnect.setEnabled(false);
        btnCancel.setEnabled(false);
        lblStatus.setText("Saving...");

        new Thread(() -> {
            try {
                DatabaseConfig.saveProperties(host, port, db, user, pass);
                DatabaseConfig.initializeDatabase();
                SwingUtilities.invokeLater(() -> {
                    connected = true;
                    lblStatus.setText("");
                    btnSaveAndConnect.setEnabled(true);
                    btnCancel.setEnabled(true);
                    JOptionPane.showMessageDialog(this, "Successfully connected to MySQL database!",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                    dispose();
                });
            } catch (IOException ex) {
                SwingUtilities.invokeLater(() -> {
                    lblStatus.setText("");
                    btnSaveAndConnect.setEnabled(true);
                    btnCancel.setEnabled(true);
                    JOptionPane.showMessageDialog(this, "Failed to save db.properties: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
                });
            } catch (SQLException ex) {
                SwingUtilities.invokeLater(() -> {
                    lblStatus.setText("");
                    btnSaveAndConnect.setEnabled(true);
                    btnCancel.setEnabled(true);
                    JOptionPane.showMessageDialog(this,
                        "Failed to connect to MySQL:\n" + ex.getMessage() +
                        "\n\nEnsure the MySQL service is running and credentials are correct.",
                        "Connection Failed", JOptionPane.ERROR_MESSAGE);
                });
            }
        }, "db-settings-save").start();
    }

    public boolean isConnected() {
        return connected;
    }
}
