package View;

import Model.Event;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;

public class EventDialog extends JDialog {

    private JTextField titleField;
    private JTextField dateField;
    private JTextField hourField;
    private JTextField respField;
    private Event event;

    public EventDialog(JFrame parent) {
        super(parent, "Create a new event", true);
        initDialog();
    }

    private void initDialog() {
        setLayout(new BorderLayout());

        JPanel panel = new JPanel(new GridLayout(4, 2, 5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        panel.add(new JLabel("Title: "));
        titleField = new JTextField();
        panel.add(titleField);

        panel.add(new JLabel("Date (YYYY-MM-DD): "));
        dateField = new JTextField(LocalDate.now().toString());
        panel.add(dateField);

        panel.add(new JLabel("Hour (h-h): "));
        hourField = new JTextField();
        panel.add(hourField);

        panel.add(new JLabel("Coach: "));
        respField = new JTextField();
        panel.add(respField);

        add(panel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton saveBtn = new JButton("Save");
        saveBtn.setBackground(new Color(0xC34141));
        saveBtn.setForeground(Color.WHITE);
        saveBtn.setFocusPainted(false);
        saveBtn.addActionListener(e -> handleSave());

        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.addActionListener(e -> {
            event = null;
            dispose();
        });

        buttonPanel.add(cancelBtn);
        buttonPanel.add(saveBtn);
        add(buttonPanel, BorderLayout.SOUTH);

        setSize(350, 250);
        setLocationRelativeTo(getParent());
    }

    private void handleSave() {
        try {
            String title = titleField.getText().trim();
            LocalDate date = LocalDate.parse(dateField.getText().trim());
            String hour = hourField.getText().trim();
            String resp = respField.getText().trim();

            // Validation
            if (title.isEmpty() || hour.isEmpty() || resp.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all fields!");
                return;
            }

            if (!hour.matches("\\d{1,2}-\\d{1,2}")) {
                JOptionPane.showMessageDialog(this, "Hour must be like: 10-12");
                return;
            }

            event = new Event(title, date, hour, resp);

            dispose();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid date! Use YYYY-MM-DD");
        }
    }

    public Event showDialog() {
        setVisible(true);
        return event; // null if canceled or invalid
    }
}