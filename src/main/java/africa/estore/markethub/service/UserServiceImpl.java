package africa.estore.markethub.service;

import africa.estore.markethub.dto.response.UserResponse;
import africa.estore.markethub.exception.ResourceNotFoundException;
import africa.estore.markethub.model.User;
import africa.estore.markethub.repository.UserRepository;
import africa.estore.markethub.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final ModelMapper modelMapper;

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
}
