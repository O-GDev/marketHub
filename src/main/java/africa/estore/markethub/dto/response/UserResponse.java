package africa.estore.markethub.dto.response;

import africa.estore.markethub.model.Role;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;

@Getter
@Setter
public class UserResponse {
    private String id;
    private String email;
    private String displayName;
    private Set<Role> roles;
    private boolean active;
}
