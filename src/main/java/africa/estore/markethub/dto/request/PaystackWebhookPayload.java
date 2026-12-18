package africa.estore.markethub.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PaystackWebhookPayload {
    private String event;
    private PaystackWebhookData data;
}
