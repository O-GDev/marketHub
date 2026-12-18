package africa.estore.markethub.dto.response;

import africa.estore.markethub.model.TransactionStatus;
import africa.estore.markethub.model.TransactionType;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class TransactionResponse {
    private String id;
    private String reference;
    private Long amountKobo;
    private TransactionType type;
    private TransactionStatus status;
    private String orderId;
    private LocalDateTime createdAt;
}
