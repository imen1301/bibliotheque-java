package vue;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import dao.Empruntdao;
import projet.Emprunt;

public class GestionRetoursPanel extends JPanel {

    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField txtIdPret, txtDateRetour, txtPenalite;
    private JComboBox<String> cboEtat;
    private JLabel lblStatus;

    private static final String[] COLUMNS = {
        "ID Prêt", "Date prêt", "Date fin prévue", "ISBN", "ID Adhérent", "Jours retard", "Statut"
    };
    private static final SimpleDateFormat SDF = new SimpleDateFormat("yyyy-MM-dd");

    public GestionRetoursPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(new EmptyBorder(12, 12, 12, 12));
        setBackground(Color.WHITE);
        initComponents();
        chargerRetours();
    }

    private void initComponents() {
        // ── FORM ──
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(43, 75, 140)),
            "Validation du retour", TitledBorder.LEFT, TitledBorder.TOP,
            new Font("SansSerif", Font.BOLD, 12), new Color(43, 75, 140)));
        formPanel.setBackground(Color.WHITE);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 8, 5, 8);
        g.fill = GridBagConstraints.HORIZONTAL;

        g.gridy = 0; g.gridx = 0; formPanel.add(new JLabel("ID Prêt :"), g);
        g.gridx = 1; g.weightx = 0.3;
        txtIdPret = new JTextField(8); formPanel.add(txtIdPret, g);

        g.gridx = 2; g.weightx = 0; formPanel.add(new JLabel("Date retour réelle :"), g);
        g.gridx = 3; g.weightx = 0.3;
        txtDateRetour = new JTextField(SDF.format(new Date()), 12); formPanel.add(txtDateRetour, g);

        g.gridy = 1; g.gridx = 0; g.weightx = 0; formPanel.add(new JLabel("État document :"), g);
        g.gridx = 1; g.weightx = 0.3;
        cboEtat = new JComboBox<>(new String[]{"Bon état", "Abîmé", "Perdu"});
        formPanel.add(cboEtat, g);

        g.gridx = 2; g.weightx = 0; formPanel.add(new JLabel("Pénalité (DT) :"), g);
        g.gridx = 3; g.weightx = 0.3;
        txtPenalite = new JTextField("0.00", 8); formPanel.add(txtPenalite, g);

        // Info label
        g.gridy = 2; g.gridx = 0; g.gridwidth = 4;
        JLabel hint = new JLabel("  Sélectionnez un prêt en retard dans la liste puis cliquez 'Valider retour'.");
        hint.setFont(new Font("SansSerif", Font.ITALIC, 11));
        hint.setForeground(new Color(100, 100, 100));
        formPanel.add(hint, g);

        // ── TABLE ──
        tableModel = new DefaultTableModel(COLUMNS, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        table.setRowHeight(24);
        table.setFont(new Font("SansSerif", Font.PLAIN, 12));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setBackground(new Color(43, 75, 140));
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        table.setGridColor(new Color(220, 220, 220));
        table.setSelectionBackground(new Color(173, 214, 255));

        // Couleurs par statut
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                if (!sel) {
                    Object joursObj = tableModel.getValueAt(row, 5);
                    int jours = joursObj != null ? Integer.parseInt(joursObj.toString()) : 0;
                    c.setBackground(jours > 0 ? new Color(255, 220, 220) : new Color(220, 255, 220));
                }
                return c;
            }
        });

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int row = table.getSelectedRow();
                txtIdPret.setText(tableModel.getValueAt(row, 0).toString());
                int jours = Integer.parseInt(tableModel.getValueAt(row, 5).toString());
                // Calcul automatique pénalité : 1 DT par jour de retard
                txtPenalite.setText(String.format("%.2f", jours > 0 ? jours * 1.0 : 0.0));
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));

        // ── BUTTONS ──
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 6));
        btnPanel.setBackground(Color.WHITE);

        JButton btnValider   = btn("Valider retour",    new Color(30, 130, 70));
        JButton btnPenalite  = btn("Imposer pénalité",  new Color(180, 100, 0));
        JButton btnActualiser= btn("Actualiser",        new Color(43, 75, 140));
        JButton btnFermer    = btn("Fermer",            new Color(100, 100, 100));
        btnPanel.add(btnValider); btnPanel.add(btnPenalite);
        btnPanel.add(btnActualiser); btnPanel.add(btnFermer);

        btnValider.addActionListener(e -> validerRetour());
        btnPenalite.addActionListener(e -> imposerPenalite());
        btnActualiser.addActionListener(e -> chargerRetours());
        btnFermer.addActionListener(e -> {
            Window w = SwingUtilities.getWindowAncestor(this);
            if (w != null) w.dispose();
        });

        lblStatus = new JLabel("Prêts en cours chargés.");
        lblStatus.setFont(new Font("SansSerif", Font.ITALIC, 11));

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(Color.WHITE);
        bottomPanel.add(btnPanel, BorderLayout.CENTER);
        bottomPanel.add(lblStatus, BorderLayout.SOUTH);

        add(formPanel,          BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottomPanel,        BorderLayout.SOUTH);
    }

    private void chargerRetours() {
        tableModel.setRowCount(0);
        try {
            List<Emprunt> list = new Empruntdao().listerEmprunts();
            Date today = new Date();
            int enRetard = 0;
            for (Emprunt e : list) {
                long jours = 0;
                if (e.getDatefin() != null && e.getDatefin().before(today)) {
                    jours = (today.getTime() - e.getDatefin().getTime()) / (1000 * 60 * 60 * 24);
                    enRetard++;
                }
                tableModel.addRow(new Object[]{
                    e.getIdPret(),
                    e.getDatePret() != null ? SDF.format(e.getDatePret()) : "",
                    e.getDatefin()  != null ? SDF.format(e.getDatefin())  : "",
                    e.getIsbn(),
                    e.getAdherentId(),
                    jours,
                    jours > 0 ? "En retard" : "OK"
                });
            }
            lblStatus.setText(tableModel.getRowCount() + " prêt(s) actif(s) — " + enRetard + " en retard");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Erreur : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void validerRetour() {
        String idStr = txtIdPret.getText().trim();
        if (idStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Sélectionnez un prêt dans la liste.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        try {
            int idPret = Integer.parseInt(idStr);
            new Empruntdao().supprimerEmprunt(idPret);
            JOptionPane.showMessageDialog(this,
                "Retour du prêt #" + idPret + " validé avec succès.\nÉtat : " + cboEtat.getSelectedItem(),
                "Retour validé", JOptionPane.INFORMATION_MESSAGE);
            txtIdPret.setText(""); txtPenalite.setText("0.00");
            chargerRetours();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erreur : " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void imposerPenalite() {
        String idStr = txtIdPret.getText().trim();
        String pen   = txtPenalite.getText().trim();
        if (idStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Sélectionnez un prêt.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        JOptionPane.showMessageDialog(this,
            "Pénalité de " + pen + " DT imposée pour le prêt #" + idStr + ".",
            "Pénalité imposée", JOptionPane.INFORMATION_MESSAGE);
    }

    private JButton btn(String text, Color bg) {
        JButton b = new JButton(text);
        b.setBackground(bg); b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setFont(new Font("SansSerif", Font.BOLD, 12));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(6, 14, 6, 14));
        return b;
    }
}