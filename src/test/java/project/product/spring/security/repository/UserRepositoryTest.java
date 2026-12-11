package project.product.spring.security.repository;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.AutoConfigureDataJpa;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Configuration;
import org.springframework.test.context.ActiveProfiles;
import project.product.spring.security.entity.User;
import project.product.spring.security.enums.UserRole;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureDataJpa
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles(profiles = "test")
class UserRepositoryTest {

    @Autowired
    private    UserRepository userRepository;

    @Autowired
    private TestEntityManager em;

    @Test
    void shouldFindByLogin(){

        em.persist(new User(null,"chambule@gmail.com", "12345", UserRole.USER));
        em.persist(new User(null,"belga@gmail.com", "123456789", UserRole.ADMIN));

        Optional<User> users = userRepository.findByLogin("chambule@gmail.com");

        assertEquals("chambule@gmail.com", users.get().getLogin());

    }

}