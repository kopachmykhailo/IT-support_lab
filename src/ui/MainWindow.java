package ui;

import model.LoginRecord;
import service.RiskAnalyzer;
import config.Config;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.*;
import java.time.LocalDateTime;
import java.util.Scanner;

public class MainWindow extends JFrame {

    private JTextField userField = new JTextField();
    private JTextField hourField = new JTextField();
    private JTextField ipField = new JTextField();
    private JLabel resultLabel = new JLabel("Result: ");

    private RiskAnalyzer analyzer = new RiskAnalyzer();

    public MainWindow() {
        setTitle("Login Risk Analyzer");
        setSize(450, 300);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // 🌙 Dark theme
        Color bg = new Color(30, 30, 30);
        Color fg = new Color(220, 220, 220);
        Color inputBg = new Color(50, 50, 50);

        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(5, 2, 10, 10));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        panel.setBackground(bg);

        // Labels
        panel.add(createLabel("User:", fg));
        panel.add(styleField(userField, inputBg, fg));

        panel.add(createLabel("Hour (0-23):", fg));
        panel.add(styleField(hourField, inputBg, fg));

        panel.add(createLabel("IP (наприклад, 0.0.0.0):", fg));
        panel.add(styleField(ipField, inputBg, fg));

        // Button
        JButton checkBtn = new JButton("Check Login");
        checkBtn.setFocusPainted(false);
        checkBtn.setBackground(new Color(70, 130, 180));
        checkBtn.setForeground(Color.WHITE);
        checkBtn.setFont(new Font("Arial", Font.BOLD, 14));

        panel.add(checkBtn);

        // Result label
        resultLabel.setForeground(fg);
        resultLabel.setFont(new Font("Arial", Font.BOLD, 14));
        panel.add(resultLabel);

        add(panel);

        load();

        checkBtn.addActionListener(e -> handleCheck());
    }

    private JLabel createLabel(String text, Color color) {
        JLabel label = new JLabel(text);
        label.setForeground(color);
        label.setFont(new Font("Arial", Font.PLAIN, 14));
        return label;
    }

    private JTextField styleField(JTextField field, Color bg, Color fg) {
        field.setBackground(bg);
        field.setForeground(fg);
        field.setCaretColor(Color.WHITE);
        field.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        return field;
    }

    private void handleCheck() {
        String user = userField.getText().trim();
        String ip = ipField.getText().trim();
        String hourText = hourField.getText().trim();

        // Перевірка пустих полів
        if (user.isEmpty() || ip.isEmpty() || hourText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Input error!");
            log("Input error: пусті поля");
            return;
        }

        // Перевірка години
        int hour;
        try {
            hour = Integer.parseInt(hourText);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Input error: некоректна година!");
            log("Input error: некоректна година");
            return;
        }
        if (hour < 0 || hour > 23) {
            JOptionPane.showMessageDialog(this, "Invalid hour!");
            log("Input error: година поза діапазоном 0-23");
            return;
        }

        // Перевірка IP
        if (!isValidIP(ip)) {
            JOptionPane.showMessageDialog(this, "Input error: некоректний IP!");
            log("Input error: некоректний IP");
            return;
        }

        // ✅ Лише після успішної перевірки створюємо запис
        LoginRecord record = new LoginRecord(user, hour, ip);
        String risk = analyzer.analyze(record);
        analyzer.addRecord(record);
        save(record);
        log("Checked: " + risk);

        resultLabel.setText("Result: " + risk);
        if (risk.equals("HIGH RISK")) {
            resultLabel.setForeground(Color.RED);
        } else if (risk.equals("MEDIUM RISK")) {
            resultLabel.setForeground(Color.ORANGE);
        } else {
            resultLabel.setForeground(Color.GREEN);
        }
    }

    private boolean isValidIP(String ip) {
        String[] parts = ip.split("\\.");
        if (parts.length != 4) return false;
        try {
            for (String part : parts) {
                int num = Integer.parseInt(part);
                if (num < 0 || num > 255) return false;
            }
        } catch (NumberFormatException e) {
            return false;
        }
        return true;
    }

    private void save(LoginRecord r) {
        try (FileWriter fw = new FileWriter(Config.get("defaultDataPath"), true)) {
            fw.write(r.user + "," + r.hour + "," + r.ip + "\n");
        } catch (IOException e) {
            log("Save error: " + e.getMessage());
        }
    }

    private void load() {
        File f = new File(Config.get("defaultDataPath"));
        if (!f.exists()) return;

        try (Scanner sc = new Scanner(f)) {
            while (sc.hasNextLine()) {
                String[] p = sc.nextLine().split(",");
                analyzer.addRecord(new LoginRecord(p[0], Integer.parseInt(p[1]), p[2]));
            }
        } catch (Exception e) {
            log("Load error: " + e.getMessage());
        }
    }

    private void log(String text) {
        try (FileWriter fw = new FileWriter(Config.get("logPath"), true)) {
            fw.write(LocalDateTime.now() + " - " + text + "\n");
        } catch (IOException ignored) {}
    }
}