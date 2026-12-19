package africa.estore.markethub.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PaymentInitResponse {
    private String authorizationUrl;
    private String accessCode;
    private String reference;
}
