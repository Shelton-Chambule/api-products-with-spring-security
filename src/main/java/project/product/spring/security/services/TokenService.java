package project.product.spring.security.services;
import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTCreationException;
import com.auth0.jwt.exceptions.JWTVerificationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import project.product.spring.security.entity.User;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Service
@Slf4j
public class TokenService {

    @Value("${api.product.security}")
    private String secret;

    public String generateToken(User user) {
        try {
            log.info("Generating authentication token for user '{}'", user.getLogin());
            Algorithm algorithm = Algorithm.HMAC256(secret);
            String token = JWT.create()
                    .withIssuer("product.spring.security")
                    .withSubject(user.getLogin())
                    .withExpiresAt(expireTokenDate())
                    .sign(algorithm);
            return token;
        } catch (JWTCreationException exception) {
            log.error("Error while generating token for user '{}'", user.getLogin(), exception);
            throw new RuntimeException("Error while generate token" + exception);
        }
    }

    private  Instant expireTokenDate(){
        return LocalDateTime.now().plusHours(2).toInstant(ZoneOffset.of("-03:00"));
    }

    public String validateToken(String token){
        try{
            log.debug("Validating authentication token");
            Algorithm algorithm = Algorithm.HMAC256(secret);
            return JWT.require(algorithm)
                    .withIssuer("product.spring.security")
                    .build()
                    .verify(token)
                    .getSubject();
        }catch (JWTVerificationException exception){
            log.warn("Token validation failed: {}", exception.getMessage());
            return "";
        }
    }
}