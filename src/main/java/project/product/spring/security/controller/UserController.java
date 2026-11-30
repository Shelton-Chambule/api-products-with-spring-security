package project.product.spring.security.controller;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.*;
import project.product.spring.security.dto.response.TokenResponse;
import project.product.spring.security.dto.request.UserRequest;
import project.product.spring.security.dto.response.UserResponse;
import project.product.spring.security.entity.User;
import project.product.spring.security.services.TokenService;
import project.product.spring.security.services.UserService;

@RestController
@RequestMapping("/users")
@Slf4j
@RequiredArgsConstructor
public class UserController {

    private final UserService userServices;
    private final AuthenticationManager authenticationManager;
    private final TokenService tokenService;

    @PostMapping("/createUser")
    public ResponseEntity<UserResponse> createUser(@RequestBody @Valid UserRequest userRequest){
        log.info("POST /users/createUser - login '{}'", userRequest.getLogin());
        return  ResponseEntity.status(HttpStatus.CREATED).body(userServices.createUser( userRequest));
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@RequestBody @Valid UserRequest userRequest){

        log.info("POST /users/login - attempt for login '{}'", userRequest.getLogin());

        var  username = new UsernamePasswordAuthenticationToken(userRequest.getLogin(), userRequest.getPassword());
        var authentication = authenticationManager.authenticate(username);

        var token = tokenService.generateToken((User) authentication.getPrincipal());
        log.info("User '{}' authenticated successfully", userRequest.getLogin());
        return ResponseEntity.status(HttpStatus.OK).body(new TokenResponse(token));
    }

    @GetMapping("/findAll")
    public ResponseEntity<Page<UserResponse>> getAllUser(Pageable pageable) {
        log.debug("GET /users/findAll - page {}", pageable.getPageNumber());
        return ResponseEntity.status(HttpStatus.OK).body(userServices.findAll(pageable));
    }

    @PutMapping("/{userId}")
    public ResponseEntity<UserResponse> updateUser(@PathVariable Long userId, @RequestBody @Valid UserRequest userRequest) {
        log.info("PUT /users/{}", userId);
        return ResponseEntity.status(HttpStatus.OK).body(userServices.update(userId, userRequest));
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long userId){
        log.info("DELETE /users/{}", userId);
        userServices.deleteUser(userId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{userId}")
    public  ResponseEntity<UserResponse> getOneUser(@PathVariable Long userId){
        log.debug("GET /users/{}", userId);
        return ResponseEntity.status(HttpStatus.OK).body(userServices.findById(userId));
    }

}