package model;

public class Failure {
    private final int time;
    private final Integer altitude;
    private final String reason;

    public Failure(int time, Integer altitude, String reason) {
        this.time = time;
        this.altitude = altitude;
        this.reason = reason;
    }

    public int getTime() { return time; }
    public Integer getAltitude() { return altitude; }
    public String getReason() { return reason; }
}
