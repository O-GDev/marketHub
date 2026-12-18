package africa.estore.markethub.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterRequest {
    @Email @NotBlank
    private String email;
    @NotBlank @Size(min = 8, message = "password must be at least 8 characters")
    private String password;
    @NotBlank
    private String displayName;
    @NotNull
    private AccountType role;

    public enum AccountType { CUSTOMER, VENDOR }
}
