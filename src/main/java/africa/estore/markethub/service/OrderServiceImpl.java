package africa.estore.markethub.service;

import africa.estore.markethub.dto.request.PlaceOrderRequest;
import africa.estore.markethub.dto.request.UpdateOrderStatusRequest;
import africa.estore.markethub.dto.response.OrderItemResponse;
import africa.estore.markethub.dto.response.OrderResponse;
import africa.estore.markethub.dto.response.PagedResponse;
import africa.estore.markethub.event.OrderPaidEvent;
import africa.estore.markethub.event.OrderPlacedEvent;
import africa.estore.markethub.exception.BadRequestException;
import africa.estore.markethub.exception.ConflictException;
import africa.estore.markethub.exception.ForbiddenException;
import africa.estore.markethub.exception.ResourceNotFoundException;
import africa.estore.markethub.model.*;
import africa.estore.markethub.repository.*;
import africa.estore.markethub.security.AuthenticatedUser;
import africa.estore.markethub.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;
    private final CartRepository cartRepository;
    private final ApplicationEventPublisher publisher;

    @Override
    @Transactional
    public OrderResponse placeOrder(PlaceOrderRequest request) {
        AuthenticatedUser current = SecurityUtils.currentUser();
        User customer = userRepository.findById(current.getId()).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return toResponse(createOrder(customer, request));
    }

    @Override
    @Transactional
    public OrderResponse checkoutFromCart(String shippingAddress) {
        AuthenticatedUser current = SecurityUtils.currentUser();
        User customer = userRepository.findById(current.getId()).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Cart cart = cartRepository.findByUserId(current.getId()).orElseThrow(() -> new BadRequestException("Cart is empty"));
        if (cart.getItems() == null || cart.getItems().isEmpty()) throw new BadRequestException("Cart is empty");
        PlaceOrderRequest req = new PlaceOrderRequest();
        req.setShippingAddress(shippingAddress);
        req.setItems(cart.getItems().stream().map(i -> {
            africa.estore.markethub.dto.request.OrderItemRequest oi = new africa.estore.markethub.dto.request.OrderItemRequest();
            oi.setProductId(i.getProductId());
            oi.setQuantity(i.getQuantity());
            return oi;
        }).toList());
        Order saved = createOrder(customer, req);
        cart.getItems().clear();
        cart.setTotalAmount(0L);
        cartRepository.save(cart);
        return toResponse(saved);
    }

    private Order createOrder(User customer, PlaceOrderRequest request) {
        Order order = new Order();
        order.setCustomer(customer);
        order.setStatus(OrderStatus.PENDING);
        order.setShippingAddress(request.getShippingAddress());
        long total = 0L;
        List<OrderItem> items = new ArrayList<>();
        for (var itemReq : request.getItems()) {
            Product product = productRepository.findById(itemReq.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + itemReq.getProductId()));
            if (product.getStockQty() < itemReq.getQuantity()) {
                throw new BadRequestException("Insufficient stock for product " + product.getId());
            }
            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setProduct(product);
            item.setQuantity(itemReq.getQuantity());
            item.setUnitPriceKobo(product.getPriceKobo());
            items.add(item);
            total += product.getPriceKobo() * itemReq.getQuantity();
        }
        order.setItems(items);
        order.setTotalKobo(total);
        Order saved = orderRepository.save(order);
        publisher.publishEvent(new OrderPlacedEvent(saved.getId(), customer.getId(), saved.getTotalKobo()));
        return saved;
    }

    @Override
    @Transactional
    public OrderResponse pay(String orderId) {
        AuthenticatedUser current = SecurityUtils.currentUser();
        Order order = orderRepository.findDetailedByIdForUpdate(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        if (!order.getCustomer().getId().equals(current.getId())) throw new ForbiddenException("Access denied");
        if (order.getStatus() != OrderStatus.PENDING) throw new ConflictException("Order is not payable");

        Wallet wallet = walletRepository.findByUserIdForUpdate(current.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Wallet not found"));
        if (wallet.getBalanceKobo() < order.getTotalKobo()) {
            throw new BadRequestException("Insufficient wallet balance");
        }
        for (OrderItem item : order.getItems()) {
            Product product = productRepository.findByIdForUpdate(item.getProduct().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
            if (product.getStockQty() < item.getQuantity()) {
                throw new BadRequestException("Insufficient stock for product " + product.getId());
            }
            product.setStockQty(product.getStockQty() - item.getQuantity());
            productRepository.save(product);
        }
        wallet.setBalanceKobo(wallet.getBalanceKobo() - order.getTotalKobo());
        walletRepository.save(wallet);

        Transaction tx = new Transaction();
        tx.setWallet(wallet);
        tx.setType(TransactionType.DEBIT);
        tx.setAmountKobo(order.getTotalKobo());
        tx.setStatus(TransactionStatus.COMPLETED);
        tx.setOrderId(order.getId());
        transactionRepository.save(tx);

        order.setStatus(OrderStatus.PAID);
        order.setPaymentReference(tx.getReference());
        Order saved = orderRepository.save(order);
        publisher.publishEvent(new OrderPaidEvent(saved.getId(), current.getId(), saved.getTotalKobo()));
        return toResponse(saved);
    }

    @Override
    @Transactional
    public OrderResponse updateStatus(String orderId, UpdateOrderStatusRequest request) {
        AuthenticatedUser current = SecurityUtils.currentUser();
        Order order = orderRepository.findDetailedByIdForUpdate(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        OrderStatus target = request.getStatus();
        if (target == null) throw new BadRequestException("Status is required");

        boolean admin = current.getRoles().contains(Role.ADMIN);
        boolean vendorOwner = order.getItems().stream().anyMatch(i -> i.getProduct().getVendor().getId().equals(current.getId()));
        boolean customerOwner = order.getCustomer().getId().equals(current.getId());

        if (target == OrderStatus.CANCELLED) {
            if (!(admin || customerOwner)) throw new ForbiddenException("Access denied");
        } else if (target == OrderStatus.SHIPPED || target == OrderStatus.DELIVERED) {
            if (!(admin || vendorOwner)) throw new ForbiddenException("Access denied");
        } else {
            throw new ConflictException("Unsupported status transition");
        }

        if (!isAllowed(order.getStatus(), target)) {
            throw new ConflictException("Invalid status transition");
        }

        if (target == OrderStatus.CANCELLED && order.getStatus() == OrderStatus.PAID) {
            Wallet wallet = walletRepository.findByUserIdForUpdate(order.getCustomer().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Wallet not found"));
            wallet.setBalanceKobo(wallet.getBalanceKobo() + order.getTotalKobo());
            walletRepository.save(wallet);
            Transaction tx = new Transaction();
            tx.setWallet(wallet);
            tx.setType(TransactionType.CREDIT);
            tx.setAmountKobo(order.getTotalKobo());
            tx.setStatus(TransactionStatus.COMPLETED);
            tx.setOrderId(order.getId());
            transactionRepository.save(tx);
            for (OrderItem item : order.getItems()) {
                Product product = productRepository.findByIdForUpdate(item.getProduct().getId())
                        .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
                product.setStockQty(product.getStockQty() + item.getQuantity());
                productRepository.save(product);
            }
        }

        order.setStatus(target);
        return toResponse(orderRepository.save(order));
    }

    @Override
    public OrderResponse getOrder(String orderId) {
        AuthenticatedUser current = SecurityUtils.currentUser();
        Order order = orderRepository.findDetailedById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        boolean admin = current.getRoles().contains(Role.ADMIN);
        boolean customerOwner = order.getCustomer().getId().equals(current.getId());
        boolean vendorOwner = order.getItems().stream().anyMatch(i -> i.getProduct().getVendor().getId().equals(current.getId()));
        if (!(admin || customerOwner || vendorOwner)) throw new ForbiddenException("Access denied");
        return toResponse(order);
    }

    @Override
    public PagedResponse<OrderResponse> myOrders(int page, int size) {
        AuthenticatedUser current = SecurityUtils.currentUser();
        if (page < 0) page = 0;
        if (size < 1 || size > 100) size = 20;
        PageRequest pr = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Order> result;
        if (current.getRoles().contains(Role.ADMIN)) {
            result = orderRepository.findAllByOrderByCreatedAtDesc(pr);
        } else if (current.getRoles().contains(Role.VENDOR)) {
            result = orderRepository.findByVendorId(current.getId(), pr);
        } else {
            result = orderRepository.findByCustomerId(current.getId(), pr);
        }
        return new PagedResponse<>(result.getContent().stream().map(this::toResponse).toList(),
                result.getNumber(), result.getSize(), result.getTotalElements(), result.getTotalPages());
    }

    private boolean isAllowed(OrderStatus from, OrderStatus to) {
        return (from == OrderStatus.PENDING && (to == OrderStatus.PAID || to == OrderStatus.CANCELLED))
                || (from == OrderStatus.PAID && (to == OrderStatus.SHIPPED || to == OrderStatus.CANCELLED))
                || (from == OrderStatus.SHIPPED && to == OrderStatus.DELIVERED);
    }

    private OrderResponse toResponse(Order order) {
        OrderResponse r = new OrderResponse();
        r.setId(order.getId());
        r.setCustomerId(order.getCustomer().getId());
        r.setStatus(order.getStatus());
        r.setTotalKobo(order.getTotalKobo());
        r.setShippingAddress(order.getShippingAddress());
        r.setPaymentReference(order.getPaymentReference());
        r.setCreatedAt(order.getCreatedAt());
        r.setItems(order.getItems().stream().map(i -> {
            OrderItemResponse ir = new OrderItemResponse();
            ir.setId(i.getId());
            ir.setProductId(i.getProduct().getId());
            ir.setProductName(i.getProduct().getName());
            ir.setQuantity(i.getQuantity());
            ir.setUnitPriceKobo(i.getUnitPriceKobo());
            return ir;
        }).toList());
        return r;
    }
}
