package service;

import model.LoginRecord;
import java.util.List;

public class Detector {

    public String detect(List<LoginRecord> history, LoginRecord current) {

        boolean ipChanged = false;
        boolean oddHour = current.hour < 6 || current.hour > 23;

        String lastIP = null;

        for (LoginRecord r : history) {
            if (r.user.equals(current.user)) {
                lastIP = r.ip;
            }
        }

        if (lastIP != null && !lastIP.equals(current.ip)) {
            ipChanged = true;
        }

        if (ipChanged && oddHour) {
            return "SUSPICIOUS ACTIVITY";
        }

        if (ipChanged || oddHour) {
            return "WARNING";
        }

        return "NORMAL";
    }
}