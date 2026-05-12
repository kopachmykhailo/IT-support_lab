package ui;

import model.LoginRecord;
import service.RiskAnalyzer;
import service.Detector; // NEW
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
    private Detector detector = new Detector(); // NEW

    public MainWindow() {

        setTitle("Login Risk Analyzer");
        setSize(450, 300);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // COLORS
        Color bg = new Color(30, 30, 30);
        Color fg = new Color(220, 220, 220);

        // NEW: білий фон для input
        Color inputBg = Color.WHITE;

        JPanel panel = new JPanel();

        // NEW: виправлений layout
        panel.setLayout(new GridLayout(4, 2, 10, 10));

        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        panel.setBackground(bg);

        // USER
        panel.add(createLabel("User:", fg));
        panel.add(styleField(userField, inputBg));

        // HOUR
        panel.add(createLabel("Hour (0-23):", fg));
        panel.add(styleField(hourField, inputBg));

        // IP
        panel.add(createLabel("IP:", fg));
        panel.add(styleField(ipField, inputBg));

        // BUTTON
        JButton checkBtn = new JButton("Check Login");

        checkBtn.setFocusPainted(false);
        checkBtn.setBackground(new Color(70, 130, 180));
        checkBtn.setForeground(Color.WHITE);

        panel.add(checkBtn);

        // RESULT
        resultLabel.setForeground(fg);
        resultLabel.setFont(new Font("Arial", Font.BOLD, 14));

        panel.add(resultLabel);

        add(panel);

        // LOAD HISTORY
        load();

        checkBtn.addActionListener(e -> handleCheck());
    }

    private JLabel createLabel(String text, Color color) {

        JLabel label = new JLabel(text);

        label.setForeground(color);

        label.setFont(new Font("Arial", Font.BOLD, 14));

        return label;
    }

    // NEW: стиль input fields
    private JTextField styleField(JTextField field, Color bg) {

        field.setBackground(bg);

        // NEW: чорний текст
        field.setForeground(Color.BLACK);

        // NEW: чорний курсор
        field.setCaretColor(Color.BLACK);

        field.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        return field;
    }

    private void handleCheck() {

        String user = userField.getText().trim();
        String ip = ipField.getText().trim();
        String hourText = hourField.getText().trim();

        // VALIDATION
        if (user.isEmpty() || ip.isEmpty() || hourText.isEmpty()) {

            JOptionPane.showMessageDialog(this, "Input error!");

            log("Input error");

            return;
        }

        int hour;

        try {

            hour = Integer.parseInt(hourText);

        } catch (Exception e) {

            JOptionPane.showMessageDialog(this, "Invalid hour!");

            log("Invalid hour");

            return;
        }

        // VALID HOUR
        if (hour < 0 || hour > 23) {

            JOptionPane.showMessageDialog(this, "Hour must be 0-23");

            log("Hour out of range");

            return;
        }

        LoginRecord record = new LoginRecord(user, hour, ip);

        // OLD ANALYZER
        String risk = analyzer.analyze(record);

        // NEW DETECTOR
        String security = detector.detect(analyzer.getHistory(), record);

        analyzer.addRecord(record);

        save(record);

        log("Risk: " + risk + " | Security: " + security);

        // RESULT
        resultLabel.setText(risk + " | " + security);

        // COLORS
        if (security.equals("SUSPICIOUS ACTIVITY")) {

            resultLabel.setForeground(Color.RED);

        } else if (security.equals("WARNING")) {

            resultLabel.setForeground(Color.ORANGE);

        } else {

            resultLabel.setForeground(Color.GREEN);
        }
    }

    // SAVE DATA
    private void save(LoginRecord r) {

        try (FileWriter fw = new FileWriter(Config.get("defaultDataPath"), true)) {

            fw.write(r.user + "," + r.hour + "," + r.ip + "\n");

        } catch (IOException e) {

            log("Save error");
        }
    }

    // LOAD HISTORY
    private void load() {

        File f = new File(Config.get("defaultDataPath"));

        if (!f.exists()) return;

        try (Scanner sc = new Scanner(f)) {

            while (sc.hasNextLine()) {

                String[] p = sc.nextLine().split(",");

                analyzer.addRecord(
                        new LoginRecord(
                                p[0],
                                Integer.parseInt(p[1]),
                                p[2]
                        )
                );
            }

        } catch (Exception e) {

            log("Load error");
        }
    }

    // LOGGING
    private void log(String text) {

        try (FileWriter fw = new FileWriter(Config.get("logPath"), true)) {

            fw.write(LocalDateTime.now() + " - " + text + "\n");

        } catch (IOException ignored) {}
    }
}