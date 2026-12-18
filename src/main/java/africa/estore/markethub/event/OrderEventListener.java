package africa.estore.markethub.event;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
public class OrderEventListener {

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onPlaced(OrderPlacedEvent event) {
        log.info("order.placed orderId={} customerId={} totalKobo={}", event.orderId(), event.customerId(), event.totalKobo());
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onPaid(OrderPaidEvent event) {
        log.info("order.paid orderId={} customerId={} totalKobo={}", event.orderId(), event.customerId(), event.totalKobo());
    }
}
