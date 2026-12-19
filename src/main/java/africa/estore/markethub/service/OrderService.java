package africa.estore.markethub.service;

import africa.estore.markethub.dto.request.PlaceOrderRequest;
import africa.estore.markethub.dto.request.UpdateOrderStatusRequest;
import africa.estore.markethub.dto.response.OrderResponse;
import africa.estore.markethub.dto.response.PagedResponse;

public interface OrderService {
    OrderResponse placeOrder(PlaceOrderRequest request);
    OrderResponse checkoutFromCart(String shippingAddress);
    OrderResponse pay(String orderId);
    OrderResponse updateStatus(String orderId, UpdateOrderStatusRequest request);
    OrderResponse getOrder(String orderId);
    PagedResponse<OrderResponse> myOrders(int page, int size);
}
