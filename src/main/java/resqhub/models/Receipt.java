package resqhub.models;

import java.time.LocalDateTime;

/** Snapshot of a submitted offer, shown on the confirmation page. */
public class Receipt {

    private final Pledge pledge;
    private final Need need;
    private final LocalDateTime deliveryTime;

    public Receipt(Pledge pledge, Need need, LocalDateTime deliveryTime) {
        this.pledge = pledge;
        this.need = need;
        this.deliveryTime = deliveryTime;
    }

    public Pledge getPledge() { return pledge; }
    public Need getNeed() { return need; }
    public LocalDateTime getDeliveryTime() { return deliveryTime; }
}
