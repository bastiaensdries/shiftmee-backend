package fact.it.userservice.mapper;

import fact.it.userservice.dto.UserRequest;
import fact.it.userservice.dto.UserResponse;
import fact.it.userservice.model.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public User toEntity(String userEmail, UserRequest request) {
        return User.builder()
                .email(userEmail)
                .name(request.getName())
                .phone(request.getPhone())
                .imageUrl(request.getImageUrl())
                .build();
    }

    public void updateEntity(User user, UserRequest request) {
        user.setName(request.getName());
        user.setPhone(request.getPhone());
        user.setImageUrl(request.getImageUrl());
    }

    public UserResponse toResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .name(user.getName())
                .phone(user.getPhone())
                .imageUrl(user.getImageUrl())
                .role(user.getRole())
                .build();
    }
}
