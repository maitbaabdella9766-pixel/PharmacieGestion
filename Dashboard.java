
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.math.RoundingMode;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.MatteBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

class Dashboard extends JPanel {

    private final Color GREEN = new Color(8, 123, 101);
    private final Color BG = new Color(242, 247, 246);
    private final Color TEXT = new Color(35, 55, 50);
    private final Color MUTED = new Color(110, 125, 120);
    private final Color RED = new Color(190, 50, 50);

    private final JLabel medicaments = new JLabel("0");
    private final JLabel clients = new JLabel("0");
    private final JLabel fournisseurs = new JLabel("0");
    private final JLabel ventes = new JLabel("0");
    private final JLabel chiffre = new JLabel("0.00 MAD");
    private final JLabel alertCount = new JLabel("");

    private final JTable low = new JTable();

    Dashboard() {

        super(new BorderLayout());

        setBackground(BG);

        // CONTENU PRINCIPAL

        JPanel content = new JPanel();

        content.setLayout(
            new BoxLayout(content, BoxLayout.Y_AXIS)
        );

        content.setBackground(BG);

        content.setBorder(
            new EmptyBorder(10, 10, 10, 10)
        );

        // MESSAGE DE BIENVENUE

        JPanel welcome = new JPanel(
            new BorderLayout(10, 0)
        );

        welcome.setBackground(BG);

        JPanel message = new JPanel();

        message.setLayout(
            new BoxLayout(message, BoxLayout.Y_AXIS)
        );

        message.setBackground(BG);

        JLabel title = new JLabel(
            "Bienvenue dans PharmaGestion"
        );

        title.setFont(
            new Font("Segoe UI", Font.BOLD, 21)
        );

        title.setForeground(TEXT);

        JLabel subtitle = new JLabel(
            "Vue globale de votre pharmacie"
        );

        subtitle.setFont(
            new Font("Segoe UI", Font.PLAIN, 13)
        );

        subtitle.setForeground(MUTED);

        message.add(title);
        message.add(Box.createVerticalStrut(4));
        message.add(subtitle);

        welcome.add(message, BorderLayout.CENTER);

        JButton refreshButton = new JButton("Actualiser");

        refreshButton.setBackground(GREEN);
        refreshButton.setForeground(Color.WHITE);
        refreshButton.setFocusPainted(false);

        refreshButton.addActionListener(e -> refresh());

        welcome.add(refreshButton, BorderLayout.EAST);

        welcome.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 65)
        );

        welcome.setAlignmentX(Component.LEFT_ALIGNMENT);

        content.add(welcome);
        content.add(Box.createVerticalStrut(15));

        // QUATRE CARTES SUR UNE SEULE LIGNE

        JPanel stats = new JPanel(
            new GridLayout(1, 4, 12, 12)
        );

        stats.setBackground(BG);

        stats.add(createCard(
            "Médicaments",
            medicaments,
            GREEN,
            "Enregistrés"
        ));

        stats.add(createCard(
            "Clients",
            clients,
            new Color(40, 110, 190),
            "Enregistrés"
        ));

        stats.add(createCard(
            "Fournisseurs",
            fournisseurs,
            new Color(130, 85, 180),
            "Partenaires"
        ));

        stats.add(createCard(
            "Ventes",
            ventes,
            new Color(210, 135, 35),
            "Enregistrées"
        ));

        stats.setPreferredSize(
            new Dimension(600, 105)
        );

        stats.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 110)
        );

        stats.setAlignmentX(Component.LEFT_ALIGNMENT);

        content.add(stats);
        content.add(Box.createVerticalStrut(15));

        // CHIFFRE D'AFFAIRES

        JPanel revenue = createCard(
            "Chiffre d'affaires total",
            chiffre,
            GREEN,
            "Montant total des ventes enregistrées"
        );

        revenue.setPreferredSize(
            new Dimension(600, 105)
        );

        revenue.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 110)
        );

        revenue.setAlignmentX(Component.LEFT_ALIGNMENT);

        content.add(revenue);
        content.add(Box.createVerticalStrut(15));

        // ALERTES DE STOCK FAIBLE

        JPanel alerts = new JPanel(
            new BorderLayout(0, 10)
        );

        alerts.setBackground(Color.WHITE);

        alerts.setBorder(
            new CompoundBorder(
                new LineBorder(
                    new Color(220, 230, 225)
                ),
                new EmptyBorder(12, 15, 12, 15)
            )
        );

        JPanel alertHeader = new JPanel(
            new BorderLayout(10, 0)
        );

        alertHeader.setBackground(Color.WHITE);

        JLabel alertTitle = new JLabel(
            "Alertes de stock faible"
        );

        alertTitle.setFont(
            new Font("Segoe UI", Font.BOLD, 17)
        );

        alertTitle.setForeground(RED);

        alertCount.setFont(
            new Font("Segoe UI", Font.BOLD, 12)
        );

        alertCount.setForeground(RED);

        alertHeader.add(
            alertTitle, BorderLayout.WEST
        );

        alertHeader.add(
            alertCount, BorderLayout.EAST
        );

        alerts.add(
            alertHeader, BorderLayout.NORTH
        );

        // STYLE DU TABLEAU

        low.setRowHeight(34);
        low.setFillsViewportHeight(true);

        low.setFont(
            new Font("Segoe UI", Font.PLAIN, 14)
        );

        low.setGridColor(
            new Color(230, 235, 232)
        );

        low.setSelectionBackground(
            new Color(250, 220, 220)
        );

        low.setSelectionForeground(TEXT);

        low.getTableHeader().setReorderingAllowed(false);

        low.getTableHeader().setBackground(GREEN);

        low.getTableHeader().setForeground(Color.WHITE);

        low.getTableHeader().setFont(
            new Font("Segoe UI", Font.BOLD, 13)
        );

        JScrollPane tableScroll = new JScrollPane(low);

        tableScroll.setBorder(
            new LineBorder(
                new Color(225, 230, 225)
            )
        );

        tableScroll.setPreferredSize(
            new Dimension(600, 150)
        );

        alerts.add(
            tableScroll, BorderLayout.CENTER
        );

        alerts.setPreferredSize(
            new Dimension(600, 210)
        );

        alerts.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 240)
        );

        alerts.setAlignmentX(Component.LEFT_ALIGNMENT);

        content.add(alerts);
        content.add(Box.createVerticalGlue());

        // DEFILEMENT AUTOMATIQUE DU DASHBOARD

        JPanel wrapper = new JPanel(new BorderLayout());

        wrapper.setBackground(BG);
        wrapper.add(content, BorderLayout.NORTH);

        JScrollPane pageScroll = new JScrollPane(wrapper);

        pageScroll.setBorder(
            BorderFactory.createEmptyBorder()
        );

        pageScroll.setVerticalScrollBarPolicy(
            JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED
        );

        pageScroll.setHorizontalScrollBarPolicy(
            JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED
        );

        pageScroll.getVerticalScrollBar()
                  .setUnitIncrement(18);

        pageScroll.getViewport().setBackground(BG);

        add(pageScroll, BorderLayout.CENTER);

        refresh();
    }

    // CREATION DES CARTES STATISTIQUES

    private JPanel createCard(
        String title,
        JLabel value,
        Color accent,
        String description
    ) {

        JPanel card = new JPanel(
            new BorderLayout(0, 4)
        );

        card.setBackground(Color.WHITE);

        card.setBorder(
            new CompoundBorder(
                new MatteBorder(
                    1, 5, 1, 1, accent
                ),
                new EmptyBorder(9, 12, 9, 12)
            )
        );

        JLabel name = new JLabel(title);

        name.setFont(
            new Font("Segoe UI", Font.BOLD, 13)
        );

        name.setForeground(MUTED);

        value.setFont(
            new Font("Segoe UI", Font.BOLD, 26)
        );

        value.setForeground(accent);

        JLabel desc = new JLabel(description);

        desc.setFont(
            new Font("Segoe UI", Font.PLAIN, 11)
        );

        desc.setForeground(MUTED);

        card.add(name, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);
        card.add(desc, BorderLayout.SOUTH);

        return card;
    }

    // ACTUALISATION DES DONNEES MYSQL

    void refresh() {

        try {

            medicaments.setText(
                DB.rows(
                    "SELECT COUNT(*) FROM medicament"
                )[0][0].toString()
            );

            clients.setText(
                DB.rows(
                    "SELECT COUNT(*) FROM client"
                )[0][0].toString()
            );

            fournisseurs.setText(
                DB.rows(
                    "SELECT COUNT(*) FROM fournisseur"
                )[0][0].toString()
            );

            ventes.setText(
                DB.rows(
                    "SELECT COUNT(*) FROM vente"
                )[0][0].toString()
            );

            Object amount = DB.rows(
                "SELECT COALESCE(SUM(montant_total),0) "
                + "FROM vente"
            )[0][0];

            BigDecimal total = new BigDecimal(
                amount.toString()
            );

            chiffre.setText(
                total.setScale(
                    2, RoundingMode.HALF_UP
                ).toPlainString() + " MAD"
            );

            // RECUPERATION DU STOCK FAIBLE

            Object[][] rows = DB.rows(
                "SELECT nom_medicament, "
                + "quantite_stock, seuil_minimal, "
                + "CASE WHEN quantite_stock = 0 "
                + "THEN 'Rupture de stock' "
                + "ELSE 'Stock faible' END "
                + "FROM medicament "
                + "WHERE quantite_stock < seuil_minimal "
                + "ORDER BY quantite_stock ASC"
            );

            low.setModel(
                new DefaultTableModel(
                    rows,
                    new String[]{
                        "Médicament",
                        "Stock disponible",
                        "Seuil minimal",
                        "État"
                    }
                ) {

                    @Override
                    public boolean isCellEditable(
                        int row, int column
                    ) {
                        return false;
                    }
                }
            );

            // COLORATION DES ALERTES

            DefaultTableCellRenderer renderer =
                new DefaultTableCellRenderer() {

                    @Override
                    public Component getTableCellRendererComponent(
                        JTable table,
                        Object value,
                        boolean selected,
                        boolean focus,
                        int row,
                        int column
                    ) {

                        super.getTableCellRendererComponent(
                            table, value, selected,
                            focus, row, column
                        );

                        setBorder(
                            new EmptyBorder(0, 10, 0, 10)
                        );

                        setHorizontalAlignment(
                            column == 0
                                ? SwingConstants.LEFT
                                : SwingConstants.CENTER
                        );

                        setBackground(
                            selected
                                ? new Color(250, 220, 220)
                                : row % 2 == 0
                                    ? Color.WHITE
                                    : new Color(253, 245, 245)
                        );

                        setForeground(
                            column == 1 || column == 3
                                ? RED
                                : TEXT
                        );

                        setFont(
                            new Font(
                                "Segoe UI",
                                column == 1 || column == 3
                                    ? Font.BOLD
                                    : Font.PLAIN,
                                13
                            )
                        );

                        return this;
                    }
                };

            for (int i = 0;
                 i < low.getColumnCount();
                 i++) {

                low.getColumnModel()
                   .getColumn(i)
                   .setCellRenderer(renderer);
            }

            // NOMBRE D'ALERTES

            if (rows.length == 0) {

                alertCount.setText("Aucune alerte");
                alertCount.setForeground(GREEN);

            } else {

                alertCount.setText(
                    rows.length + " médicament(s) en alerte"
                );

                alertCount.setForeground(RED);
            }

            revalidate();
            repaint();

        } catch (Exception e) {

            Main.error(e);
        }
    }
}
