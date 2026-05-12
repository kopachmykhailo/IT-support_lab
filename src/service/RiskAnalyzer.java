package service;

import model.LoginRecord;
import java.util.*;

public class RiskAnalyzer {

    private List<LoginRecord> history = new ArrayList<>();

    public void addRecord(LoginRecord record) {
        history.add(record);
    }

    public String analyze(LoginRecord current) {
        int sameHour = 0;
        int sameIP = 0;

        for (LoginRecord r : history) {
            if (r.user.equals(current.user)) {
                if (Math.abs(r.hour - current.hour) <= 2) sameHour++;
                if (r.ip.equals(current.ip)) sameIP++;
            }
        }

        int score = sameHour + sameIP;

        if (score >= 3) return "LOW RISK";
        else if (score == 2) return "MEDIUM RISK";
        else return "HIGH RISK";
    }

    public List<LoginRecord> getHistory() {
        return history;
    }
}