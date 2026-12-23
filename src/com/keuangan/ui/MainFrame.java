package com.keuangan.ui;

import com.formdev.flatlaf.FlatClientProperties;
import com.keuangan.config.DatabaseConfig;
import com.keuangan.dao.TransaksiDAO;
import com.keuangan.dao.TransaksiDAOImpl;
import com.keuangan.model.JenisTransaksi;
import com.keuangan.model.RingkasanKeuangan;
import com.keuangan.model.Transaksi;
import com.keuangan.util.CurrencyFormatter;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;

public class MainFrame extends JFrame {
    // Palette — calm editorial fintech
    private static final Color CANVAS_BG = new Color(247, 248, 250);
    private static final Color SURFACE_BG = Color.WHITE;
    private static final Color SUBTLE_BG = new Color(243, 244, 246);
    private static final Color BORDER_HAIRLINE = new Color(229, 231, 235);
    private static final Color INK_PRIMARY = new Color(17, 24, 39);
    private static final Color INK_SECONDARY = new Color(107, 114, 128);
    private static final Color EMERALD = new Color(5, 150, 105);
    private static final Color EMERALD_SOFT = new Color(236, 253, 245);
    private static final Color ROSE = new Color(220, 38, 38);
    private static final Color ROSE_SOFT = new Color(254, 242, 242);

    private static final String[] KATEGORI_PEMASUKAN = {
        "Salary", "Bonus", "Investment", "Sales", "Gift", "Other"
    };
    private static final String[] KATEGORI_PENGELUARAN = {
        "Food & Drinks", "Transportation", "Shopping", "Bills", "Entertainment", "Health", "Education", "Other"
    };
    private static final DateTimeFormatter DISPLAY_DATE_FMT =
        DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH);

    private final TransaksiDAO transaksiDAO = new TransaksiDAOImpl();
    private final AtomicInteger loadSeq = new AtomicInteger(0);
    private List<Transaksi> currentRows = new ArrayList<>();
    private Integer selectedId = null;

    // Header
    private JLabel lblDbStatus;

    // Summary
    private JLabel lblTotalPemasukan;
    private JLabel lblTotalPengeluaran;
    private JLabel lblSaldo;

    // Form
    private JLabel lblFormTitle;
    private JToggleButton tglPemasukan;
    private JToggleButton tglPengeluaran;
    private JTextField txtTanggal;
    private JComboBox<String> cmbKategori;
    private JTextField txtNominal;
    private JTextField txtKeterangan;
    private JButton btnSimpan;
    private JButton btnBatal;
    private JButton btnHapus;
    private JLabel lblActionStatus;

    // Table & Filter
    private JLabel lblRowCount;
    private JComboBox<String> cmbFilterJenis;
    private JTextField txtSearch;
    private JTable table;
    private DefaultTableModel tableModel;

    public MainFrame() {
        setTitle("Finance Tracker");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1080, 680));
        setPreferredSize(new Dimension(1180, 740));

        initUI();
        initializeAndLoadData();

        pack();
        setLocationRelativeTo(null);
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout(0, 18));
        root.setBackground(CANVAS_BG);
        root.setBorder(new EmptyBorder(20, 24, 22, 24));

        JPanel topSection = new JPanel(new BorderLayout(0, 16));
        topSection.setOpaque(false);
        topSection.add(createHeaderPanel(), BorderLayout.NORTH);
        topSection.add(createSummaryPanel(), BorderLayout.CENTER);

        JPanel mainSection = new JPanel(new BorderLayout(18, 0));
        mainSection.setOpaque(false);
        mainSection.add(createFormPanel(), BorderLayout.WEST);
        mainSection.add(createTablePanel(), BorderLayout.CENTER);

        root.add(topSection, BorderLayout.NORTH);
        root.add(mainSection, BorderLayout.CENTER);

        setContentPane(root);
    }

    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel titleBox = new JPanel(new GridLayout(2, 1, 0, 2));
        titleBox.setOpaque(false);

        JLabel title = new JLabel("Finance Tracker");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(INK_PRIMARY);

        JLabel subtitle = new JLabel("Track your daily income & expense cash flow");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(INK_SECONDARY);

        titleBox.add(title);
        titleBox.add(subtitle);

        JPanel rightBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        rightBox.setOpaque(false);

        lblDbStatus = new JLabel("● Connecting...");
        lblDbStatus.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblDbStatus.setOpaque(true);
        lblDbStatus.setBorder(new EmptyBorder(6, 12, 6, 12));
        lblDbStatus.putClientProperty(FlatClientProperties.STYLE, "arc: 999");

        JButton btnSettings = new JButton("DB Settings");
        btnSettings.setPreferredSize(new Dimension(124, 32));
        btnSettings.putClientProperty(FlatClientProperties.STYLE,
            "background: #FFFFFF; foreground: #374151; borderColor: #D1D5DB; borderWidth: 1");
        btnSettings.addActionListener(e -> openDatabaseSettings());

        rightBox.add(lblDbStatus);
        rightBox.add(btnSettings);

        header.add(titleBox, BorderLayout.WEST);
        header.add(rightBox, BorderLayout.EAST);
        return header;
    }

    private JPanel createSummaryPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 3, 16, 0));
        panel.setOpaque(false);

        lblTotalPemasukan = new JLabel("Rp 0");
        lblTotalPengeluaran = new JLabel("Rp 0");
        lblSaldo = new JLabel("Rp 0");

        panel.add(createSummaryCard("TOTAL INCOME", lblTotalPemasukan, EMERALD));
        panel.add(createSummaryCard("TOTAL EXPENSE", lblTotalPengeluaran, ROSE));
        panel.add(createSummaryCard("NET BALANCE", lblSaldo, INK_PRIMARY));

        return panel;
    }

    private JPanel createSummaryCard(String label, JLabel valueLabel, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBackground(SURFACE_BG);
        card.setBorder(new CompoundBorder(
            new LineBorder(BORDER_HAIRLINE, 1, true),
            new EmptyBorder(16, 20, 16, 20)
        ));
        card.putClientProperty(FlatClientProperties.STYLE, "arc: 12");

        JPanel topRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        topRow.setOpaque(false);

        JLabel dot = new JLabel("●");
        dot.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        dot.setForeground(accentColor);

        JLabel lblTitle = new JLabel(label);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblTitle.setForeground(INK_SECONDARY);

        topRow.add(dot);
        topRow.add(lblTitle);

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        valueLabel.setForeground(INK_PRIMARY);

        card.add(topRow, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private JPanel createFormPanel() {
        JPanel card = new JPanel(new BorderLayout(0, 14));
        card.setBackground(SURFACE_BG);
        card.setPreferredSize(new Dimension(340, 0));
        card.setBorder(new CompoundBorder(
            new LineBorder(BORDER_HAIRLINE, 1, true),
            new EmptyBorder(20, 20, 20, 20)
        ));
        card.putClientProperty(FlatClientProperties.STYLE, "arc: 12");

        lblFormTitle = new JLabel("Record Transaction");
        lblFormTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblFormTitle.setForeground(INK_PRIMARY);

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        // Segmented Toggle: Income | Expense
        JPanel segmented = new JPanel(new GridLayout(1, 2, 4, 0));
        segmented.setBackground(SUBTLE_BG);
        segmented.setBorder(new EmptyBorder(4, 4, 4, 4));
        segmented.putClientProperty(FlatClientProperties.STYLE, "arc: 10");

        tglPemasukan = new JToggleButton("Income", true);
        tglPengeluaran = new JToggleButton("Expense", false);

        ButtonGroup group = new ButtonGroup();
        group.add(tglPemasukan);
        group.add(tglPengeluaran);

        tglPemasukan.addActionListener(e -> onJenisChanged());
        tglPengeluaran.addActionListener(e -> onJenisChanged());

        segmented.add(tglPemasukan);
        segmented.add(tglPengeluaran);

        // Tanggal
        txtTanggal = new JTextField(LocalDate.now().toString());
        txtTanggal.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "YYYY-MM-DD");

        JButton btnToday = new JButton("Today");
        btnToday.setPreferredSize(new Dimension(78, 34));
        btnToday.putClientProperty(FlatClientProperties.STYLE,
            "background: #F3F4F6; foreground: #374151; borderWidth: 0");
        btnToday.addActionListener(e -> txtTanggal.setText(LocalDate.now().toString()));

        JPanel datePanel = new JPanel(new BorderLayout(6, 0));
        datePanel.setOpaque(false);
        datePanel.add(txtTanggal, BorderLayout.CENTER);
        datePanel.add(btnToday, BorderLayout.EAST);

        // Kategori
        cmbKategori = new JComboBox<>(KATEGORI_PEMASUKAN);

        // Nominal with "Rp" leading prefix
        txtNominal = new JTextField();
        txtNominal.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "0");
        JLabel rpPrefix = new JLabel("  Rp ");
        rpPrefix.setFont(new Font("Segoe UI", Font.BOLD, 13));
        rpPrefix.setForeground(INK_SECONDARY);
        txtNominal.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_COMPONENT, rpPrefix);

        // Keterangan
        txtKeterangan = new JTextField();
        txtKeterangan.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Short note (optional)");

        int row = 0;
        addField(fields, gbc, row++, "Type", segmented, 38);
        addField(fields, gbc, row++, "Date (YYYY-MM-DD)", datePanel, 34);
        addField(fields, gbc, row++, "Category", cmbKategori, 34);
        addField(fields, gbc, row++, "Amount", txtNominal, 34);
        addField(fields, gbc, row++, "Description", txtKeterangan, 34);

        gbc.gridy = row * 2;
        gbc.weighty = 1.0;
        fields.add(Box.createVerticalGlue(), gbc);

        // Action Buttons
        JPanel actions = new JPanel(new BorderLayout(0, 8));
        actions.setOpaque(false);

        lblActionStatus = new JLabel(" ");
        lblActionStatus.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblActionStatus.setForeground(INK_SECONDARY);
        lblActionStatus.setHorizontalAlignment(SwingConstants.CENTER);

        btnSimpan = new JButton("Save Transaction");
        btnSimpan.setPreferredSize(new Dimension(0, 38));
        btnSimpan.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnSimpan.putClientProperty(FlatClientProperties.STYLE,
            "background: #111827; foreground: #FFFFFF; font: bold; borderWidth: 0");
        btnSimpan.addActionListener(e -> simpanAtauUbah());

        JPanel secondaryRow = new JPanel(new GridLayout(1, 2, 8, 0));
        secondaryRow.setOpaque(false);

        btnBatal = new JButton("Reset");
        btnBatal.setPreferredSize(new Dimension(0, 34));
        btnBatal.putClientProperty(FlatClientProperties.STYLE,
            "background: #FFFFFF; foreground: #374151; borderColor: #D1D5DB; borderWidth: 1");
        btnBatal.addActionListener(e -> resetForm());

        btnHapus = new JButton("Delete");
        btnHapus.setPreferredSize(new Dimension(0, 34));
        btnHapus.setEnabled(false);
        btnHapus.putClientProperty(FlatClientProperties.STYLE,
            "background: #FFFFFF; foreground: #DC2626; borderColor: #FCA5A5; borderWidth: 1");
        btnHapus.addActionListener(e -> hapusTransaksi());

        secondaryRow.add(btnBatal);
        secondaryRow.add(btnHapus);

        actions.add(lblActionStatus, BorderLayout.NORTH);
        actions.add(btnSimpan, BorderLayout.CENTER);
        actions.add(secondaryRow, BorderLayout.SOUTH);

        updateSegmentedStyles();

        card.add(lblFormTitle, BorderLayout.NORTH);
        card.add(fields, BorderLayout.CENTER);
        card.add(actions, BorderLayout.SOUTH);
        return card;
    }

    private void addField(JPanel panel, GridBagConstraints gbc, int index, String labelText, JComponent comp, int height) {
        gbc.gridy = index * 2;
        gbc.weighty = 0;
        gbc.insets = new Insets(2, 0, 4, 0);

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setForeground(new Color(55, 65, 81));
        panel.add(label, gbc);

        gbc.gridy = index * 2 + 1;
        gbc.insets = new Insets(0, 0, 12, 0);
        comp.setPreferredSize(new Dimension(0, height));
        panel.add(comp, gbc);
    }

    private void onJenisChanged() {
        updateSegmentedStyles();
        DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>(
            tglPemasukan.isSelected() ? KATEGORI_PEMASUKAN : KATEGORI_PENGELUARAN
        );
        cmbKategori.setModel(model);
    }

    private void updateSegmentedStyles() {
        if (tglPemasukan.isSelected()) {
            tglPemasukan.putClientProperty(FlatClientProperties.STYLE,
                "background: #FFFFFF; foreground: #059669; font: bold; borderWidth: 0; arc: 8");
            tglPengeluaran.putClientProperty(FlatClientProperties.STYLE,
                "background: #F3F4F6; foreground: #6B7280; font: plain; borderWidth: 0; arc: 8");
        } else {
            tglPemasukan.putClientProperty(FlatClientProperties.STYLE,
                "background: #F3F4F6; foreground: #6B7280; font: plain; borderWidth: 0; arc: 8");
            tglPengeluaran.putClientProperty(FlatClientProperties.STYLE,
                "background: #FFFFFF; foreground: #DC2626; font: bold; borderWidth: 0; arc: 8");
        }
    }

    private JPanel createTablePanel() {
        JPanel card = new JPanel(new BorderLayout(0, 14));
        card.setBackground(SURFACE_BG);
        card.setBorder(new CompoundBorder(
            new LineBorder(BORDER_HAIRLINE, 1, true),
            new EmptyBorder(20, 20, 16, 20)
        ));
        card.putClientProperty(FlatClientProperties.STYLE, "arc: 12");

        // Top toolbar
        JPanel toolbar = new JPanel(new BorderLayout(12, 0));
        toolbar.setOpaque(false);

        JPanel titleGroup = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        titleGroup.setOpaque(false);

        JLabel lblTitle = new JLabel("Transaction History");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitle.setForeground(INK_PRIMARY);

        lblRowCount = new JLabel("0 transactions");
        lblRowCount.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblRowCount.setForeground(INK_SECONDARY);
        lblRowCount.setOpaque(true);
        lblRowCount.setBackground(SUBTLE_BG);
        lblRowCount.setBorder(new EmptyBorder(3, 10, 3, 10));
        lblRowCount.putClientProperty(FlatClientProperties.STYLE, "arc: 999");

        titleGroup.add(lblTitle);
        titleGroup.add(lblRowCount);

        JPanel filterGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filterGroup.setOpaque(false);

        cmbFilterJenis = new JComboBox<>(new String[]{"All", "Income", "Expense"});
        cmbFilterJenis.setPreferredSize(new Dimension(125, 34));
        cmbFilterJenis.addActionListener(e -> loadData());

        txtSearch = new JTextField(18);
        txtSearch.setPreferredSize(new Dimension(210, 34));
        txtSearch.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Search category / note...");
        txtSearch.putClientProperty(FlatClientProperties.TEXT_FIELD_SHOW_CLEAR_BUTTON, true);
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { loadData(); }
            @Override public void removeUpdate(DocumentEvent e) { loadData(); }
            @Override public void changedUpdate(DocumentEvent e) { loadData(); }
        });

        filterGroup.add(cmbFilterJenis);
        filterGroup.add(txtSearch);

        toolbar.add(titleGroup, BorderLayout.WEST);
        toolbar.add(filterGroup, BorderLayout.EAST);

        // Table (without ID column)
        String[] columns = {"Date", "Type", "Category", "Description", "Amount"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setRowHeight(40);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFocusable(false);
        table.setGridColor(new Color(243, 244, 246));
        table.setSelectionBackground(new Color(243, 244, 246));
        table.setSelectionForeground(INK_PRIMARY);

        JTableHeader header = table.getTableHeader();
        header.setPreferredSize(new Dimension(0, 36));
        header.setBackground(new Color(249, 250, 251));
        header.setForeground(INK_SECONDARY);
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setReorderingAllowed(false);

        table.getColumnModel().getColumn(0).setPreferredWidth(105);
        table.getColumnModel().getColumn(1).setPreferredWidth(115);
        table.getColumnModel().getColumn(2).setPreferredWidth(140);
        table.getColumnModel().getColumn(3).setPreferredWidth(230);
        table.getColumnModel().getColumn(4).setPreferredWidth(140);

        // Custom renderers
        DefaultTableCellRenderer paddedTextRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object val, boolean isSelected,
                                                           boolean hasFocus, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(tbl, val, isSelected, false, row, col);
                lbl.setBorder(new EmptyBorder(0, 12, 0, 12));
                lbl.setForeground(col == 3 ? INK_SECONDARY : INK_PRIMARY);
                return lbl;
            }
        };
        table.getColumnModel().getColumn(0).setCellRenderer(paddedTextRenderer);
        table.getColumnModel().getColumn(2).setCellRenderer(paddedTextRenderer);
        table.getColumnModel().getColumn(3).setCellRenderer(paddedTextRenderer);
        table.getColumnModel().getColumn(1).setCellRenderer(new PillBadgeRenderer());
        table.getColumnModel().getColumn(4).setCellRenderer(new NominalRenderer());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                populateFormFromSelection();
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(new LineBorder(BORDER_HAIRLINE, 1, true));
        scrollPane.getViewport().setBackground(SURFACE_BG);

        card.add(toolbar, BorderLayout.NORTH);
        card.add(scrollPane, BorderLayout.CENTER);
        return card;
    }

    private void initializeAndLoadData() {
        lblActionStatus.setText("Connecting...");
        new Thread(() -> {
            try {
                DatabaseConfig.initializeDatabase();
                SwingUtilities.invokeLater(() -> {
                    lblActionStatus.setText(" ");
                    updateDbStatus(true);
                    loadData();
                });
            } catch (SQLException ex) {
                SwingUtilities.invokeLater(() -> {
                    lblActionStatus.setText(" ");
                    updateDbStatus(false);
                    int choice = JOptionPane.showConfirmDialog(
                        this,
                        "Failed to connect to MySQL:\n" + ex.getMessage() +
                        "\n\nOpen Database Settings now?",
                        "MySQL Connection Failed",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.ERROR_MESSAGE
                    );
                    if (choice == JOptionPane.YES_OPTION) {
                        openDatabaseSettings();
                    }
                });
            }
        }, "db-init").start();
    }

    private void updateDbStatus(boolean connected) {
        if (connected) {
            lblDbStatus.setText("● Connected · " + DatabaseConfig.getDatabase());
            lblDbStatus.setBackground(EMERALD_SOFT);
            lblDbStatus.setForeground(new Color(6, 95, 70));
        } else {
            lblDbStatus.setText("● Disconnected");
            lblDbStatus.setBackground(ROSE_SOFT);
            lblDbStatus.setForeground(new Color(153, 27, 27));
        }
    }

    private void openDatabaseSettings() {
        DatabaseSettingsDialog dialog = new DatabaseSettingsDialog(this);
        dialog.setVisible(true);
        if (dialog.isConnected()) {
            updateDbStatus(true);
            loadData();
        }
    }

    private String toDbFilterJenis(String uiFilter) {
        if ("Income".equalsIgnoreCase(uiFilter)) {
            return JenisTransaksi.PEMASUKAN.getLabel();
        }
        if ("Expense".equalsIgnoreCase(uiFilter)) {
            return JenisTransaksi.PENGELUARAN.getLabel();
        }
        return "Semua";
    }

    private void loadData() {
        final int seq = loadSeq.incrementAndGet();
        final String filterJenis = toDbFilterJenis((String) cmbFilterJenis.getSelectedItem());
        final String keyword = txtSearch.getText();

        new Thread(() -> {
            try {
                List<Transaksi> rows = transaksiDAO.findAll(filterJenis, keyword);
                RingkasanKeuangan ringkasan = transaksiDAO.getRingkasan();

                SwingUtilities.invokeLater(() -> {
                    // Discard stale results from slower earlier search queries
                    if (seq != loadSeq.get()) {
                        return;
                    }
                    currentRows = rows;
                    tableModel.setRowCount(0);
                    for (Transaksi t : currentRows) {
                        tableModel.addRow(new Object[]{
                            t.getTanggal().format(DISPLAY_DATE_FMT),
                            t.getJenis().getDisplayLabel(),
                            t.getKategori(),
                            t.getKeterangan().isEmpty() ? "—" : t.getKeterangan(),
                            t
                        });
                    }

                    int count = currentRows.size();
                    lblRowCount.setText(count + (count == 1 ? " transaction" : " transactions"));
                    lblTotalPemasukan.setText(CurrencyFormatter.formatRupiah(ringkasan.getTotalPemasukan()));
                    lblTotalPengeluaran.setText(CurrencyFormatter.formatRupiah(ringkasan.getTotalPengeluaran()));
                    lblSaldo.setText(CurrencyFormatter.formatRupiah(ringkasan.getSaldo()));
                    lblSaldo.setForeground(ringkasan.getSaldo().compareTo(BigDecimal.ZERO) >= 0 ? INK_PRIMARY : ROSE);

                    updateDbStatus(true);
                });
            } catch (SQLException ex) {
                SwingUtilities.invokeLater(() -> {
                    if (seq != loadSeq.get()) {
                        return;
                    }
                    updateDbStatus(false);
                    JOptionPane.showMessageDialog(this, "Failed to load data from MySQL:\n" + ex.getMessage(),
                        "Database Error", JOptionPane.ERROR_MESSAGE);
                });
            }
        }, "db-load").start();
    }

    private Transaksi buildTransaksiFromForm() {
        LocalDate tanggal;
        try {
            tanggal = LocalDate.parse(txtTanggal.getText().trim());
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Invalid date format. Use YYYY-MM-DD (e.g. 2026-12-22).");
        }

        JenisTransaksi jenis = tglPemasukan.isSelected() ? JenisTransaksi.PEMASUKAN : JenisTransaksi.PENGELUARAN;
        String kategori = (String) cmbKategori.getSelectedItem();
        BigDecimal nominal = CurrencyFormatter.parseNominal(txtNominal.getText());
        String keterangan = txtKeterangan.getText().trim();

        return new Transaksi(tanggal, jenis, kategori, keterangan, nominal);
    }

    private void setFormBusy(boolean busy, String statusText) {
        btnSimpan.setEnabled(!busy);
        btnBatal.setEnabled(!busy);
        btnHapus.setEnabled(!busy && selectedId != null);
        lblActionStatus.setText(busy ? statusText : " ");
    }

    private void simpanAtauUbah() {
        final Transaksi t;
        final Integer editId = selectedId;
        try {
            t = buildTransaksiFromForm();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Input Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        setFormBusy(true, "Saving...");
        new Thread(() -> {
            try {
                if (editId == null) {
                    transaksiDAO.insert(t);
                } else {
                    t.setId(editId);
                    transaksiDAO.update(t);
                }
                SwingUtilities.invokeLater(() -> {
                    setFormBusy(false, " ");
                    resetForm();
                    loadData();
                });
            } catch (SQLException ex) {
                SwingUtilities.invokeLater(() -> {
                    setFormBusy(false, " ");
                    JOptionPane.showMessageDialog(this, "Failed to save to database:\n" + ex.getMessage(),
                        "Database Error", JOptionPane.ERROR_MESSAGE);
                });
            }
        }, "db-save").start();
    }

    private void hapusTransaksi() {
        if (selectedId == null) {
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Delete this transaction permanently?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        final int idToDelete = selectedId;
        setFormBusy(true, "Deleting...");
        new Thread(() -> {
            try {
                transaksiDAO.delete(idToDelete);
                SwingUtilities.invokeLater(() -> {
                    setFormBusy(false, " ");
                    resetForm();
                    loadData();
                });
            } catch (SQLException ex) {
                SwingUtilities.invokeLater(() -> {
                    setFormBusy(false, " ");
                    JOptionPane.showMessageDialog(this, "Failed to delete data:\n" + ex.getMessage(),
                        "Database Error", JOptionPane.ERROR_MESSAGE);
                });
            }
        }, "db-delete").start();
    }

    private void populateFormFromSelection() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= currentRows.size()) {
            return;
        }

        Transaksi t = currentRows.get(row);
        selectedId = t.getId();

        lblFormTitle.setText("Edit Transaction");
        txtTanggal.setText(t.getTanggal().toString());

        if (t.getJenis() == JenisTransaksi.PEMASUKAN) {
            tglPemasukan.setSelected(true);
        } else {
            tglPengeluaran.setSelected(true);
        }
        onJenisChanged();

        cmbKategori.setSelectedItem(t.getKategori());
        txtNominal.setText(t.getNominal().stripTrailingZeros().toPlainString());
        txtKeterangan.setText(t.getKeterangan());

        btnSimpan.setText("Save Changes");
        btnBatal.setText("Cancel");
        btnHapus.setEnabled(true);
    }

    private void resetForm() {
        selectedId = null;
        lblFormTitle.setText("Record Transaction");
        txtTanggal.setText(LocalDate.now().toString());
        tglPemasukan.setSelected(true);
        onJenisChanged();
        txtNominal.setText("");
        txtKeterangan.setText("");
        table.clearSelection();

        btnSimpan.setText("Save Transaction");
        btnBatal.setText("Reset");
        btnHapus.setEnabled(false);
    }

    // Pill badge renderer for transaction type
    private static class PillBadgeRenderer extends DefaultTableCellRenderer {
        private boolean isPemasukan;

        @Override
        public Component getTableCellRendererComponent(JTable tbl, Object val, boolean isSelected,
                                                       boolean hasFocus, int row, int col) {
            isPemasukan = val != null && "Income".equalsIgnoreCase(val.toString());
            JLabel lbl = (JLabel) super.getTableCellRendererComponent(tbl, val, isSelected, false, row, col);
            lbl.setOpaque(false);
            lbl.setHorizontalAlignment(SwingConstants.CENTER);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
            lbl.setForeground(isPemasukan ? new Color(4, 120, 87) : new Color(185, 28, 28));
            return lbl;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int padX = 12;
            int padY = 8;
            int w = getWidth() - padX * 2;
            int h = getHeight() - padY * 2;

            g2.setColor(isPemasukan ? EMERALD_SOFT : ROSE_SOFT);
            g2.fillRoundRect(padX, padY, w, h, h, h);
            g2.dispose();

            super.paintComponent(g);
        }
    }

    // Renderer untuk kolom Nominal rata kanan dengan warna semantik
    private static class NominalRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable tbl, Object val, boolean isSelected,
                                                       boolean hasFocus, int row, int col) {
            JLabel lbl = (JLabel) super.getTableCellRendererComponent(tbl, val, isSelected, false, row, col);
            lbl.setHorizontalAlignment(SwingConstants.RIGHT);
            lbl.setBorder(new EmptyBorder(0, 12, 0, 16));
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));

            if (val instanceof Transaksi t) {
                boolean pemasukan = t.getJenis() == JenisTransaksi.PEMASUKAN;
                String prefix = pemasukan ? "+ " : "- ";
                lbl.setText(prefix + CurrencyFormatter.formatRupiah(t.getNominal()));
                lbl.setForeground(pemasukan ? EMERALD : ROSE);
            }
            return lbl;
        }
    }
}
