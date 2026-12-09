package project.product.spring.security.dto.request;

import jakarta.validation.constraints.NotBlank;
import project.product.spring.security.entity.User;
import project.product.spring.security.entity.UserRole;

public record UserRequest(
        @NotBlank(message = "Required filed") String login,
        @NotBlank(message = "Required filed") String password,
        UserRole role
) {
    public UserRequest(User user) {
        this(user.getLogin(), user.getPassword(), user.getRole());
    }
}