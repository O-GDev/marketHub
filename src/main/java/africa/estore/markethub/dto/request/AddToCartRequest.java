package africa.estore.markethub.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AddToCartRequest {
    @NotBlank
    private String productId;
    @NotNull
    @Min(1)
    private Integer quantity;
}
