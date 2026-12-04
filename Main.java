
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

public class Main {

    static JFrame frame;
    static int user;

    static final Color GREEN = new Color(8, 123, 101);
    static final Color DARK_GREEN = new Color(6, 91, 76);
    static final Color BACKGROUND = new Color(242, 247, 246);
    static final Color WHITE = Color.WHITE;
    static final Color TEXT = new Color(35, 55, 50);
    static final Color MUTED = new Color(110, 125, 120);

    static final Font NORMAL = new Font("Segoe UI", Font.PLAIN, 14);
    static final Font BOLD = new Font("Segoe UI", Font.BOLD, 14);

    static void error(Exception e) {
        JOptionPane.showMessageDialog(
            frame,
            e.getMessage(),
            "Erreur",
            JOptionPane.ERROR_MESSAGE
        );
    }

    static String hash(char[] p, byte[] salt) throws Exception {

        return Base64.getEncoder().encodeToString(
            SecretKeyFactory
                .getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(
                    new PBEKeySpec(p, salt, 210000, 256)
                )
                .getEncoded()
        );
    }

    // THEME GENERAL

    static void theme() {

        try {
            UIManager.setLookAndFeel(
                UIManager.getCrossPlatformLookAndFeelClassName()
            );
        } catch (Exception e) {
            e.printStackTrace();
        }

        UIManager.put("Panel.background", BACKGROUND);
        UIManager.put("Label.font", NORMAL);
        UIManager.put("Label.foreground", TEXT);

        UIManager.put("Button.font", BOLD);
        UIManager.put("Button.background", GREEN);
        UIManager.put("Button.foreground", WHITE);

        UIManager.put("TextField.font", NORMAL);
        UIManager.put("TextField.background", WHITE);
        UIManager.put("TextField.foreground", TEXT);

        UIManager.put("PasswordField.font", NORMAL);
        UIManager.put("PasswordField.background", WHITE);

        UIManager.put("ComboBox.font", NORMAL);
        UIManager.put("ComboBox.background", WHITE);

        UIManager.put("Table.font", NORMAL);
        UIManager.put("Table.background", WHITE);
        UIManager.put("Table.foreground", TEXT);

        UIManager.put(
            "Table.selectionBackground",
            new Color(207, 235, 226)
        );

        UIManager.put("Table.selectionForeground", TEXT);

        UIManager.put(
            "Table.gridColor",
            new Color(225, 235, 230)
        );

        UIManager.put("TableHeader.font", BOLD);
        UIManager.put("TableHeader.background", GREEN);
        UIManager.put("TableHeader.foreground", WHITE);

        UIManager.put("OptionPane.background", BACKGROUND);
        UIManager.put("OptionPane.messageFont", NORMAL);
    }

    // CREATION DES BOUTONS

    static JButton button(String text, Color color) {

        JButton b = new JButton(text);

        b.setFont(BOLD);
        b.setBackground(color);
        b.setForeground(WHITE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setOpaque(true);

        b.setCursor(new Cursor(Cursor.HAND_CURSOR));

        b.setBorder(
            new EmptyBorder(12, 18, 12, 18)
        );

        return b;
    }

    // CREATION DES LABELS

    static JLabel label(String text, int size, Color color) {

        JLabel l = new JLabel(text);

        l.setFont(
            new Font("Segoe UI", Font.BOLD, size)
        );

        l.setForeground(color);

        return l;
    }

    // STYLE DES CHAMPS

    static void styleField(JTextField field) {

        field.setFont(NORMAL);
        field.setBackground(WHITE);

        field.setPreferredSize(new Dimension(300, 42));
        field.setMinimumSize(new Dimension(300, 42));
        field.setMaximumSize(new Dimension(300, 42));

        field.setBorder(
            new CompoundBorder(
                new LineBorder(new Color(200, 215, 210)),
                new EmptyBorder(8, 12, 8, 12)
            )
        );
    }

    // INTERFACE DE CONNEXION CENTREE

    static void login() {

        user = 0;

        frame.getContentPane().removeAll();
        frame.getRootPane().setDefaultButton(null);

        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(BACKGROUND);

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(WHITE);

        card.setPreferredSize(new Dimension(440, 480));

        card.setBorder(
            new CompoundBorder(
                new LineBorder(new Color(215, 230, 225)),
                new EmptyBorder(25, 35, 25, 35)
            )
        );

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(WHITE);

        // LOGO ET TITRE

        JLabel logo = label("+", 45, GREEN);
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = label("PharmaGestion", 28, GREEN);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel(
            "Connectez-vous à votre espace"
        );

        subtitle.setFont(NORMAL);
        subtitle.setForeground(MUTED);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        // CHAMPS DE CONNEXION

        JTextField n = new JTextField("admin");
        JPasswordField w = new JPasswordField();

        styleField(n);
        styleField(w);

        n.setAlignmentX(Component.CENTER_ALIGNMENT);
        w.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel loginLabel = label(
            "Nom d'utilisateur", 14, TEXT
        );

        JLabel passwordLabel = label(
            "Mot de passe", 14, TEXT
        );

        loginLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        passwordLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        loginLabel.setHorizontalAlignment(SwingConstants.LEFT);
        passwordLabel.setHorizontalAlignment(SwingConstants.LEFT);

        loginLabel.setPreferredSize(new Dimension(300, 22));
        loginLabel.setMaximumSize(new Dimension(300, 22));

        passwordLabel.setPreferredSize(new Dimension(300, 22));
        passwordLabel.setMaximumSize(new Dimension(300, 22));

        // BOUTON DE CONNEXION

        JButton b = button("Se connecter", GREEN);

        b.setPreferredSize(new Dimension(300, 44));
        b.setMinimumSize(new Dimension(300, 44));
        b.setMaximumSize(new Dimension(300, 44));

        b.setAlignmentX(Component.CENTER_ALIGNMENT);

        // BOUTON DE CREATION DU COMPTE

        JButton a = button(
            "Créer le premier compte", DARK_GREEN
        );

        a.setPreferredSize(new Dimension(300, 42));
        a.setMinimumSize(new Dimension(300, 42));
        a.setMaximumSize(new Dimension(300, 42));

        a.setAlignmentX(Component.CENTER_ALIGNMENT);

        // ORGANISATION DU FORMULAIRE

        form.add(logo);
        form.add(title);
        form.add(Box.createVerticalStrut(5));
        form.add(subtitle);

        form.add(Box.createVerticalStrut(25));

        form.add(loginLabel);
        form.add(Box.createVerticalStrut(6));
        form.add(n);

        form.add(Box.createVerticalStrut(16));

        form.add(passwordLabel);
        form.add(Box.createVerticalStrut(6));
        form.add(w);

        form.add(Box.createVerticalStrut(22));
        form.add(b);

        form.add(Box.createVerticalStrut(10));
        form.add(a);

        // MASQUER LA CREATION SI UN COMPTE EXISTE

        try {

            int count = ((Number) DB.rows(
                "SELECT COUNT(*) FROM utilisateur"
            )[0][0]).intValue();

            a.setVisible(count == 0);

        } catch (Exception x) {
            error(x);
        }

        // CENTRER LE FORMULAIRE ET LA CARTE

        card.add(form);
        root.add(card);

        frame.add(root, BorderLayout.CENTER);
        frame.getRootPane().setDefaultButton(b);

        // AUTHENTIFICATION

        b.addActionListener(e -> {

            try {

                var r = DB.rows(
                    "SELECT id_utilisateur,mot_de_passe_hash "
                    + "FROM utilisateur WHERE login=?",
                    n.getText().trim()
                );

                if (r.length == 0) {

                    throw new Exception(
                        "Identifiants incorrects"
                    );
                }

                String[] h = r[0][1]
                    .toString().split(":");

                if (!MessageDigest.isEqual(

                    hash(
                        w.getPassword(),
                        Base64.getDecoder().decode(h[0])
                    ).getBytes(),

                    h[1].getBytes()

                )) {

                    throw new Exception(
                        "Identifiants incorrects"
                    );
                }

                user = ((Number) r[0][0]).intValue();

                w.setText("");

                home();

            } catch (Exception x) {
                error(x);
            }
        });

        // CREATION DU PREMIER COMPTE

        a.addActionListener(e -> {

            try {

                int count = ((Number) DB.rows(
                    "SELECT COUNT(*) FROM utilisateur"
                )[0][0]).intValue();

                if (count != 0) {

                    throw new Exception(
                        "Compte déjà créé"
                    );
                }

                if (n.getText().isBlank()
                        || w.getPassword().length < 8) {

                    throw new Exception(
                        "Login obligatoire et mot de passe "
                        + "de 8 caractères minimum"
                    );
                }

                byte[] salt = new byte[16];

                new SecureRandom().nextBytes(salt);

                DB.run(
                    "INSERT INTO utilisateur"
                    + "(login,mot_de_passe_hash,role)"
                    + " VALUES(?,?,?)",

                    n.getText().trim(),

                    Base64.getEncoder()
                        .encodeToString(salt)
                        + ":" + hash(w.getPassword(), salt),

                    "ADMIN"
                );

                JOptionPane.showMessageDialog(
                    frame,
                    "Compte créé avec succès"
                );

                a.setVisible(false);
                w.setText("");

                card.revalidate();
                card.repaint();

            } catch (Exception x) {
                error(x);
            }
        });

        frame.revalidate();
        frame.repaint();
    }

    // PERSONNALISATION DES COMPOSANTS

    static void styleComponents(Container container) {

        for (Component c : container.getComponents()) {

            if (c instanceof JTable table) {

                table.setRowHeight(34);
                table.setFont(NORMAL);
                table.setFillsViewportHeight(true);

                table.setSelectionBackground(
                    new Color(207, 235, 226)
                );

                table.getTableHeader().setFont(BOLD);

                table.getTableHeader().setBackground(GREEN);
                table.getTableHeader().setForeground(WHITE);

                table.getTableHeader().setPreferredSize(
                    new Dimension(0, 38)
                );
            }

            if (c instanceof JButton b) {

                b.setFont(BOLD);
                b.setBackground(GREEN);
                b.setForeground(WHITE);
                b.setFocusPainted(false);
                b.setBorderPainted(false);
                b.setOpaque(true);

                b.setBorder(
                    new EmptyBorder(10, 16, 10, 16)
                );

                b.setCursor(
                    new Cursor(Cursor.HAND_CURSOR)
                );

                if ("Supprimer".equals(b.getText())) {

                    b.setBackground(
                        new Color(200, 65, 65)
                    );
                }
            }

            if (c instanceof JTextField field) {

                field.setFont(NORMAL);

                field.setBorder(
                    new CompoundBorder(
                        new LineBorder(
                            new Color(200, 215, 210)
                        ),
                        new EmptyBorder(7, 10, 7, 10)
                    )
                );
            }

            if (c instanceof Container child) {
                styleComponents(child);
            }
        }
    }

    // CHARGEMENT DES RUBRIQUES

    static JPanel createPage(int index) {

        return switch (index) {

            case 0 -> new Dashboard();

            case 1 -> new Crud(
                "medicament",
                "nom_medicament,description,"
                + "prix_unitaire,quantite_stock,seuil_minimal"
            );

            case 2 -> new Crud(
                "client",
                "nom_client,prenom_client,"
                + "telephone_client,adresse_client"
            );

            case 3 -> new Crud(
                "fournisseur",
                "nom_fournisseur,telephone_fournisseur,"
                + "email_fournisseur,adresse_fournisseur"
            );

            case 4 -> new Movement(true);

            case 5 -> new Movement(false);

            default -> new Dashboard();
        };
    }

    // INTERFACE PRINCIPALE

    static void home() {

        frame.getContentPane().removeAll();
        frame.getRootPane().setDefaultButton(null);

        JPanel root = new JPanel(new BorderLayout());

        // BARRE SUPERIEURE

        JPanel header = new JPanel(
            new BorderLayout(15, 0)
        );

        header.setBackground(GREEN);

        header.setBorder(
            new EmptyBorder(15, 22, 15, 22)
        );

        JLabel brand = label(
            "+  PharmaGestion", 25, WHITE
        );

        header.add(brand, BorderLayout.WEST);

        JButton logout = button(
            "Déconnexion", DARK_GREEN
        );

        logout.addActionListener(e -> {

            user = 0;
            login();
        });

        header.add(logout, BorderLayout.EAST);

        root.add(header, BorderLayout.NORTH);

        // MENU LATERAL

        JPanel sidebar = new JPanel();

        sidebar.setLayout(
            new BoxLayout(sidebar, BoxLayout.Y_AXIS)
        );

        sidebar.setBackground(DARK_GREEN);

        sidebar.setPreferredSize(
            new Dimension(215, 0)
        );

        sidebar.setBorder(
            new EmptyBorder(22, 12, 20, 12)
        );

        JLabel menuTitle = label(
            "NAVIGATION", 13,
            new Color(190, 225, 215)
        );

        menuTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(menuTitle);
        sidebar.add(Box.createVerticalStrut(18));

        String[] names = {

            "Tableau de bord",
            "Médicaments",
            "Clients",
            "Fournisseurs",
            "Ventes",
            "Approvisionnements"
        };

        // ESPACE DE TRAVAIL

        JPanel workspace = new JPanel(
            new BorderLayout(0, 15)
        );

        workspace.setBackground(BACKGROUND);

        workspace.setBorder(
            new EmptyBorder(22, 22, 22, 22)
        );

        JLabel pageTitle = label(
            "Tableau de bord", 26, TEXT
        );

        workspace.add(pageTitle, BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout());

        content.setBackground(WHITE);

        content.setBorder(
            new EmptyBorder(12, 12, 12, 12)
        );

        workspace.add(content, BorderLayout.CENTER);

        JButton[] menus = new JButton[names.length];

        for (int i = 0; i < names.length; i++) {

            final int index = i;

            JButton menu = button(
                names[i], DARK_GREEN
            );

            menu.setHorizontalAlignment(
                SwingConstants.LEFT
            );

            menu.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 46)
            );

            menu.setAlignmentX(
                Component.LEFT_ALIGNMENT
            );

            menus[i] = menu;

            sidebar.add(menu);
            sidebar.add(Box.createVerticalStrut(7));

            menu.addActionListener(e -> {

                for (JButton item : menus) {
                    item.setBackground(DARK_GREEN);
                }

                menu.setBackground(GREEN);

                pageTitle.setText(names[index]);

                content.removeAll();

                JPanel page = createPage(index);

                styleComponents(page);

                content.add(page, BorderLayout.CENTER);

                content.revalidate();
                content.repaint();
            });
        }

        sidebar.add(Box.createVerticalGlue());

        JLabel footer = new JLabel(
            "Gestion de pharmacie"
        );

        footer.setForeground(
            new Color(190, 225, 215)
        );

        footer.setFont(
            new Font("Segoe UI", Font.PLAIN, 12)
        );

        sidebar.add(footer);

        root.add(sidebar, BorderLayout.WEST);
        root.add(workspace, BorderLayout.CENTER);

        frame.add(root, BorderLayout.CENTER);

        // OUVRIR LE TABLEAU DE BORD

        menus[0].doClick();

        frame.revalidate();
        frame.repaint();
    }

    // DEMARRAGE DE L'APPLICATION

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            theme();

            frame = new JFrame(
                "PharmaGestion - Gestion de pharmacie"
            );

            frame.setSize(1150, 720);

            frame.setMinimumSize(
                new Dimension(850, 550)
            );

            frame.setDefaultCloseOperation(
                JFrame.EXIT_ON_CLOSE
            );

            frame.setLocationRelativeTo(null);

            frame.setExtendedState(
                JFrame.MAXIMIZED_BOTH
            );

            login();

            frame.setVisible(true);
        });
    }
}
