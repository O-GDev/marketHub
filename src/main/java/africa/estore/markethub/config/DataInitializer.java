package africa.estore.markethub.config;

import africa.estore.markethub.model.Role;
import africa.estore.markethub.model.User;
import africa.estore.markethub.model.Wallet;
import africa.estore.markethub.repository.UserRepository;
import africa.estore.markethub.repository.WalletRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    private final UserRepository userRepository;
    private final WalletRepository walletRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.email:}")
    private String adminEmail;
    @Value("${app.admin.password:}")
    private String adminPassword;
    @Value("${app.admin.display-name:Admin}")
    private String adminName;

    @Override
    public void run(String... args) {
        if (adminEmail == null || adminEmail.isBlank() || adminPassword == null || adminPassword.isBlank()) return;
        if (userRepository.existsByEmail(adminEmail)) return;
        User admin = new User();
        admin.setEmail(adminEmail.toLowerCase().trim());
        admin.setPassword(passwordEncoder.encode(adminPassword));
        admin.setDisplayName(adminName);
        admin.setRoles(Set.of(Role.ADMIN));
        admin.setActive(true);
        User saved = userRepository.save(admin);
        Wallet wallet = new Wallet();
        wallet.setUser(saved);
        wallet.setBalanceKobo(0L);
        walletRepository.save(wallet);
    }
}
