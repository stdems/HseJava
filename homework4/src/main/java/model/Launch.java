package model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class Launch {
    private final String id;
    private final String name;

    @SerializedName("flight_number")
    private final int flightNumber;

    @SerializedName("date_utc")
    private final String dateUtc;

    private final Boolean success;
    private final boolean upcoming;
    private final String details;
    private final List<Failure> failures;
    private final List<Core> cores;

    public Launch(String id, String name, int flightNumber, String dateUtc, Boolean success, boolean upcoming, String details, List<Failure> failures, List<Core> cores) {
        this.id = id;
        this.name = name;
        this.flightNumber = flightNumber;
        this.dateUtc = dateUtc;
        this.success = success;
        this.upcoming = upcoming;
        this.details = details;
        this.failures = failures;
        this.cores = cores;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public int getFlightNumber() { return flightNumber; }
    public String getDateUtc() { return dateUtc; }
    public Boolean getSuccess() { return success; }
    public boolean isUpcoming() { return upcoming; }
    public String getDetails() { return details; }
    public List<Failure> getFailures() { return failures; }
    public List<Core> getCores() { return cores; }
}
