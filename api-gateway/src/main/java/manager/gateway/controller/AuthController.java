package manager.gateway.controller;

import java.time.Instant;
import java.util.Date;
import java.util.List;
import manager.gateway.security.JwtService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final JwtService jwtService;

    public AuthController(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @PostMapping("/token")
    public ResponseEntity<TokenResponse> issueToken(@RequestParam(defaultValue = "demo-user") String subject,
            @RequestParam(defaultValue = "ROLE_USER") List<String> roles) {
        String token = jwtService.generateToken(subject, roles);
        return ResponseEntity.ok(new TokenResponse(token, "Bearer", Date.from(Instant.now().plusSeconds(3600))));
    }

    public record TokenResponse(String accessToken, String tokenType, Date expiresAt) {
    }
}
