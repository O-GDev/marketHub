package africa.estore.markethub.event;

public record OrderPaidEvent(String orderId, String customerId, Long totalKobo) {}
