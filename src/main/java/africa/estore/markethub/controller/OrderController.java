package africa.estore.markethub.controller;

import africa.estore.markethub.dto.request.PlaceOrderRequest;
import africa.estore.markethub.dto.request.UpdateOrderStatusRequest;
import africa.estore.markethub.dto.response.OrderResponse;
import africa.estore.markethub.dto.response.PagedResponse;
import africa.estore.markethub.model.OrderStatus;
import africa.estore.markethub.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {
    private final OrderService orderService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('CUSTOMER')")
    public OrderResponse place(@Valid @RequestBody PlaceOrderRequest request) {
        return orderService.placeOrder(request);
    }

    @PostMapping("/checkout")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('CUSTOMER')")
    public OrderResponse checkout(@RequestParam(required = false) String shippingAddress) {
        return orderService.checkoutFromCart(shippingAddress);
    }

    @PostMapping("/{id}/pay")
    @PreAuthorize("hasRole('CUSTOMER')")
    public OrderResponse pay(@PathVariable String id) {
        return orderService.pay(id);
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('VENDOR','ADMIN','CUSTOMER')")
    public OrderResponse updateStatus(@PathVariable String id, @Valid @RequestBody UpdateOrderStatusRequest request) {
        return orderService.updateStatus(id, request);
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('VENDOR','ADMIN','CUSTOMER')")
    public OrderResponse cancel(@PathVariable String id) {
        UpdateOrderStatusRequest request = new UpdateOrderStatusRequest();
        request.setStatus(OrderStatus.CANCELLED);
        return orderService.updateStatus(id, request);
    }

    @GetMapping("/{id}")
    public OrderResponse get(@PathVariable String id) {
        return orderService.getOrder(id);
    }

    @GetMapping
    public PagedResponse<OrderResponse> myOrders(@RequestParam(defaultValue = "0") int page,
                                                 @RequestParam(defaultValue = "20") int size) {
        return orderService.myOrders(page, size);
    }
}
