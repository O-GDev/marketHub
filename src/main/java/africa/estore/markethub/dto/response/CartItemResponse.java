package africa.estore.markethub.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CartItemResponse {
    private String id;
    private String productId;
    private String productName;
    private Integer quantity;
    private Long unitPriceKobo;
    private Long lineTotalKobo;
}
