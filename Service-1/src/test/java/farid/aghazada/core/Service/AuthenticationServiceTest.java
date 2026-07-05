package farid.aghazada.core.Service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import jakarta.servlet.http.HttpServletRequest;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.mock;
import static org.mockito.ArgumentMatchers.any;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import farid.aghazada.core.DTO.AuthenticationResponseDto;
import farid.aghazada.core.Entity.User;
import farid.aghazada.core.Exception.UserLockedException;
import farid.aghazada.common.Security.JwtService;
import farid.aghazada.core.Security.UserPrincipal;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtService jwtService;

    @Mock
    private BruteForceProtectionService bruteForceProtectionService;

    @Mock
    private TokenCacheService tokenCacheService;

    @Mock
    private CustomUserDetailsService userDetailsService;

    @Mock
    private farid.aghazada.core.Repository.UserRepository userRepository;

    @Mock
    private HttpServletRequest request;

    @InjectMocks
    private AuthenticationService authenticationService;

    @BeforeEach
    void setUp() {
        authenticationService.setAuthenticationManager(authenticationManager);
    }

    private Authentication createMockAuthentication() {
        User user = new User();
        user.setUsername("Jane.Doe");
        user.setFirstName("Jane");
        user.setLastName("Doe");
        user.setPassword("password");
        user.setActive(true);
        user.setRole("ROLE_TRAINER");
        user.setTokenVersion(0);
        UserPrincipal principal = new UserPrincipal(user);
        Authentication auth = mock(Authentication.class);
        when(auth.getPrincipal()).thenReturn(principal);
        return auth;
    }

    @Test
    void authenticateUserReturnsTokenWhenCredentialsAreValid() {
        Authentication auth = createMockAuthentication();
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
            .thenReturn(auth);
        when(jwtService.generateToken("Jane.Doe", 0)).thenReturn("mocked.jwt.token");

        AuthenticationResponseDto result = authenticationService.authenticateUser("Jane.Doe", "password");

        assertThat(result.token()).isEqualTo("mocked.jwt.token");
    }

    @Test
    void authenticateUserThrowsWhenCredentialsAreInvalid() {
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
            .thenThrow(new BadCredentialsException("Bad credentials"));

        assertThatThrownBy(() -> authenticationService.authenticateUser("Jane.Doe", "wrongpassword"))
            .isInstanceOf(BadCredentialsException.class);
    }

    @Test
    void authenticateUserCallsAuthenticationManagerWithCorrectCredentials() {
        Authentication auth = createMockAuthentication();
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
            .thenReturn(auth);
        when(jwtService.generateToken("Jane.Doe", 0)).thenReturn("mocked.jwt.token");

        authenticationService.authenticateUser("Jane.Doe", "password");

        verify(authenticationManager).authenticate(
            new UsernamePasswordAuthenticationToken("Jane.Doe", "password")
        );
    }

    @Test
    void authenticateUserThrowsWhenUserIsBlocked() {
        when(bruteForceProtectionService.isBlocked("Jane.Doe")).thenReturn(true);

        assertThatThrownBy(() -> authenticationService.authenticateUser("Jane.Doe", "password"))
            .isInstanceOf(UserLockedException.class);

        verifyNoInteractions(authenticationManager);
    }

    @Test
    void authenticateUserCallsLoginFailedOnBadCredentials() {
        when(bruteForceProtectionService.isBlocked("Jane.Doe")).thenReturn(false);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
            .thenThrow(new BadCredentialsException("Bad credentials"));

        assertThatThrownBy(() -> authenticationService.authenticateUser("Jane.Doe", "wrongpassword"))
            .isInstanceOf(BadCredentialsException.class);

        verify(bruteForceProtectionService).loginFailed("Jane.Doe");
    }

    @Test
    void authenticateUserCallsLoginSucceededOnSuccess() {
        Authentication auth = createMockAuthentication();
        when(bruteForceProtectionService.isBlocked("Jane.Doe")).thenReturn(false);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
            .thenReturn(auth);
        when(jwtService.generateToken("Jane.Doe", 0)).thenReturn("mocked.jwt.token");

        authenticationService.authenticateUser("Jane.Doe", "password");

        verify(bruteForceProtectionService).loginSucceeded("Jane.Doe");
    }

    // ─── logoutUser ───────────────────────────────────────────────────────────────

    @Test
    void logoutUserRemovesTokenAndIncrementsVersion() {
        when(request.getHeader("Authorization")).thenReturn("Bearer mocked.jwt.token");
        when(jwtService.extractUsername("mocked.jwt.token")).thenReturn("Jane.Doe");

        authenticationService.logoutUser(request);

        verify(tokenCacheService).removeToken("mocked.jwt.token");
        verify(userDetailsService).evictUserDetailsCache("Jane.Doe");
        verify(userRepository).incrementTokenVersion("Jane.Doe");
    }

    @Test
    void logoutUserThrowsWhenNoAuthorizationHeader() {
        when(request.getHeader("Authorization")).thenReturn(null);

        assertThatThrownBy(() -> authenticationService.logoutUser(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Authorization header");
    }

    @Test
    void logoutUserThrowsWhenHeaderDoesNotStartWithBearer() {
        when(request.getHeader("Authorization")).thenReturn("Basic some-token");

        assertThatThrownBy(() -> authenticationService.logoutUser(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Bearer");
    }

}
