package project.product.spring.security.mapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import project.product.spring.security.dto.request.UserRequest;
import project.product.spring.security.dto.response.UserResponse;
import project.product.spring.security.entity.User;
import java.util.Optional;

@Mapper(componentModel = "spring")
public interface UserMapper {
    
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "password", ignore = true)
    @Mapping(target = "role", ignore = true)
    User toEntity(UserRequest userRequest);

    UserResponse toResponse(User user);

    UserResponse toResponse(Optional<User> user);

}
