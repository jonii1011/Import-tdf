package Gestor.import_tdf.controller;

import Gestor.import_tdf.dto.LoginRequest;
import Gestor.import_tdf.dto.LoginResponse;
import Gestor.import_tdf.service.AuthTokenService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Value("${app.auth.username}")
    private String configuredUsername;

    @Value("${app.auth.password}")
    private String configuredPassword;

    @Autowired
    private AuthTokenService authTokenService;

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        boolean credencialesValidas =
                configuredUsername.equals(request.getUsername()) &&
                configuredPassword.equals(request.getPassword());

        if (!credencialesValidas) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        return ResponseEntity.ok(
                new LoginResponse(
                        authTokenService.crearToken(request.getUsername()),
                        request.getUsername()
                )
        );
    }
}
