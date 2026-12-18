package africa.estore.markethub.service;

import africa.estore.markethub.dto.request.LoginRequest;
import africa.estore.markethub.dto.request.RefreshTokenRequest;
import africa.estore.markethub.dto.request.RegisterRequest;
import africa.estore.markethub.dto.response.AuthResponse;
import africa.estore.markethub.dto.response.UserResponse;
import africa.estore.markethub.exception.ConflictException;
import africa.estore.markethub.exception.UnauthorizedException;
import africa.estore.markethub.model.RefreshToken;
import africa.estore.markethub.model.Role;
import africa.estore.markethub.model.User;
import africa.estore.markethub.model.Wallet;
import africa.estore.markethub.repository.RefreshTokenRepository;
import africa.estore.markethub.repository.UserRepository;
import africa.estore.markethub.repository.WalletRepository;
import africa.estore.markethub.security.AuthenticatedUser;
import africa.estore.markethub.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final UserRepository userRepository;
    private final WalletRepository walletRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final ModelMapper modelMapper;
    private final SecureRandom secureRandom = new SecureRandom();

    @Value("${app.jwt.refresh-ttl-seconds:604800}")
    private long refreshTtlSeconds;

    @Override
    @Transactional
    public UserResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ConflictException("Email already exists");
        }
        User user = new User();
        user.setEmail(request.getEmail().toLowerCase().trim());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setDisplayName(request.getDisplayName());
        user.setRoles(Set.of(Role.valueOf(request.getRole().name())));
        user.setActive(true);
        User saved = userRepository.save(user);

        Wallet wallet = new Wallet();
        wallet.setUser(saved);
        wallet.setBalanceKobo(0L);
        walletRepository.save(wallet);
        saved.setWallet(wallet);
        return modelMapper.map(saved, UserResponse.class);
    }

    @Override
    @Transactional
    public AuthResponse login(LoginRequest request) {
        try {
            Authentication auth = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail().toLowerCase().trim(), request.getPassword()));
            AuthenticatedUser principal = (AuthenticatedUser) auth.getPrincipal();
            User user = userRepository.findById(principal.getId()).orElseThrow(() -> new UnauthorizedException("Invalid credentials"));
            if (!user.isActive()) throw new UnauthorizedException("Invalid credentials");
            return issueTokens(user);
        } catch (BadCredentialsException e) {
            throw new UnauthorizedException("Invalid credentials");
        }
    }

    @Override
    @Transactional
    public AuthResponse refresh(RefreshTokenRequest request) {
        String hash = hash(request.getRefreshToken());
        RefreshToken token = refreshTokenRepository.findByTokenHash(hash)
                .orElseThrow(() -> new UnauthorizedException("Invalid refresh token"));
        if (token.isRevoked() || token.getExpiresAt().isBefore(Instant.now()) || !token.getUser().isActive()) {
            throw new UnauthorizedException("Invalid refresh token");
        }
        token.setRevoked(true);
        refreshTokenRepository.save(token);
        return issueTokens(token.getUser());
    }

    @Override
    @Transactional
    public void logout(RefreshTokenRequest request) {
        String hash = hash(request.getRefreshToken());
        refreshTokenRepository.findByTokenHash(hash).ifPresent(token -> {
            token.setRevoked(true);
            refreshTokenRepository.save(token);
        });
    }

    private AuthResponse issueTokens(User user) {
        AuthenticatedUser details = new AuthenticatedUser(user.getId(), user.getEmail(), user.getPassword(), user.isActive(), user.getRoles());
        String access = jwtService.generateAccessToken(details, user.getId());
        String rawRefresh = generateRefreshToken();
        RefreshToken rt = new RefreshToken();
        rt.setUser(user);
        rt.setTokenHash(hash(rawRefresh));
        rt.setExpiresAt(Instant.now().plusSeconds(refreshTtlSeconds));
        rt.setRevoked(false);
        refreshTokenRepository.save(rt);
        return new AuthResponse(access, rawRefresh, "Bearer");
    }

    private String generateRefreshToken() {
        byte[] bytes = new byte[64];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String hash(String raw) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(raw.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException("Unable to hash token", e);
        }
    }
}
