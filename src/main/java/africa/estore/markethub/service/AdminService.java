package africa.estore.markethub.service;

import africa.estore.markethub.dto.response.OrderResponse;
import africa.estore.markethub.dto.response.PagedResponse;
import africa.estore.markethub.dto.response.UserResponse;

public interface AdminService {
    PagedResponse<UserResponse> listUsers(int page, int size);
    void deactivateUser(String userId);
    PagedResponse<OrderResponse> listOrders(int page, int size);
}
