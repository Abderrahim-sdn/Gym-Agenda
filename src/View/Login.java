package View;

import Controller.MainController;
import Util.PasswordUtil;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.FileInputStream;
import java.util.Properties;

public class Login extends JFrame {
    public Login() {
        setTitle("GYM Agenda - Connexion");
        setSize(1000, 700);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Panneau d'arrière-plan
        JPanel backgroundPanel = new JPanel(new GridBagLayout());
        backgroundPanel.setBackground(new Color(0xC34141));
        add(backgroundPanel, BorderLayout.CENTER);

        ImageIcon icon = new ImageIcon(getClass().getResource("/agenda.png"));
        setIconImage(icon.getImage());

        // Panneau carte
        JPanel cardPanel = new RoundedPanel(25, Color.WHITE);
        cardPanel.setPreferredSize(new Dimension(600, 450));
        cardPanel.setLayout(new BoxLayout(cardPanel, BoxLayout.Y_AXIS));
        backgroundPanel.add(cardPanel);

        JLabel title = new JLabel("Connexion", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 30));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        title.setBorder(BorderFactory.createEmptyBorder(40, 0, 50, 0));
        cardPanel.add(title);

        // Libellé du nom d'utilisateur
        JLabel usernameLabel = new JLabel("Nom d'utilisateur");
        usernameLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        usernameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        cardPanel.add(usernameLabel);
        cardPanel.add(Box.createRigidArea(new Dimension(0, 5)));

        JTextField usernameField = new JTextField();
        usernameField.setMaximumSize(new Dimension(400, 40));
        usernameField.setBackground(new Color(0xF0F0F0));
        usernameField.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        usernameField.setFont(new Font("Arial", Font.PLAIN, 16));
        usernameField.setAlignmentX(Component.CENTER_ALIGNMENT);
        cardPanel.add(usernameField);
        cardPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        // Libellé du mot de passe
        JLabel passwordLabel = new JLabel("Mot de passe");
        passwordLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        passwordLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        cardPanel.add(passwordLabel);
        cardPanel.add(Box.createRigidArea(new Dimension(0, 5)));

        // Utiliser JPasswordField au lieu de JTextField pour une meilleure sécurité
        JPasswordField passwordField = new JPasswordField();
        passwordField.setMaximumSize(new Dimension(400, 40));
        passwordField.setBackground(new Color(0xF0F0F0));
        passwordField.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        passwordField.setFont(new Font("Arial", Font.PLAIN, 16));
        passwordField.setAlignmentX(Component.CENTER_ALIGNMENT);
        passwordField.setEchoChar('•');
        cardPanel.add(passwordField);
        cardPanel.add(Box.createRigidArea(new Dimension(0, 30)));

        JButton loginButton = new JButton("Se connecter");
        loginButton.setBackground(new Color(0xC34141));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFont(new Font("Arial", Font.BOLD, 18));
        loginButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginButton.setMaximumSize(new Dimension(400, 50));
        loginButton.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        loginButton.setFocusPainted(false);
        cardPanel.add(loginButton);
        cardPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        JLabel registerLabel = new JLabel("Pas de compte ? ");
        JLabel registerLink = new JLabel("S'inscrire");
        registerLink.setForeground(new Color(0xC34141));
        registerLink.setCursor(new Cursor(Cursor.HAND_CURSOR));
        registerLink.setFont(new Font("Arial", Font.PLAIN, 15));

        JPanel registerPanel = new JPanel();
        registerPanel.setBackground(Color.WHITE);
        registerPanel.add(registerLabel);
        registerPanel.add(registerLink);
        cardPanel.add(registerPanel);

        registerLink.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                dispose();
                new Register().setVisible(true);
            }
        });

        // Vérification de connexion mise à jour avec vérification de mot de passe sécurisée
        loginButton.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());

            // Validation
            if (username.isEmpty()) {
                JOptionPane.showMessageDialog(Login.this,
                        "Veuillez entrer un nom d'utilisateur!",
                        "Champ requis",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (password.isEmpty()) {
                JOptionPane.showMessageDialog(Login.this,
                        "Veuillez entrer un mot de passe!",
                        "Champ requis",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                File file = new File("users.properties");
                if (!file.exists()) {
                    JOptionPane.showMessageDialog(Login.this,
                            "Aucun utilisateur enregistré!",
                            "Erreur",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }

                Properties props = new Properties();
                try (FileInputStream in = new FileInputStream(file)) {
                    props.load(in);
                }

                // Vérifier si l'utilisateur existe
                if (!props.containsKey(username)) {
                    JOptionPane.showMessageDialog(Login.this,
                            "Ce nom d'utilisateur n'existe pas!",
                            "Erreur de connexion",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // Obtenir le mot de passe haché stocké
                String storedHash = props.getProperty(username);

                // Vérifier le mot de passe en utilisant une comparaison sécurisée
                if (PasswordUtil.verifyPassword(password, storedHash)) {
                    dispose();
                    // Passer le nom d'utilisateur au MainController
                    javax.swing.SwingUtilities.invokeLater(() -> new MainController(username));
                } else {
                    JOptionPane.showMessageDialog(Login.this,
                            "Mot de passe incorrect!",
                            "Erreur de connexion",
                            JOptionPane.ERROR_MESSAGE);
                }

            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(Login.this,
                        "Erreur lors de la connexion!",
                        "Erreur",
                        JOptionPane.ERROR_MESSAGE);
            } finally {
                // Effacer le mot de passe de la mémoire
                passwordField.setText("");
            }
        });

        // Ajouter la prise en charge de la touche Entrée
        passwordField.addActionListener(e -> loginButton.doClick());
    }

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
            Graphics2D graphics = (Graphics2D) g;
            graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            graphics.setColor(backgroundColor);
            graphics.fillRoundRect(0, 0, getWidth()-1, getHeight()-1,
                    cornerRadius, cornerRadius);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Login().setVisible(true));
    }
}