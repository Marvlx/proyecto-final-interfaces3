package pe.idat.colegiogenesis.security;

import org.springframework.security.core.Authentication;

public final class AuthorizationUtils {

    private static final String ROLE_PREFIX = "ROLE_";

    private AuthorizationUtils() {
    }

    public static boolean hasRole(Authentication authentication, String role) {
        String authorityName = ROLE_PREFIX + role;
        return authentication.getAuthorities().stream()
            .anyMatch(authority -> authorityName.equals(authority.getAuthority()));
    }
}
