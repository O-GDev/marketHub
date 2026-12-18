package africa.estore.markethub.controller;

import africa.estore.markethub.dto.response.OrderResponse;
import africa.estore.markethub.dto.response.PagedResponse;
import africa.estore.markethub.dto.response.UserResponse;
import africa.estore.markethub.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
public class AdminController {
    private final AdminService adminService;

    @GetMapping("/users")
    public PagedResponse<UserResponse> users(@RequestParam(defaultValue = "0") int page,
                                             @RequestParam(defaultValue = "20") int size) {
        return adminService.listUsers(page, size);
    }

    @PatchMapping("/users/{id}/deactivate")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivate(@PathVariable String id) {
        adminService.deactivateUser(id);
    }

    @GetMapping("/orders")
    public PagedResponse<OrderResponse> orders(@RequestParam(defaultValue = "0") int page,
                                               @RequestParam(defaultValue = "20") int size) {
        return adminService.listOrders(page, size);
    }
}
