package fact.it.userservice.service;

import fact.it.userservice.dto.UserRequest;
import fact.it.userservice.dto.UserResponse;
import java.util.List;

public interface UserService {

    UserResponse getMe(String userEmail);

    UserResponse createUser(String userEmail, UserRequest request);

    UserResponse updateMe(String userEmail, UserRequest request);

    List<UserResponse> getUsers(List<String> emails);
}
