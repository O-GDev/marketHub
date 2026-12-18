package africa.estore.markethub.event;

public record OrderPlacedEvent(String orderId, String customerId, Long totalKobo) {}
