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
        setSize(420, 300);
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

        panel.add(createLabel("IP:", fg));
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
        try {
            String user = userField.getText();
            int hour = Integer.parseInt(hourField.getText());
            String ip = ipField.getText();

            if (hour < 0 || hour > 23) {
                JOptionPane.showMessageDialog(this, "Invalid hour!");
                return;
            }

            LoginRecord record = new LoginRecord(user, hour, ip);
            String risk = analyzer.analyze(record);

            resultLabel.setText("Result: " + risk);

            if (risk.equals("HIGH RISK")) {
                resultLabel.setForeground(Color.RED);
            } else if (risk.equals("MEDIUM RISK")) {
                resultLabel.setForeground(Color.ORANGE);
            } else {
                resultLabel.setForeground(Color.GREEN);
            }

            analyzer.addRecord(record);
            save(record);
            log("Checked: " + risk);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Input error!");
            log("Input error");
        }
    }

    private void save(LoginRecord r) {
        try (FileWriter fw = new FileWriter(Config.get("defaultDataPath"), true)) {
            fw.write(r.user + "," + r.hour + "," + r.ip + "\\n");
        } catch (IOException e) {
            log("Save error");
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
            log("Load error");
        }
    }

    private void log(String text) {
        try (FileWriter fw = new FileWriter(Config.get("logPath"), true)) {
            fw.write(LocalDateTime.now() + " - " + text + "\\n");
        } catch (IOException ignored) {}
    }
}