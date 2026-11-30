package project.product.spring.security.dto.response;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import project.product.spring.security.entity.User;
import project.product.spring.security.entity.UserRole;

@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class UserResponse {

    private Long id;
    private String login;
    private UserRole role;

    public UserResponse(User user) {
        this.id = user.getId();
        this.login = user.getLogin();
        this.role = user.getRole();
    }
}
