
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

class Movement extends JPanel {

    private static final Color GREEN = new Color(10, 119, 100);
    private static final Color BG = new Color(239, 244, 243);
    private static final Color INK = new Color(30, 52, 49);
    private static final Color RED = new Color(185, 57, 57);

    boolean sale;
    String t;

    JTable grid = new JTable();
    JLabel count = new JLabel();

    Movement(boolean s) {

        super(new BorderLayout(0, 14));

        sale = s;
        t = s ? "vente" : "approvisionnement";

        setBackground(BG);
        setBorder(BorderFactory.createEmptyBorder(
            18, 18, 18, 18
        ));

        JPanel top = new JPanel(new BorderLayout(0, 12));
        top.setOpaque(false);

        JPanel heading = new JPanel(
            new GridLayout(0, 1, 0, 5)
        );

        heading.setOpaque(false);

        JLabel title = new JLabel(
            sale ? "Gestion des ventes"
                 : "Gestion des approvisionnements"
        );

        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        title.setForeground(INK);

        JLabel subtitle = new JLabel(
            sale
                ? "Enregistrer et consulter les ventes"
                : "Enregistrer et consulter les réceptions de stock"
        );

        subtitle.setForeground(new Color(105, 120, 117));

        heading.add(title);
        heading.add(subtitle);

        top.add(heading, BorderLayout.NORTH);

        JPanel bar = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 8, 8)
        );

        bar.setBackground(Color.WHITE);

        for (String label : new String[]{
                "Nouveau", "Détails", "Actualiser"}) {

            JButton b = button(label, GREEN);

            bar.add(b);

            b.addActionListener(e -> {

                try {

                    if (label.equals("Nouveau")) {
                        create();
                    }

                    if (label.equals("Détails")) {
                        details();
                    }

                    refresh();

                } catch (Exception x) {
                    Main.error(x);
                }
            });
        }

        top.add(bar, BorderLayout.CENTER);

        add(top, BorderLayout.NORTH);

        styleTable(grid);

        add(new JScrollPane(grid), BorderLayout.CENTER);

        count.setForeground(new Color(105, 120, 117));

        add(count, BorderLayout.SOUTH);

        refresh();
    }

    // DESIGN DES BOUTONS

    private JButton button(String text, Color color) {

        JButton b = new JButton(text);

        b.setBackground(color);
        b.setForeground(Color.WHITE);

        b.setFont(new Font(
            "SansSerif", Font.BOLD, 14
        ));

        b.setFocusPainted(false);
        b.setOpaque(true);

        b.setCursor(Cursor.getPredefinedCursor(
            Cursor.HAND_CURSOR
        ));

        b.setBorder(BorderFactory.createEmptyBorder(
            12, 18, 12, 18
        ));

        return b;
    }

    // DESIGN DES TABLEAUX

    private void styleTable(JTable table) {

        table.setRowHeight(34);

        table.setFont(new Font(
            "SansSerif", Font.PLAIN, 14
        ));

        table.setForeground(INK);
        table.setBackground(Color.WHITE);

        table.setSelectionBackground(
            new Color(207, 234, 226)
        );

        table.setSelectionForeground(INK);
        table.setFillsViewportHeight(true);

        table.getTableHeader()
            .setReorderingAllowed(false);

        table.getTableHeader()
            .setPreferredSize(new Dimension(0, 38));

        DefaultTableCellRenderer header =
            new DefaultTableCellRenderer();

        header.setHorizontalAlignment(
            SwingConstants.CENTER
        );

        header.setOpaque(true);
        header.setBackground(GREEN);
        header.setForeground(Color.WHITE);

        header.setFont(new Font(
            "SansSerif", Font.BOLD, 14
        ));

        table.getTableHeader()
            .setDefaultRenderer(header);
    }

    // ACTUALISATION DES OPERATIONS

    void refresh() {

        try {

            String sql;

            if (sale) {

                sql = "SELECT v.id_vente,"
                    + "v.date_vente,v.montant_total,"
                    + "COALESCE(CONCAT(c.prenom_client,"
                    + "' ',c.nom_client),'Client anonyme'),"
                    + "u.login FROM vente v "
                    + "LEFT JOIN client c "
                    + "ON c.id_client=v.id_client "
                    + "JOIN utilisateur u "
                    + "ON u.id_utilisateur=v.id_utilisateur "
                    + "ORDER BY v.id_vente DESC";

            } else {

                sql = "SELECT a.id_approvisionnement,"
                    + "a.date_approvisionnement,"
                    + "f.nom_fournisseur,u.login "
                    + "FROM approvisionnement a "
                    + "JOIN fournisseur f "
                    + "ON f.id_fournisseur=a.id_fournisseur "
                    + "JOIN utilisateur u "
                    + "ON u.id_utilisateur=a.id_utilisateur "
                    + "ORDER BY a.id_approvisionnement DESC";
            }

            String[] columns = sale

                ? new String[]{
                    "ID", "Date", "Total MAD",
                    "Client", "Utilisateur"
                }

                : new String[]{
                    "ID", "Date",
                    "Fournisseur", "Utilisateur"
                };

            grid.setModel(new DefaultTableModel(
                DB.rows(sql), columns
            ) {

                @Override
                public boolean isCellEditable(int r, int c) {
                    return false;
                }
            });

            count.setText(
                grid.getRowCount() + " opération(s)"
            );

        } catch (Exception e) {
            Main.error(e);
        }
    }

    // CONSULTATION DES DETAILS

    void details() throws Exception {

        if (grid.getSelectedRow() < 0) {
            throw new Exception(
                "Sélectionnez une opération"
            );
        }

        var r = DB.rows(

            "SELECT m.nom_medicament,"

            + (sale
                ? "l.quantite_vendue,l.prix_vente,l.sous_total"
                : "l.quantite_recue")

            + " FROM ligne_" + t + " l"
            + " JOIN medicament m"
            + " ON m.id_medicament=l.id_medicament"
            + " WHERE l.id_" + t + "=?",

            grid.getValueAt(grid.getSelectedRow(), 0)
        );

        JTable table = new JTable(
            new DefaultTableModel(

                r,

                sale

                    ? new String[]{
                        "Médicament", "Quantité",
                        "Prix", "Sous-total"
                    }

                    : new String[]{
                        "Médicament", "Quantité"
                    }

            ) {

                @Override
                public boolean isCellEditable(int r, int c) {
                    return false;
                }
            }
        );

        styleTable(table);

        JScrollPane scroll = new JScrollPane(table);

        scroll.setPreferredSize(
            new Dimension(560, 210)
        );

        JOptionPane.showMessageDialog(
            this,
            scroll,
            "Détails de l'opération",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    // MEDICAMENT

    record Item(
        int id,
        String name,
        BigDecimal price,
        int stock
    ) {

        @Override
        public String toString() {

            return name + " | " + price
                + " MAD | stock " + stock;
        }
    }

    // CLIENT OU FOURNISSEUR

    record Party(Integer id, String name) {

        @Override
        public String toString() {
            return name;
        }
    }

    // NOUVELLE OPERATION

    void create() throws Exception {

        JComboBox<Party> parties = new JComboBox<>();

        if (sale) {

            parties.addItem(
                new Party(null, "Client anonyme")
            );
        }

        String pt = sale ? "client" : "fournisseur";

        for (var r : DB.rows(

            "SELECT id_" + pt + ",nom_" + pt
            + " FROM " + pt

        )) {

            parties.addItem(new Party(
                ((Number) r[0]).intValue(),
                r[1].toString()
            ));
        }

        JComboBox<Item> meds = new JComboBox<>();

        for (var r : DB.rows(

            "SELECT id_medicament,nom_medicament,"
            + "prix_unitaire,quantite_stock"
            + " FROM medicament"

        )) {

            meds.addItem(new Item(
                ((Number) r[0]).intValue(),
                r[1].toString(),
                (BigDecimal) r[2],
                ((Number) r[3]).intValue()
            ));
        }

        JSpinner qty = new JSpinner(
            new SpinnerNumberModel(1, 1, 100000, 1)
        );

        parties.setPreferredSize(new Dimension(280, 30));
        meds.setPreferredSize(new Dimension(280, 30));
        qty.setPreferredSize(new Dimension(280, 30));

        var cart = new LinkedHashMap<Item, Integer>();

        DefaultListModel<String> list =
            new DefaultListModel<>();

        JList<String> view = new JList<>(list);

        view.setFixedCellHeight(28);

        view.setFont(new Font(
            "SansSerif", Font.PLAIN, 14
        ));

        view.setSelectionBackground(
            new Color(207, 234, 226)
        );

        JLabel total = new JLabel("Total : 0.00 MAD");

        total.setFont(new Font(
            "SansSerif", Font.BOLD, 22
        ));

        total.setForeground(GREEN);

        // CALCUL AUTOMATIQUE DU TOTAL

        Runnable redraw = () -> {

            list.clear();

            BigDecimal sum = BigDecimal.ZERO;

            for (var en : cart.entrySet()) {

                BigDecimal subtotal =
                    en.getKey().price().multiply(
                        BigDecimal.valueOf(en.getValue())
                    );

                list.addElement(

                    en.getKey().name()
                    + " x " + en.getValue()

                    + (sale
                        ? "   |   " + subtotal.setScale(
                            2, RoundingMode.HALF_UP
                          ) + " MAD"
                        : "")
                );

                sum = sum.add(subtotal);
            }

            total.setText(
                "Total : "
                + sum.setScale(2, RoundingMode.HALF_UP)
                + " MAD"
            );
        };

        JButton add = button("Ajouter ligne", GREEN);

        JButton remove = button("Retirer ligne", RED);

        // AJOUTER UN MEDICAMENT

        add.addActionListener(e -> {

            Item m = (Item) meds.getSelectedItem();

            if (m == null) return;

            try {

                qty.commitEdit();

            } catch (java.text.ParseException ex) {

                Main.error(
                    new Exception("Quantité invalide")
                );

                return;
            }

            int n = cart.getOrDefault(m, 0)
                + (Integer) qty.getValue();

            if (sale && n > m.stock()) {

                Main.error(
                    new Exception("Stock insuffisant")
                );

                return;
            }

            cart.put(m, n);

            redraw.run();
        });

        // RETIRER UN MEDICAMENT

        remove.addActionListener(e -> {

            int i = view.getSelectedIndex();

            if (i >= 0) {

                cart.remove(
                    new ArrayList<>(cart.keySet()).get(i)
                );

                redraw.run();
            }
        });

        // DESIGN DU FORMULAIRE

        JPanel p = new JPanel(
            new BorderLayout(10, 10)
        );

        p.setPreferredSize(new Dimension(520, 350));
        p.setBackground(Color.WHITE);

        p.setBorder(
            BorderFactory.createEmptyBorder(
                8, 8, 8, 8
            )
        );

        JPanel fields = new JPanel(
            new GridLayout(0, 2, 8, 8)
        );

        fields.setOpaque(false);

        fields.add(new JLabel(
            sale ? "Client" : "Fournisseur"
        ));

        fields.add(parties);

        fields.add(new JLabel("Médicament"));
        fields.add(meds);

        fields.add(new JLabel("Quantité"));
        fields.add(qty);

        fields.add(add);
        fields.add(remove);

        p.add(fields, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(view);

        scroll.setPreferredSize(
            new Dimension(450, 120)
        );

        scroll.setBorder(
            BorderFactory.createTitledBorder(
                "Médicaments sélectionnés"
            )
        );

        p.add(scroll, BorderLayout.CENTER);

        if (sale) {
            p.add(total, BorderLayout.SOUTH);
        }

        Object[] options = {
            "Enregistrer", "Annuler"
        };

        int result = JOptionPane.showOptionDialog(

            this,
            p,

            sale
                ? "Nouvelle vente"
                : "Nouvel approvisionnement",

            JOptionPane.DEFAULT_OPTION,
            JOptionPane.PLAIN_MESSAGE,
            null,
            options,
            options[0]
        );

        if (result != 0) return;

        if (cart.isEmpty()
                || parties.getSelectedItem() == null) {

            throw new Exception(
                "Informations manquantes"
            );
        }

        Party party = (Party) parties.getSelectedItem();

        // ENREGISTREMENT DANS MYSQL

        try (Connection c = DB.open()) {

            c.setAutoCommit(false);

            try {

                BigDecimal sum = BigDecimal.ZERO;

                for (var en : cart.entrySet()) {

                    sum = sum.add(

                        en.getKey().price().multiply(
                            BigDecimal.valueOf(en.getValue())
                        )
                    );
                }

                int key;

                String sql = sale

                    ? "INSERT INTO vente(date_vente,"
                        + "montant_total,id_client,id_utilisateur)"
                        + " VALUES(NOW(),?,?,?)"

                    : "INSERT INTO approvisionnement("
                        + "date_approvisionnement,"
                        + "id_fournisseur,id_utilisateur)"
                        + " VALUES(NOW(),?,?)";

                try (var st = c.prepareStatement(
                    sql, Statement.RETURN_GENERATED_KEYS
                )) {

                    int i = 1;

                    if (sale) {
                        st.setBigDecimal(i++, sum);
                    }

                    st.setObject(i++, party.id());
                    st.setInt(i, Main.user);

                    st.executeUpdate();

                    try (var r = st.getGeneratedKeys()) {

                        if (!r.next()) {

                            throw new Exception(
                                "Identifiant non généré"
                            );
                        }

                        key = r.getInt(1);
                    }
                }

                for (var en : cart.entrySet()) {

                    Item m = en.getKey();

                    int n = en.getValue();

                    // MISE A JOUR AUTOMATIQUE DU STOCK

                    try (var st = sale

                        ? DB.stmt(c,

                            "UPDATE medicament SET "
                            + "quantite_stock=quantite_stock-?"
                            + " WHERE id_medicament=?"
                            + " AND quantite_stock>=?",

                            n, m.id(), n
                        )

                        : DB.stmt(c,

                            "UPDATE medicament SET "
                            + "quantite_stock=quantite_stock+?"
                            + " WHERE id_medicament=?",

                            n, m.id()
                        )

                    ) {

                        if (st.executeUpdate() != 1) {

                            throw new Exception(
                                "Stock insuffisant ou "
                                + "médicament supprimé"
                            );
                        }
                    }

                    // ENREGISTREMENT DES LIGNES

                    try (var st = sale

                        ? DB.stmt(c,

                            "INSERT INTO ligne_vente("
                            + "quantite_vendue,prix_vente,"
                            + "sous_total,id_vente,id_medicament)"
                            + " VALUES(?,?,?,?,?)",

                            n,
                            m.price(),

                            m.price().multiply(
                                BigDecimal.valueOf(n)
                            ),

                            key,
                            m.id()
                        )

                        : DB.stmt(c,

                            "INSERT INTO ligne_approvisionnement("
                            + "quantite_recue,"
                            + "id_approvisionnement,id_medicament)"
                            + " VALUES(?,?,?)",

                            n, key, m.id()
                        )

                    ) {

                        st.executeUpdate();
                    }
                }

                c.commit();

            } catch (Exception e) {

                c.rollback();

                throw e;
            }
        }

        JOptionPane.showMessageDialog(

            this,

            sale
                ? "Vente enregistrée avec succès !"
                : "Approvisionnement enregistré avec succès !",

            "Succès",

            JOptionPane.INFORMATION_MESSAGE
        );

        refresh();
    }
}
