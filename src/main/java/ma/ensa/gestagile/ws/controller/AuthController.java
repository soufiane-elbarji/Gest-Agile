package ma.ensa.gestagile.ws.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import ma.ensa.gestagile.dao.UserRepository;
import ma.ensa.gestagile.dto.request.LoginRequestDTO;
import ma.ensa.gestagile.dto.request.UserCreateDTO;
import ma.ensa.gestagile.dto.response.AuthResponseDTO;
import ma.ensa.gestagile.dto.response.UserResponseDTO;
import ma.ensa.gestagile.mapper.UserMapper;
import ma.ensa.gestagile.security.JwtService;
import ma.ensa.gestagile.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/v1/auth")
@Tag(name = "Authentication", description = "Inscription et connexion avec JWT")
public class AuthController {

    private final UserService userService;
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthController(
            UserService userService,
            UserRepository userRepository,
            UserMapper userMapper,
            JwtService jwtService,
            AuthenticationManager authenticationManager) {
        this.userService = userService;
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponseDTO> register(@Valid @RequestBody UserCreateDTO dto) {
        UserResponseDTO createdUser = userService.createUser(dto);
        String token = jwtService.generateToken(createdUser.getEmail());

        AuthResponseDTO response = AuthResponseDTO.builder()
                .token(token)
                .tokenType("Bearer")
                .user(createdUser)
                .build();

        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/v1/users/{id}")
                .buildAndExpand(createdUser.getId())
                .toUri();
        return ResponseEntity.created(location).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(@Valid @RequestBody LoginRequestDTO dto) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(dto.getEmail(), dto.getPassword())
        );

        UserResponseDTO user = userRepository.findByEmail(dto.getEmail())
                .map(userMapper::toResponseDTO)
                .orElseThrow(() -> new EntityNotFoundException("Utilisateur introuvable"));

        String token = jwtService.generateToken(user.getEmail());
        AuthResponseDTO response = AuthResponseDTO.builder()
                .token(token)
                .tokenType("Bearer")
                .user(user)
                .build();

        return ResponseEntity.ok(response);
    }
}
