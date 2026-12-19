package africa.estore.markethub.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class CartResponse {
    private String id;
    private String userId;
    private List<CartItemResponse> items;
    private Long totalAmountKobo;
}
