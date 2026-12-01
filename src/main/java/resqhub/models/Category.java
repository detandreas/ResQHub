package resqhub.models;

public enum Category {
    GOODS("Goods"),
    VOLUNTEERS("Volunteers");

    private final String displayName; 

    Category(String displayName) {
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
