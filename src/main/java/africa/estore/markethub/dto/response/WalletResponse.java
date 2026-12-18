package africa.estore.markethub.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class WalletResponse {
    private String id;
    private String userId;
    private Long balanceKobo;
}
