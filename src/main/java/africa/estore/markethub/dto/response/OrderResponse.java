package africa.estore.markethub.dto.response;

import africa.estore.markethub.model.OrderStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
public class OrderResponse {
    private String id;
    private String customerId;
    private OrderStatus status;
    private Long totalKobo;
    private List<OrderItemResponse> items;
    private LocalDateTime createdAt;
}
