package africa.estore.markethub.service;

import africa.estore.markethub.dto.response.ProductResponse;
import africa.estore.markethub.model.Item;
import africa.estore.markethub.model.Product;
import africa.estore.markethub.repository.CartRepository;
import lombok.AllArgsConstructor;

@AllArgsConstructor
public class CartServiceImpl implements CartService {
    private final ProductService productService;
    private final CartRepository cartRepository;
    @Override
    public void addItemToCart(String productId, String userId) {
        ProductResponse product = productService.findProductById(productId);
        if(product != null){
            Item item = Item.builder().productName(product.getName()).build();
          cartRepository.save(item);
        };

    }

    @Override
    public void removeItemFromCart() {

    }

    @Override
    public void updateCart() {

    }
}
