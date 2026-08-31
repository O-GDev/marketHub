package africa.estore.markethub.service;

public interface CartService {

    void addItemToCart(String productId, String userId);
    void removeItemFromCart();
    void updateCart();
}
