package resqhub.models;

public enum DisasterType {
    FLOOD("Flood", "flood"),
    EARTHQUAKE("Earthquake", "quake"),
    INDUSTRIAL_ACCIDENT("Industrial Accident", "industrial"),
    WILDFIRE("Wildfire", "fire"),
    LANDSLIDE("Landslide", "landslide");

    private final String displayName;
    private final String photo; // picks the photo in styles.css, e.g. "fire" for .photo--fire

    private DisasterType(String displayName, String photo) {
        this.displayName = displayName;
        this.photo = photo;
    }

    /** Finds the type from its name in the DB, e.g. "Wildfire"; null if the name is missing or unknown. */
    public static DisasterType fromDisplayName(String name) {
        for (DisasterType type : values()) {
            if (type.displayName.equalsIgnoreCase(name)) {
                return type;
            }
        }
        return null;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getPhoto() {
        return photo;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
