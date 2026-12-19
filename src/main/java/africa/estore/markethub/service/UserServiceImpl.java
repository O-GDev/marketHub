package africa.estore.markethub.service;

import africa.estore.markethub.dto.request.ChangePasswordRequest;
import africa.estore.markethub.dto.request.UpdateProfileRequest;
import africa.estore.markethub.dto.response.UserResponse;
import africa.estore.markethub.exception.BadRequestException;
import africa.estore.markethub.exception.ResourceNotFoundException;
import africa.estore.markethub.model.User;
import africa.estore.markethub.repository.UserRepository;
import africa.estore.markethub.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final ModelMapper modelMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public User getUser(String userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    @Override
    public User getUserBy(String username) {
        return userRepository.findByEmail(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    @Override
    public UserResponse getCurrentUser() {
        User user = getUser(SecurityUtils.currentUser().getId());
        return modelMapper.map(user, UserResponse.class);
    }

    @Override
    @Transactional
    public UserResponse updateProfile(UpdateProfileRequest request) {
        User user = getUser(SecurityUtils.currentUser().getId());
        user.setDisplayName(request.getDisplayName().trim());
        return modelMapper.map(userRepository.save(user), UserResponse.class);
    }

    @Override
    @Transactional
    public void changePassword(ChangePasswordRequest request) {
        User user = getUser(SecurityUtils.currentUser().getId());
        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new BadRequestException("Current password is incorrect");
        }
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }
}
