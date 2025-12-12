package View;

import Controller.MainController;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;

public class Profile extends JFrame {

    private String username;
    private JTextField usernameField;
    private JTextField phoneField;
    private JTextField nomField;
    private JTextField prenomField;
    private JTextField ageField;
    private JTextField poidsField;
    private JTextField tailleField;
    private ButtonGroup genderGroup;
    private JRadioButton maleRadio;
    private JRadioButton femaleRadio;

    public Profile(String username) {
        this.username = username;
        initializeUI();
    }

    private void initializeUI() {
        // =======================
        // Frame Setup
        // =======================
        setTitle("GYM Agenda Profile");
        setSize(1000, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        ImageIcon icon = new ImageIcon(getClass().getResource("/agenda.png"));
        setIconImage(icon.getImage());

        // =======================
        // Background Panel (RED)
        // =======================
        JPanel backgroundPanel = new JPanel(new GridBagLayout());
        backgroundPanel.setBackground(new Color(0xC34141));
        add(backgroundPanel, BorderLayout.CENTER);

        // =======================
        // White Card Panel
        // =======================
        JPanel cardPanel = new RoundedPanel(25, Color.WHITE);
        cardPanel.setPreferredSize(new Dimension(800, 650));
        cardPanel.setLayout(new BoxLayout(cardPanel, BoxLayout.Y_AXIS));
        cardPanel.setBorder(BorderFactory.createEmptyBorder(20, 60, 20, 60));
        backgroundPanel.add(cardPanel);

        // =======================
        // Title
        // =======================
        JLabel title = new JLabel("Set Up Profile");
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        title.setBorder(BorderFactory.createEmptyBorder(10, 0, 20, 0));
        cardPanel.add(title);

        // =================================================
        // Top Section (Image + Username + Phone)
        // =================================================
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 30, 10));
        topPanel.setBackground(Color.WHITE);
        topPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        cardPanel.add(topPanel);

        // Profile image placeholder
        JLabel imagePlaceholder = new JLabel();
        imagePlaceholder.setPreferredSize(new Dimension(100, 100));
        imagePlaceholder.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));
        imagePlaceholder.setHorizontalAlignment(SwingConstants.CENTER);
        imagePlaceholder.setIcon(new ImageIcon(new BufferedImage(40, 40, BufferedImage.TYPE_INT_ARGB)));
        topPanel.add(imagePlaceholder);

        // Column for username and phone
        Box userBox = Box.createVerticalBox();

        // Username label and field
        JLabel usernameLabel = new JLabel("Nom d'utilisateur");
        usernameLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        usernameField = createTextField(username);
        usernameField.setEditable(false);
        usernameField.setBackground(new Color(0xE8E8E8));
        usernameField.setForeground(Color.DARK_GRAY);

        // Phone label and field
        JLabel phoneLabel = new JLabel("Numéro de téléphone*");
        phoneLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        phoneField = createTextField("");
        phoneField.setForeground(Color.BLACK);

        userBox.add(usernameLabel);
        userBox.add(Box.createVerticalStrut(3));
        userBox.add(usernameField);
        userBox.add(Box.createVerticalStrut(10));
        userBox.add(phoneLabel);
        userBox.add(Box.createVerticalStrut(3));
        userBox.add(phoneField);

        topPanel.add(userBox);

        // =======================
        // About You Section
        // =======================
        JLabel aboutLabel = new JLabel("About You");
        aboutLabel.setFont(new Font("Arial", Font.BOLD, 18));
        aboutLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        aboutLabel.setBorder(BorderFactory.createEmptyBorder(15, 0, 10, 0));
        cardPanel.add(aboutLabel);

        JPanel aboutPanel = new JPanel();
        aboutPanel.setBackground(Color.WHITE);
        aboutPanel.setLayout(new BoxLayout(aboutPanel, BoxLayout.Y_AXIS));
        aboutPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Create labeled fields and store references
        nomField = createLabeledField(aboutPanel, "Nom*");
        prenomField = createLabeledField(aboutPanel, "Prénom*");
        ageField = createLabeledField(aboutPanel, "Age*");
        poidsField = createLabeledField(aboutPanel, "Poids*");
        tailleField = createLabeledField(aboutPanel, "Taille*");

        // Gender selection
        JPanel genderPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        genderPanel.setBackground(Color.WHITE);
        genderPanel.setLayout(new BoxLayout(genderPanel, BoxLayout.Y_AXIS));
        genderPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Gender label
        JLabel genderLabel = new JLabel("Sexe*");
        genderLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        genderLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        genderPanel.add(genderLabel);
        genderPanel.add(Box.createVerticalStrut(8));

        // Radio buttons panel
        JPanel radioPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        radioPanel.setBackground(Color.WHITE);
        radioPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        maleRadio = new JRadioButton("Male");
        femaleRadio = new JRadioButton("Female");

        maleRadio.setBackground(Color.WHITE);
        femaleRadio.setBackground(Color.WHITE);

        genderGroup = new ButtonGroup();
        genderGroup.add(maleRadio);
        genderGroup.add(femaleRadio);

        radioPanel.add(maleRadio);
        radioPanel.add(Box.createHorizontalStrut(20));
        radioPanel.add(femaleRadio);

        genderPanel.add(radioPanel);

        aboutPanel.add(genderPanel);

        cardPanel.add(aboutPanel);

        // =======================
        // Buttons
        // =======================
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 10));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton cancelButton = new JButton("Cancel");
        cancelButton.setFocusPainted(false);
        cancelButton.setBackground(Color.WHITE);
        cancelButton.setForeground(Color.BLACK);
        cancelButton.setBorderPainted(false);
        cancelButton.setFont(new Font("Arial", Font.PLAIN, 14));

        JButton saveButton = new JButton("Save");
        saveButton.setFocusPainted(false);
        saveButton.setBackground(new Color(0xC34141));
        saveButton.setForeground(Color.WHITE);
        saveButton.setFont(new Font("Arial", Font.BOLD, 14));
        saveButton.setPreferredSize(new Dimension(80, 35));

        buttonPanel.add(cancelButton);
        buttonPanel.add(saveButton);

        cardPanel.add(Box.createVerticalStrut(10));
        cardPanel.add(buttonPanel);

        // Actions
        saveButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (validateFields()) {
                    dispose();
                    javax.swing.SwingUtilities.invokeLater(MainController::new);
                }
            }
        });

        cancelButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                dispose();
                new Register().setVisible(true);
            }
        });
    }

    // ============================
    // Validation Method
    // ============================
    private boolean validateFields() {
        // Check phone
        if (phoneField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Veuillez entrer votre numéro de téléphone!",
                    "Champ obligatoire",
                    JOptionPane.WARNING_MESSAGE);
            return false;
        }

        // Check nom
        if (nomField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Veuillez entrer votre nom!",
                    "Champ obligatoire",
                    JOptionPane.WARNING_MESSAGE);
            return false;
        }

        // Check prénom
        if (prenomField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Veuillez entrer votre prénom!",
                    "Champ obligatoire",
                    JOptionPane.WARNING_MESSAGE);
            return false;
        }

        // Check age
        if (ageField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Veuillez entrer votre âge!",
                    "Champ obligatoire",
                    JOptionPane.WARNING_MESSAGE);
            return false;
        }

        // Validate age is a number
        try {
            int age = Integer.parseInt(ageField.getText().trim());
            if (age < 1 || age > 120) {
                JOptionPane.showMessageDialog(this,
                        "L'âge doit être entre 1 et 120!",
                        "Âge invalide",
                        JOptionPane.WARNING_MESSAGE);
                return false;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "L'âge doit être un nombre!",
                    "Âge invalide",
                    JOptionPane.WARNING_MESSAGE);
            return false;
        }

        // Check poids
        if (poidsField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Veuillez entrer votre poids!",
                    "Champ obligatoire",
                    JOptionPane.WARNING_MESSAGE);
            return false;
        }

        // Check taille
        if (tailleField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Veuillez entrer votre taille!",
                    "Champ obligatoire",
                    JOptionPane.WARNING_MESSAGE);
            return false;
        }

        // Check gender
        if (!maleRadio.isSelected() && !femaleRadio.isSelected()) {
            JOptionPane.showMessageDialog(this,
                    "Veuillez sélectionner votre sexe!",
                    "Champ obligatoire",
                    JOptionPane.WARNING_MESSAGE);
            return false;
        }

        return true;
    }

    // ============================
    // Helpers
    // ============================

    private JTextField createLabeledField(JPanel parentPanel, String labelText) {
        JPanel fieldPanel = new JPanel();
        fieldPanel.setBackground(Color.WHITE);
        fieldPanel.setLayout(new BoxLayout(fieldPanel, BoxLayout.Y_AXIS));
        fieldPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        fieldPanel.setMaximumSize(new Dimension(450, 55));

        // Add label
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Arial", Font.PLAIN, 13));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        fieldPanel.add(label);
        fieldPanel.add(Box.createVerticalStrut(3));

        // Add text field
        JTextField textField = createTextField("");
        textField.setAlignmentX(Component.LEFT_ALIGNMENT);
        textField.setForeground(Color.BLACK);
        fieldPanel.add(textField);
        fieldPanel.add(Box.createVerticalStrut(5));

        parentPanel.add(fieldPanel);

        return textField;
    }

    private JTextField createTextField(String text) {
        JTextField textField = new JTextField(text);
        textField.setPreferredSize(new Dimension(400, 32));
        textField.setMaximumSize(new Dimension(400, 32));
        textField.setBackground(new Color(0xF0F0F0));
        textField.setFont(new Font("Arial", Font.PLAIN, 14));
        textField.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        return textField;
    }

    // ============================
    // Rounded Panel
    // ============================
    class RoundedPanel extends JPanel {
        private final int cornerRadius;
        private final Color backgroundColor;

        public RoundedPanel(int radius, Color bgColor) {
            this.cornerRadius = radius;
            this.backgroundColor = bgColor;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(backgroundColor);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), cornerRadius, cornerRadius);
        }
    }
}