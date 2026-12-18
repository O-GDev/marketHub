package africa.estore.markethub.security;

import africa.estore.markethub.model.Role;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Set;
import java.util.stream.Collectors;

@Getter
public class AuthenticatedUser implements UserDetails {
    private final String id;
    private final String email;
    private final String password;
    private final boolean active;
    private final Set<Role> roles;
    private final Collection<? extends GrantedAuthority> authorities;

    public AuthenticatedUser(String id, String email, String password, boolean active, Set<Role> roles) {
        this.id = id;
        this.email = email;
        this.password = password;
        this.active = active;
        this.roles = roles;
        this.authorities = roles.stream()
                .map(r -> new SimpleGrantedAuthority("ROLE_" + r.name()))
                .collect(Collectors.toSet());
    }

    @Override public String getUsername() { return email; }
    @Override public boolean isAccountNonExpired() { return true; }
    @Override public boolean isAccountNonLocked() { return active; }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public boolean isEnabled() { return active; }
}
