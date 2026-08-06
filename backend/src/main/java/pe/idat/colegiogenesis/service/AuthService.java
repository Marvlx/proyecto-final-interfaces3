package pe.idat.colegiogenesis.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;

import pe.idat.colegiogenesis.dto.AuthResponse;
import pe.idat.colegiogenesis.dto.LoginRequest;
import pe.idat.colegiogenesis.exception.AuthenticationFailedException;
import pe.idat.colegiogenesis.model.Usuario;
import pe.idat.colegiogenesis.repository.UsuarioRepository;
import pe.idat.colegiogenesis.security.JwtService;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UsuarioRepository usuarioRepository;
    private final UserService userService;
    private final JwtService jwtService;

    public AuthService(
        AuthenticationManager authenticationManager,
        UsuarioRepository usuarioRepository,
        UserService userService,
        JwtService jwtService
    ) {
        this.authenticationManager = authenticationManager;
        this.usuarioRepository = usuarioRepository;
        this.userService = userService;
        this.jwtService = jwtService;
    }

    public AuthResponse login(LoginRequest request) {
        try {
            authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.dni(), request.password())
            );
        } catch (AuthenticationException exception) {
            throw new AuthenticationFailedException("El DNI o la contrasena no son correctos.");
        }
        Usuario user = usuarioRepository.findByDni(request.dni())
            .orElseThrow(() -> new AuthenticationFailedException("El DNI o la contrasena no son correctos."));
        return new AuthResponse(jwtService.generateToken(user), userService.findByDni(user.getDni()));
    }
}
