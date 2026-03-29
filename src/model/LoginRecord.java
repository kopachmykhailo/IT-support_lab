package model;

public class LoginRecord {
    public String user;
    public int hour;
    public String ip;

    public LoginRecord(String user, int hour, String ip) {
        this.user = user;
        this.hour = hour;
        this.ip = ip;
    }
}