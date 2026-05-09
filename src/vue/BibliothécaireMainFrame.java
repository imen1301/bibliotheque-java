package vue;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import projet.Bibliothecaire;

public class BibliothécaireMainFrame extends JFrame {

    private Bibliothecaire bibliothecaire;
    private JTabbedPane tabbedPane;

    public BibliothécaireMainFrame(Bibliothecaire b) {
        this.bibliothecaire = b;
        setTitle("Biblioth�que � Biblioth�caire : " + b.getUsername());
        setSize(900, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initComponents();
    }

    private void initComponents() {
        // Menu bar
        JMenuBar menuBar = new JMenuBar();
        JMenu menuFichier = new JMenu("Fichier");
        JMenuItem itemDeconnexion = new JMenuItem("D�connexion");
        JMenuItem itemQuitter = new JMenuItem("Quitter");
        itemDeconnexion.addActionListener(e -> { new LoginFrame().setVisible(true); dispose(); });
        itemQuitter.addActionListener(e -> System.exit(0));
        menuFichier.add(itemDeconnexion);
        menuFichier.addSeparator();
        menuFichier.add(itemQuitter);
        menuBar.add(menuFichier);

        JMenu menuAide = new JMenu("Aide");
        JMenuItem itemAPropos = new JMenuItem("� propos");
        itemAPropos.addActionListener(e -> JOptionPane.showMessageDialog(this,
            "Syst�me de Gestion de Biblioth�que\nVersion 1.0", "� propos", JOptionPane.INFORMATION_MESSAGE));
        menuAide.add(itemAPropos);
        menuBar.add(menuAide);
        setJMenuBar(menuBar);

        // Main layout
        JPanel mainPanel = new JPanel(new BorderLayout());

        // Top info bar
        JPanel infoBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 8));
        infoBar.setBackground(new Color(43, 75, 140));
        JLabel lblUser = new JLabel("Connect� : " + bibliothecaire.getUsername()
            + "  |  Poste : " + bibliothecaire.getPoste());
        lblUser.setForeground(Color.WHITE);
        lblUser.setFont(new Font("SansSerif", Font.PLAIN, 13));
        infoBar.add(lblUser);
        JButton btnDeco = new JButton("D�connexion");
        btnDeco.setFont(new Font("SansSerif", Font.PLAIN, 11));
        btnDeco.setBackground(new Color(200, 60, 60));
        btnDeco.setForeground(Color.WHITE);
        btnDeco.setFocusPainted(false);
        btnDeco.addActionListener(e -> { new LoginFrame().setVisible(true); dispose(); });
        infoBar.add(btnDeco);
        mainPanel.add(infoBar, BorderLayout.NORTH);

        // Tabbed pane
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("SansSerif", Font.PLAIN, 13));

        tabbedPane.addTab("  Documents  ", new GestionDocumentsPanel());
        tabbedPane.addTab("  Pr�ts  ",     new GestionPretsPanel());
        tabbedPane.addTab("  Retours  ",   new GestionRetoursPanel());
        tabbedPane.addTab("  Adh�rents  ", new GestionAdherentsPanel());

        mainPanel.add(tabbedPane, BorderLayout.CENTER);

        // Status bar
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBackground(new Color(235, 235, 235));
        statusBar.setBorder(new MatteBorder(1, 0, 0, 0, Color.LIGHT_GRAY));
        JLabel lblStatus = new JLabel("  Syst�me de gestion de biblioth�que � Profil : Biblioth�caire");
        lblStatus.setFont(new Font("SansSerif", Font.PLAIN, 11));
        statusBar.add(lblStatus, BorderLayout.WEST);
        mainPanel.add(statusBar, BorderLayout.SOUTH);

        add(mainPanel);
    }
}