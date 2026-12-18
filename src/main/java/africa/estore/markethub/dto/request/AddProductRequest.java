package africa.estore.markethub.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Getter
@Setter
public class AddProductRequest {
    @NotBlank
    private String name;
    private String description;
    @NotNull @Min(1)
    private Long priceKobo;
    @NotNull @Min(0)
    private Integer stockQty;
    @NotBlank
    private String categoryId;
    private List<MultipartFile> productMediaFiles;
}
