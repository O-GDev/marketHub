package africa.estore.markethub.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class InitializePaymentRequest {
    @NotNull @Min(1)
    private Long amountKobo;
    private String callbackUrl;
}
