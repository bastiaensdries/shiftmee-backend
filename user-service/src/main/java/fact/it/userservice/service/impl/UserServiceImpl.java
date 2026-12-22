package fact.it.userservice.service.impl;

import fact.it.userservice.dto.UserRequest;
import fact.it.userservice.dto.UserResponse;
import fact.it.userservice.mapper.UserMapper;
import fact.it.userservice.model.Role;
import fact.it.userservice.model.User;
import fact.it.userservice.repository.UserRepository;
import fact.it.userservice.service.UserService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Override
    public UserResponse getMe(String userEmail) {
        return userMapper.toResponse(findUser(userEmail));
    }

    @Override
    public UserResponse createUser(String userEmail, UserRequest request) {
        if (userRepository.existsByEmail(userEmail)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "User already exists");
        }
        User user = userMapper.toEntity(userEmail, request);
        user.setRole(Role.VOLUNTEER);
        return userMapper.toResponse(userRepository.save(user));
    }

    @Override
    public UserResponse updateMe(String userEmail, UserRequest request) {
        User user = findUser(userEmail);
        userMapper.updateEntity(user, request);
        return userMapper.toResponse(userRepository.save(user));
    }

    @Override
    public List<UserResponse> getUsers(List<String> emails) {
        return userRepository.findByEmailIn(emails).stream().map(userMapper::toResponse).toList();
    }

    private User findUser(String userEmail) {
        return userRepository
                .findByEmail(userEmail)
                .orElseThrow(
                        () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
    }
}
