package africa.estore.markethub.service;

import africa.estore.markethub.dto.response.OrderItemResponse;
import africa.estore.markethub.dto.response.OrderResponse;
import africa.estore.markethub.dto.response.PagedResponse;
import africa.estore.markethub.dto.response.UserResponse;
import africa.estore.markethub.exception.ResourceNotFoundException;
import africa.estore.markethub.model.Order;
import africa.estore.markethub.model.User;
import africa.estore.markethub.repository.OrderRepository;
import africa.estore.markethub.repository.RefreshTokenRepository;
import africa.estore.markethub.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final ModelMapper modelMapper;

    @Override
    public PagedResponse<UserResponse> listUsers(int page, int size) {
        Page<User> result = userRepository.findAll(PageRequest.of(Math.max(page,0), Math.min(Math.max(size,1),100), Sort.by("createdAt").descending()));
        return new PagedResponse<>(result.getContent().stream().map(u -> modelMapper.map(u, UserResponse.class)).toList(),
                result.getNumber(), result.getSize(), result.getTotalElements(), result.getTotalPages());
    }

    @Override
    @Transactional
    public void deactivateUser(String userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.setActive(false);
        userRepository.save(user);
        refreshTokenRepository.deleteAllByUser(user);
    }

    @Override
    public PagedResponse<OrderResponse> listOrders(int page, int size) {
        Page<Order> result = orderRepository.findAllByOrderByCreatedAtDesc(PageRequest.of(Math.max(page,0), Math.min(Math.max(size,1),100), Sort.by("createdAt").descending()));
        return new PagedResponse<>(result.getContent().stream().map(this::toResponse).toList(),
                result.getNumber(), result.getSize(), result.getTotalElements(), result.getTotalPages());
    }

    private OrderResponse toResponse(Order order) {
        OrderResponse r = new OrderResponse();
        r.setId(order.getId());
        r.setCustomerId(order.getCustomer().getId());
        r.setStatus(order.getStatus());
        r.setTotalKobo(order.getTotalKobo());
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
