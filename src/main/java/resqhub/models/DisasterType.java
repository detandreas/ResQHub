package resqhub.models;

public enum DisasterType {
    FLOOD("Flood"),
    EARTHQUAKE("Earthquake"),
    INDUSTRIAL_ACCIDENT("Industrial Accident"),
    WILDFIRE("Wildfire"),
    LANDSLIDE("Landslide");

    private final String displayName;

    private DisasterType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}

