package africa.estore.markethub.service;

import africa.estore.markethub.dto.request.AddToCartRequest;
import africa.estore.markethub.dto.request.UpdateCartItemRequest;
import africa.estore.markethub.dto.response.CartItemResponse;
import africa.estore.markethub.dto.response.CartResponse;
import africa.estore.markethub.exception.BadRequestException;
import africa.estore.markethub.exception.ResourceNotFoundException;
import africa.estore.markethub.model.Cart;
import africa.estore.markethub.model.Item;
import africa.estore.markethub.model.Product;
import africa.estore.markethub.repository.CartRepository;
import africa.estore.markethub.repository.ProductRepository;
import africa.estore.markethub.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {
    private final CartRepository cartRepository;
    private final ProductRepository productRepository;

    @Override
    @Transactional
    public CartResponse getMyCart() {
        return toResponse(getOrCreateCart(currentUserId()));
    }

    @Override
    @Transactional
    public CartResponse addItem(AddToCartRequest request) {
        Cart cart = getOrCreateCart(currentUserId());
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        if (product.getStockQty() < request.getQuantity()) {
            throw new BadRequestException("Insufficient stock for product " + product.getId());
        }

        Item existing = cart.getItems().stream()
                .filter(i -> product.getId().equals(i.getProductId()))
                .findFirst().orElse(null);
        if (existing != null) {
            int newQty = existing.getQuantity() + request.getQuantity();
            if (product.getStockQty() < newQty) throw new BadRequestException("Insufficient stock for product " + product.getId());
            existing.setQuantity(newQty);
            existing.setUnitPriceKobo(product.getPriceKobo());
            existing.setProductName(product.getName());
        } else {
            Item item = Item.builder()
                    .productId(product.getId())
                    .productName(product.getName())
                    .quantity(request.getQuantity())
                    .unitPriceKobo(product.getPriceKobo())
                    .build();
            cart.getItems().add(item);
        }
        recalc(cart);
        return toResponse(cartRepository.save(cart));
    }

    @Override
    @Transactional
    public CartResponse updateItem(String itemId, UpdateCartItemRequest request) {
        Cart cart = getOrCreateCart(currentUserId());
        Item item = cart.getItems().stream().filter(i -> itemId.equals(i.getId())).findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found"));
        Product product = productRepository.findById(item.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        if (product.getStockQty() < request.getQuantity()) {
            throw new BadRequestException("Insufficient stock for product " + product.getId());
        }
        item.setQuantity(request.getQuantity());
        item.setUnitPriceKobo(product.getPriceKobo());
        item.setProductName(product.getName());
        recalc(cart);
        return toResponse(cartRepository.save(cart));
    }

    @Override
    @Transactional
    public CartResponse removeItem(String itemId) {
        Cart cart = getOrCreateCart(currentUserId());
        boolean removed = cart.getItems().removeIf(i -> itemId.equals(i.getId()));
        if (!removed) throw new ResourceNotFoundException("Cart item not found");
        recalc(cart);
        return toResponse(cartRepository.save(cart));
    }

    @Override
    @Transactional
    public void clear() {
        Cart cart = getOrCreateCart(currentUserId());
        cart.getItems().clear();
        cart.setTotalAmount(0L);
        cartRepository.save(cart);
    }

    private Cart getOrCreateCart(String userId) {
        return cartRepository.findByUserId(userId).orElseGet(() -> {
            Cart cart = new Cart();
            cart.setUserId(userId);
            cart.setItems(new ArrayList<>());
            cart.setTotalAmount(0L);
            return cartRepository.save(cart);
        });
    }

    private void recalc(Cart cart) {
        long total = 0L;
        for (Item item : cart.getItems()) {
            total += item.getUnitPriceKobo() * item.getQuantity();
        }
        cart.setTotalAmount(total);
    }

    private String currentUserId() {
        return SecurityUtils.currentUser().getId();
    }

    private CartResponse toResponse(Cart cart) {
        CartResponse r = new CartResponse();
        r.setId(cart.getId());
        r.setUserId(cart.getUserId());
        long total = 0L;
        List<CartItemResponse> items = new ArrayList<>();
        for (Item i : cart.getItems()) {
            CartItemResponse ir = new CartItemResponse();
            ir.setId(i.getId());
            ir.setProductId(i.getProductId());
            ir.setProductName(i.getProductName());
            ir.setQuantity(i.getQuantity());
            ir.setUnitPriceKobo(i.getUnitPriceKobo());
            long line = i.getUnitPriceKobo() * i.getQuantity();
            ir.setLineTotalKobo(line);
            total += line;
            items.add(ir);
        }
        r.setItems(items);
        r.setTotalAmountKobo(total);
        return r;
    }
}
