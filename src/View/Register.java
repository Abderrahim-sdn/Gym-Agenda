package View;

import Util.PasswordUtil;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.Properties;

public class Register extends JFrame {

    private static final String USERS_FILE = "users.properties";

    public Register() {
        // Configuration de la fenêtre
        this.setTitle("GYM Agenda - Inscription");
        this.setSize(1000, 700);
        this.setDefaultCloseOperation(EXIT_ON_CLOSE);
        ImageIcon icon = new ImageIcon(getClass().getResource("/agenda.png"));
        this.setIconImage(icon.getImage());
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Panneau d'arrière-plan principal (rouge)
        JPanel backgroundPanel = new JPanel();
        backgroundPanel.setBackground(new Color(0xC34141));
        backgroundPanel.setLayout(new GridBagLayout());
        add(backgroundPanel, BorderLayout.CENTER);

        // Carte d'inscription blanche
        JPanel cardPanel = new RoundedPanel(25, Color.WHITE);
        cardPanel.setPreferredSize(new Dimension(600, 450));
        cardPanel.setLayout(new BoxLayout(cardPanel, BoxLayout.Y_AXIS));
        backgroundPanel.add(cardPanel);

        // Titre
        JLabel title = new JLabel("Inscription", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 30));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        title.setBorder(BorderFactory.createEmptyBorder(40, 0, 40, 0));
        cardPanel.add(title);

        // Libellé du nom d'utilisateur
        JLabel usernameLabel = new JLabel("Nom d'utilisateur");
        usernameLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        usernameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        cardPanel.add(usernameLabel);
        cardPanel.add(Box.createRigidArea(new Dimension(0, 5)));

        // Champ nom d'utilisateur
        JTextField usernameField = new JTextField();
        usernameField.setMaximumSize(new Dimension(400, 40));
        usernameField.setBackground(new Color(0xF0F0F0));
        usernameField.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        usernameField.setFont(new Font("Arial", Font.PLAIN, 16));
        usernameField.setAlignmentX(Component.CENTER_ALIGNMENT);
        cardPanel.add(usernameField);
        cardPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        // Libellé du mot de passe
        JLabel passwordLabel = new JLabel("Mot de passe (minimum 6 caractères)");
        passwordLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        passwordLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        cardPanel.add(passwordLabel);
        cardPanel.add(Box.createRigidArea(new Dimension(0, 5)));

        // Champ mot de passe (utiliser JPasswordField)
        JPasswordField passwordField = new JPasswordField();
        passwordField.setMaximumSize(new Dimension(400, 40));
        passwordField.setBackground(new Color(0xF0F0F0));
        passwordField.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        passwordField.setFont(new Font("Arial", Font.PLAIN, 16));
        passwordField.setAlignmentX(Component.CENTER_ALIGNMENT);
        passwordField.setEchoChar('•');
        cardPanel.add(passwordField);
        cardPanel.add(Box.createRigidArea(new Dimension(0, 30)));

        // Bouton d'inscription
        JButton registerButton = new JButton("S'inscrire");
        registerButton.setBackground(new Color(0xC34141));
        registerButton.setForeground(Color.WHITE);
        registerButton.setFocusPainted(false);
        registerButton.setFont(new Font("Arial", Font.BOLD, 18));
        registerButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        registerButton.setMaximumSize(new Dimension(400, 50));
        registerButton.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        cardPanel.add(registerButton);
        cardPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        // Déjà un compte
        JLabel registerLabel = new JLabel("Vous avez déjà un compte? ");
        JLabel loginLink = new JLabel("Se connecter");
        loginLink.setForeground(new Color(0xC34141));
        loginLink.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loginLink.setFont(new Font("Arial", Font.PLAIN, 15));

        JPanel registerPanel = new JPanel();
        registerPanel.setBackground(Color.WHITE);
        registerPanel.add(registerLabel);
        registerPanel.add(loginLink);
        registerPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        cardPanel.add(registerPanel);

        // Actions de survol + clic pour le lien de connexion
        loginLink.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                loginLink.setText("<html><u>Se connecter</u></html>");
            }

            @Override
            public void mouseExited(MouseEvent e) {
                loginLink.setText("Se connecter");
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                dispose();
                new Login().setVisible(true);
            }
        });

        // Action pour le bouton d'inscription avec stockage sécurisé du mot de passe
        registerButton.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());

            // Validation
            if (username.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Veuillez entrer un nom d'utilisateur!",
                        "Champ requis",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (password.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Veuillez entrer un mot de passe!",
                        "Champ requis",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Validation de la force du mot de passe
            if (password.length() < 6) {
                JOptionPane.showMessageDialog(this,
                        "Le mot de passe doit contenir au moins 6 caractères!",
                        "Mot de passe faible",
                        JOptionPane.WARNING_MESSAGE);
                passwordField.setText("");
                return;
            }

            try {
                File file = new File(USERS_FILE);
                Properties props = new Properties();

                if (file.exists()) {
                    try (FileInputStream in = new FileInputStream(file)) {
                        props.load(in);
                    }
                }

                if (props.containsKey(username)) {
                    JOptionPane.showMessageDialog(this,
                            "Ce nom d'utilisateur existe déjà!",
                            "Nom d'utilisateur existant",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // Hacher le mot de passe avant de le stocker
                String hashedPassword = PasswordUtil.hashPassword(password);
                props.setProperty(username, hashedPassword);

                try (FileOutputStream out = new FileOutputStream(file)) {
                    props.store(out, "Utilisateurs enregistrés - Les mots de passe sont hachés de manière sécurisée");
                }

                JOptionPane.showMessageDialog(this,
                        "Compte créé avec succès!",
                        "Succès",
                        JOptionPane.INFORMATION_MESSAGE);
                dispose();
                new Profile(username).setVisible(true);

            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this,
                        "Erreur lors de l'enregistrement!",
                        "Erreur",
                        JOptionPane.ERROR_MESSAGE);
            } finally {
                // Effacer le mot de passe de la mémoire
                passwordField.setText("");
            }
        });

        // Ajouter la prise en charge de la touche Entrée
        passwordField.addActionListener(e -> registerButton.doClick());
    }

    // Panneau arrondi auxiliaire
    class RoundedPanel extends JPanel {
        private int cornerRadius;
        private Color backgroundColor;

        public RoundedPanel(int radius, Color bgColor) {
            this.cornerRadius = radius;
            this.backgroundColor = bgColor;
            setOpaque(false);
        }

        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Dimension arcs = new Dimension(cornerRadius, cornerRadius);
            int width = getWidth();
            int height = getHeight();
            Graphics2D graphics = (Graphics2D) g;
            graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            graphics.setColor(backgroundColor);
            graphics.fillRoundRect(0, 0, width - 1, height - 1,
                    arcs.width, arcs.height);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Register().setVisible(true));
    }
}