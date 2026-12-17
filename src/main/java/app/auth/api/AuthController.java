package app.auth.api;

import app.auth.application.AuthService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/** Adaptateur REST du module Auth : validation HTTP et traduction en DTO. */
@RestController @RequestMapping("/api/v1/auth")
public class AuthController {
    private final AuthService service; public AuthController(AuthService service){this.service=service;}
    @PostMapping("/register") @ResponseStatus(HttpStatus.CREATED) TokenResponse register(@Valid @RequestBody RegisterRequest r){return service.register(r.email(),r.password());}
    @PostMapping("/login") TokenResponse login(@Valid @RequestBody LoginRequest r){return service.login(r.email(),r.password());}
    public record RegisterRequest(@Email @NotBlank String email,@Size(min=12,max=100) String password){}
    public record LoginRequest(@Email @NotBlank String email,@NotBlank String password){}
    public record TokenResponse(String token,String tokenType){}
}
