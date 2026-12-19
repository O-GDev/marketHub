package africa.estore.markethub.service;

import africa.estore.markethub.dto.request.ChangePasswordRequest;
import africa.estore.markethub.dto.request.UpdateProfileRequest;
import africa.estore.markethub.dto.response.UserResponse;
import africa.estore.markethub.model.User;

public interface UserService {
    User getUser(String userId);
    User getUserBy(String username);
    UserResponse getCurrentUser();
    UserResponse updateProfile(UpdateProfileRequest request);
    void changePassword(ChangePasswordRequest request);
}
