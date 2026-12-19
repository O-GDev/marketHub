package africa.estore.markethub.service;

import africa.estore.markethub.dto.request.AddToCartRequest;
import africa.estore.markethub.dto.request.UpdateCartItemRequest;
import africa.estore.markethub.dto.response.CartResponse;

public interface CartService {
    CartResponse getMyCart();
    CartResponse addItem(AddToCartRequest request);
    CartResponse updateItem(String itemId, UpdateCartItemRequest request);
    CartResponse removeItem(String itemId);
    void clear();
}
