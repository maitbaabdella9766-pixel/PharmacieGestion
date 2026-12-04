
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Objects;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

class Crud extends JPanel {

    private final Color GREEN = new Color(10, 120, 100);
    private final Color BG = new Color(240, 245, 243);
    private final Color TEXT = new Color(30, 50, 45);
    private final Color RED = new Color(190, 45, 45);

    String t, id;
    String[] f;

    JTable grid = new JTable();
    JTextField search = new JTextField(20);
    JLabel count = new JLabel();

    Crud(String t, String fields) {
        super(new BorderLayout(0, 15));

        this.t = t;
        id = "id_" + t;
        f = fields.split(",");

        setBackground(BG);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // En-tête
        JPanel header = new JPanel(new BorderLayout(0, 15));
        header.setOpaque(false);

        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));

        JLabel title = new JLabel(switch (t) {
            case "medicament" -> "Gestion des médicaments";
            case "client" -> "Gestion des clients";
            default -> "Gestion des fournisseurs";
        });

        title.setFont(new Font("Segoe UI", Font.BOLD, 23));
        title.setForeground(TEXT);

        JLabel subtitle = new JLabel(
            "Consulter et gérer les informations enregistrées"
        );

        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(Color.GRAY);

        titles.add(title);
        titles.add(Box.createVerticalStrut(5));
        titles.add(subtitle);

        header.add(titles, BorderLayout.NORTH);

        // Barre de recherche et boutons
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        bar.setBackground(Color.WHITE);

        search.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        search.setPreferredSize(new Dimension(210, 36));
        search.setToolTipText("Rechercher par nom ou identifiant");

        JLabel searchLabel = new JLabel("Recherche :");
        searchLabel.setForeground(TEXT);

        bar.add(searchLabel);
        bar.add(search);

        for (String s : new String[]{
            "Rechercher", "Actualiser", "Ajouter",
            "Modifier", "Supprimer"
        }) {

            JButton b = button(s, s.equals("Supprimer") ? RED : GREEN);

            bar.add(b);

            b.addActionListener(e -> {
                try {
                    switch (s) {
                        case "Ajouter" -> edit(false);
                        case "Modifier" -> edit(true);
                        case "Supprimer" -> delete();
                        case "Actualiser" -> search.setText("");
                    }

                    refresh();

                } catch (Exception x) {
                    Main.error(x);
                }
            });
        }

        search.addActionListener(e -> refresh());

        header.add(bar, BorderLayout.CENTER);
        add(header, BorderLayout.NORTH);

        // Tableau
        grid.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        grid.setRowHeight(38);
        grid.setBackground(Color.WHITE);
        grid.setForeground(TEXT);
        grid.setSelectionBackground(new Color(215, 239, 230));
        grid.setSelectionForeground(TEXT);
        grid.setGridColor(new Color(225, 230, 228));
        grid.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        grid.setFillsViewportHeight(true);
        grid.setAutoCreateRowSorter(true);

        JTableHeader th = grid.getTableHeader();
        th.setBackground(GREEN);
        th.setForeground(Color.WHITE);
        th.setFont(new Font("Segoe UI", Font.BOLD, 14));
        th.setPreferredSize(new Dimension(0, 42));
        th.setReorderingAllowed(false);

        JScrollPane scroll = new JScrollPane(grid);
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setBorder(BorderFactory.createLineBorder(
            new Color(215, 225, 220)
        ));

        add(scroll, BorderLayout.CENTER);

        // Nombre de résultats
        count.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        count.setForeground(Color.GRAY);

        add(count, BorderLayout.SOUTH);

        refresh();
    }

    JButton button(String text, Color color) {

        JButton b = new JButton(text);

        b.setBackground(color);
        b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setOpaque(true);

        b.setBorder(BorderFactory.createEmptyBorder(
            10, 15, 10, 15
        ));

        b.setCursor(Cursor.getPredefinedCursor(
            Cursor.HAND_CURSOR
        ));

        return b;
    }

    // Noms lisibles des colonnes
    String label(String field) {

        return switch (field) {
            case "id_medicament",
                 "id_client",
                 "id_fournisseur" -> "ID";

            case "nom_medicament" -> "Médicament";
            case "description" -> "Description";
            case "prix_unitaire" -> "Prix (MAD)";
            case "quantite_stock" -> "Stock disponible";
            case "seuil_minimal" -> "Seuil minimal";

            case "nom_client" -> "Nom";
            case "prenom_client" -> "Prénom";
            case "telephone_client" -> "Téléphone";
            case "adresse_client" -> "Adresse";

            case "nom_fournisseur" -> "Fournisseur";
            case "telephone_fournisseur" -> "Téléphone";
            case "email_fournisseur" -> "Email";
            case "adresse_fournisseur" -> "Adresse";

            default -> field;
        };
    }

    Object selected() throws Exception {

        int row = grid.getSelectedRow();

        if (row < 0) {
            throw new Exception("Veuillez sélectionner une ligne.");
        }

        return grid.getModel().getValueAt(
            grid.convertRowIndexToModel(row), 0
        );
    }

    // Recherche et actualisation
    void refresh() {

        try {
            String cols = id + "," + String.join(",", f);
            String q = "%" + search.getText().trim() + "%";

            String sql = "SELECT " + cols + " FROM " + t
                + " WHERE CAST(" + id + " AS CHAR) LIKE ?"
                + " OR " + f[0] + " LIKE ?";

            ArrayList<Object> params = new ArrayList<>();

            params.add(q);
            params.add(q);

            if (t.equals("client")) {

                sql += " OR prenom_client LIKE ?"
                    + " OR CONCAT(nom_client,' ',prenom_client) LIKE ?"
                    + " OR CONCAT(prenom_client,' ',nom_client) LIKE ?";

                params.add(q);
                params.add(q);
                params.add(q);
            }

            sql += " ORDER BY " + id;

            String[] columns = cols.split(",");

            for (int i = 0; i < columns.length; i++) {
                columns[i] = label(columns[i]);
            }

            grid.setModel(new DefaultTableModel(
                DB.rows(sql, params.toArray()), columns
            ) {
                @Override
                public boolean isCellEditable(int r, int c) {
                    return false;
                }
            });

            grid.getColumnModel().getColumn(0).setPreferredWidth(50);
            grid.getColumnModel().getColumn(0).setMaxWidth(75);

            // Affichage du stock faible en rouge
            if (t.equals("medicament")) {

                grid.getColumnModel().getColumn(4)
                    .setCellRenderer(new DefaultTableCellRenderer() {

                    @Override
                    public Component getTableCellRendererComponent(
                        JTable table, Object value,
                        boolean selected, boolean focus,
                        int row, int column
                    ) {

                        Component c = super.getTableCellRendererComponent(
                            table, value, selected, focus, row, column
                        );

                        int modelRow = table.convertRowIndexToModel(row);

                        int stock = ((Number) table.getModel()
                            .getValueAt(modelRow, 4)).intValue();

                        int seuil = ((Number) table.getModel()
                            .getValueAt(modelRow, 5)).intValue();

                        c.setForeground(stock < seuil ? RED : TEXT);

                        c.setFont(new Font(
                            "Segoe UI",
                            stock < seuil ? Font.BOLD : Font.PLAIN,
                            14
                        ));

                        setHorizontalAlignment(SwingConstants.CENTER);

                        return c;
                    }
                });
            }

            count.setText(grid.getRowCount() + " résultat(s)");

        } catch (Exception e) {
            Main.error(e);
        }
    }

    // Ajouter ou modifier
    void edit(boolean update) throws Exception {

        Object key = update ? selected() : null;

        int row = update
            ? grid.convertRowIndexToModel(grid.getSelectedRow())
            : -1;

        JPanel p = new JPanel(new GridBagLayout());

        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        GridBagConstraints gc = new GridBagConstraints();

        gc.insets = new Insets(7, 7, 7, 7);
        gc.fill = GridBagConstraints.HORIZONTAL;

        JTextField[] in = new JTextField[f.length];

        for (int i = 0; i < f.length; i++) {

            gc.gridy = i;
            gc.gridx = 0;
            gc.weightx = 0;

            JLabel l = new JLabel(label(f[i]));

            l.setFont(new Font("Segoe UI", Font.BOLD, 14));
            l.setForeground(TEXT);

            p.add(l, gc);

            String value = update
                ? Objects.toString(
                    grid.getModel().getValueAt(row, i + 1), ""
                )
                : "";

            in[i] = new JTextField(value, 22);

            in[i].setFont(new Font("Segoe UI", Font.PLAIN, 14));
            in[i].setPreferredSize(new Dimension(260, 35));

            gc.gridx = 1;
            gc.weightx = 1;

            p.add(in[i], gc);
        }

        String title = update
            ? "Modifier les informations"
            : "Nouvel enregistrement";

        while (true) {

            int result = JOptionPane.showOptionDialog(
                this,
                p,
                title,
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE,
                null,
                new String[]{"Enregistrer", "Annuler"},
                "Enregistrer"
            );

            if (result != 0) {
                return;
            }

            try {

                ArrayList<Object> v = new ArrayList<>();

                for (int i = 0; i < f.length; i++) {

                    String s = in[i].getText().trim();

                    if ((i == 0 || f[i].equals("prenom_client"))
                        && s.isBlank()) {

                        throw new Exception(
                            label(f[i]) + " obligatoire."
                        );
                    }

                    switch (f[i]) {

                        case "prix_unitaire" -> {

                            BigDecimal n;

                            try {
                                n = new BigDecimal(s.replace(',', '.'));
                            } catch (NumberFormatException e) {
                                throw new Exception("Prix invalide.");
                            }

                            if (n.signum() < 0 || n.scale() > 2
                                || n.compareTo(
                                    new BigDecimal("99999999.99")
                                ) > 0) {

                                throw new Exception("Prix invalide.");
                            }

                            v.add(n);
                        }

                        case "quantite_stock", "seuil_minimal" -> {

                            int n;

                            try {
                                n = Integer.parseInt(s);
                            } catch (NumberFormatException e) {
                                throw new Exception(
                                    label(f[i]) + " : entier obligatoire."
                                );
                            }

                            if (n < 0) {
                                throw new Exception(
                                    "La quantité ne peut pas être négative."
                                );
                            }

                            v.add(n);
                        }

                        case "email_fournisseur" -> {

                            if (!s.isEmpty() && !s.matches(
                                "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"
                            )) {
                                throw new Exception("Adresse email invalide.");
                            }

                            v.add(s);
                        }

                        default -> v.add(s);
                    }
                }

                if (update) {

                    v.add(key);

                    DB.run(
                        "UPDATE " + t + " SET "
                        + String.join("=?,", f)
                        + "=? WHERE " + id + "=?",
                        v.toArray()
                    );

                } else {

                    DB.run(
                        "INSERT INTO " + t
                        + "(" + String.join(",", f) + ") VALUES("
                        + String.join(",", Collections.nCopies(f.length, "?"))
                        + ")",
                        v.toArray()
                    );
                }

                search.setText("");

                JOptionPane.showMessageDialog(
                    this,
                    update
                        ? "Modification effectuée avec succès !"
                        : "Enregistrement ajouté avec succès !",
                    "Succès",
                    JOptionPane.INFORMATION_MESSAGE
                );

                return;

            } catch (Exception e) {
                Main.error(e);
            }
        }
    }

    // Supprimer
    void delete() throws Exception {

        Object key = selected();

        int answer = JOptionPane.showOptionDialog(
            this,
            "Voulez-vous vraiment supprimer cet enregistrement ?",
            "Confirmation de suppression",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE,
            null,
            new String[]{"Supprimer", "Annuler"},
            "Annuler"
        );

        if (answer != 0) {
            return;
        }

        try {

            DB.run(
                "DELETE FROM " + t + " WHERE " + id + "=?",
                key
            );

            search.setText("");

            JOptionPane.showMessageDialog(
                this,
                "Suppression effectuée avec succès !",
                "Succès",
                JOptionPane.INFORMATION_MESSAGE
            );

        } catch (Exception e) {

            if (e instanceof java.sql.SQLException
                && ((java.sql.SQLException) e).getErrorCode() == 1451) {

                throw new Exception(
                    "Suppression impossible : cet enregistrement "
                    + "est lié à une autre opération."
                );
            }

            throw e;
        }
    }
}
