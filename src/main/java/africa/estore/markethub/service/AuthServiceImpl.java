package africa.estore.markethub.service;

import africa.estore.markethub.dto.request.*;
import africa.estore.markethub.dto.response.AuthResponse;
import africa.estore.markethub.dto.response.MessageResponse;
import africa.estore.markethub.dto.response.UserResponse;
import africa.estore.markethub.exception.ConflictException;
import africa.estore.markethub.exception.UnauthorizedException;
import africa.estore.markethub.model.*;
import africa.estore.markethub.repository.*;
import africa.estore.markethub.security.AuthenticatedUser;
import africa.estore.markethub.security.JwtService;
import africa.estore.markethub.security.SecurityUtils;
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
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final EmailVerificationTokenRepository emailVerificationTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final MailService mailService;
    private final ModelMapper modelMapper;
    private final SecureRandom secureRandom = new SecureRandom();

    @Value("${app.jwt.refresh-ttl-seconds:604800}")
    private long refreshTtlSeconds;

    @Value("${app.mail.expose-token:false}")
    private boolean exposeToken;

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
        user.setEmailVerified(false);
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

    @Override
    @Transactional
    public void logoutAll() {
        User user = userRepository.findById(SecurityUtils.currentUser().getId())
                .orElseThrow(() -> new UnauthorizedException("Invalid credentials"));
        for (RefreshToken token : refreshTokenRepository.findAllByUserAndRevokedFalse(user)) {
            token.setRevoked(true);
            refreshTokenRepository.save(token);
        }
    }

    @Override
    @Transactional
    public MessageResponse forgotPassword(ForgotPasswordRequest request) {
        final String[] rawHolder = new String[1];
        userRepository.findByEmail(request.getEmail().toLowerCase().trim()).ifPresent(user -> {
            String raw = generateRawToken();
            PasswordResetToken t = new PasswordResetToken();
            t.setUser(user);
            t.setTokenHash(hash(raw));
            t.setExpiresAt(Instant.now().plusSeconds(3600));
            t.setUsed(false);
            passwordResetTokenRepository.save(t);
            rawHolder[0] = raw;
            mailService.sendPasswordResetEmail(user.getEmail(), raw);
        });
        return new MessageResponse("If the email exists, a reset link was sent", exposeToken ? rawHolder[0] : null);
    }

    @Override
    @Transactional
    public MessageResponse resetPassword(ResetPasswordRequest request) {
        PasswordResetToken token = passwordResetTokenRepository.findByTokenHash(hash(request.getToken()))
                .orElseThrow(() -> new UnauthorizedException("Invalid reset token"));
        if (token.isUsed() || token.getExpiresAt().isBefore(Instant.now())) {
            throw new UnauthorizedException("Invalid reset token");
        }
        User user = token.getUser();
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
        token.setUsed(true);
        passwordResetTokenRepository.save(token);
        return new MessageResponse("Password reset successful");
    }

    @Override
    @Transactional
    public MessageResponse verifyEmail(VerifyEmailRequest request) {
        EmailVerificationToken token = emailVerificationTokenRepository.findByTokenHash(hash(request.getToken()))
                .orElseThrow(() -> new UnauthorizedException("Invalid verification token"));
        if (token.isUsed() || token.getExpiresAt().isBefore(Instant.now())) {
            throw new UnauthorizedException("Invalid verification token");
        }
        User user = token.getUser();
        user.setEmailVerified(true);
        userRepository.save(user);
        token.setUsed(true);
        emailVerificationTokenRepository.save(token);
        return new MessageResponse("Email verified");
    }

    @Override
    @Transactional
    public MessageResponse requestEmailVerification(ForgotPasswordRequest request) {
        final String[] rawHolder = new String[1];
        userRepository.findByEmail(request.getEmail().toLowerCase().trim()).ifPresent(user -> {
            String raw = generateRawToken();
            EmailVerificationToken t = new EmailVerificationToken();
            t.setUser(user);
            t.setTokenHash(hash(raw));
            t.setExpiresAt(Instant.now().plusSeconds(3600));
            t.setUsed(false);
            emailVerificationTokenRepository.save(t);
            rawHolder[0] = raw;
            mailService.sendVerificationEmail(user.getEmail(), raw);
        });
        return new MessageResponse("If the email exists, a verification link was sent", exposeToken ? rawHolder[0] : null);
    }

    private AuthResponse issueTokens(User user) {
        AuthenticatedUser details = new AuthenticatedUser(user.getId(), user.getEmail(), user.getPassword(), user.isActive(), user.getRoles());
        String access = jwtService.generateAccessToken(details, user.getId());
        String rawRefresh = generateRawToken();
        RefreshToken rt = new RefreshToken();
        rt.setUser(user);
        rt.setTokenHash(hash(rawRefresh));
        rt.setExpiresAt(Instant.now().plusSeconds(refreshTtlSeconds));
        rt.setRevoked(false);
        refreshTokenRepository.save(rt);
        return new AuthResponse(access, rawRefresh, "Bearer");
    }

    private String generateRawToken() {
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
