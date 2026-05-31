package model;

import com.google.gson.annotations.SerializedName;

public class Core {
    @SerializedName("core")
    private final String core;

    private final Boolean reused;

    @SerializedName("landing_success")
    private final Boolean landingSuccess;

    public Core(String core, Boolean reused, Boolean landingSuccess) {
        this.core = core;
        this.reused = reused;
        this.landingSuccess = landingSuccess;
    }

    public String getCore() { return core; }
    public Boolean getReused() { return reused; }
    public Boolean getLandingSuccess() { return landingSuccess; }
}
