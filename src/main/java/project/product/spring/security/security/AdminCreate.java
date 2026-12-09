package project.product.spring.security.security;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import project.product.spring.security.dto.request.UserRequest;
import project.product.spring.security.entity.User;
import project.product.spring.security.entity.UserRole;
import project.product.spring.security.repository.UserRepository;

@Configuration
@RequiredArgsConstructor
public class AdminCreate implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {

        if (!userRepository.existsByLogin("chambule@gmail.com")) {
            User admin = new User();
            admin.setLogin("chambule@gmail.com");
            admin.setPassword(passwordEncoder.encode("Chambule12345678"));
            admin.setRole(UserRole.ADMIN);
            userRepository.save(admin);
        }

    }
}
