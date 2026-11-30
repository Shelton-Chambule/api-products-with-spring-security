package project.product.spring.security.exception;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import java.time.Instant;

@ControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(LoginNotFound.class)
    public ResponseEntity<StandardError>  loginNotFound(LoginNotFound loginNotFound, HttpServletRequest request){
        log.warn("Login not found on {}: {}", request.getRequestURI(), loginNotFound.getMessage());
        StandardError standardError = new StandardError();
        standardError.setError("unauthorized");
        standardError.setMessage(loginNotFound.getMessage());
        standardError.setStatus(HttpStatus.UNAUTHORIZED.value());
        standardError.setTimeStamp(Instant.now());
        standardError.setPath(request.getRequestURI());
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(standardError);
    }

    @ExceptionHandler(ResourceNotFound.class)
    public ResponseEntity<StandardError>  resourceNotFound(ResourceNotFound resourceNotFound, HttpServletRequest request){
        log.warn("Resource not found on {}: {}", request.getRequestURI(), resourceNotFound.getMessage());
        StandardError standardError = new StandardError();
        standardError.setError("resource not found");
        standardError.setMessage(resourceNotFound.getMessage());
        standardError.setStatus(HttpStatus.NOT_FOUND.value());
        standardError.setTimeStamp(Instant.now());
        standardError.setPath(request.getRequestURI());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(standardError);
    }

    @ExceptionHandler(LoginAlreadyExistsException.class)
    public ResponseEntity<StandardError>  verifyLogin(LoginAlreadyExistsException verifyLoginException, HttpServletRequest request){
        log.warn("Login conflict on {}: {}", request.getRequestURI(), verifyLoginException.getMessage());
        StandardError standardError = new StandardError();
        standardError.setError("conflict");
        standardError.setMessage(verifyLoginException.getMessage());
        standardError.setStatus(HttpStatus.CONFLICT.value());
        standardError.setTimeStamp(Instant.now());
        standardError.setPath(request.getRequestURI());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(standardError);
    }

}