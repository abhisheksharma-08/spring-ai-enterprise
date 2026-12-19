package spring_ai_enterprise.Controller;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import spring_ai_enterprise.DTO.AuthResponse;
import spring_ai_enterprise.DTO.LoginRequest;
import spring_ai_enterprise.Services.Authorization.AuthService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request) {

        String token = authService.login(
                request.username(),
                request.password()
        );

        return ResponseEntity.ok(
                new AuthResponse(
                        token,
                        "Bearer",
                        18000
                )
        );
    }
}