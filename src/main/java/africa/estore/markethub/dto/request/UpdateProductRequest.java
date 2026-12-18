package africa.estore.markethub.dto.request;

import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.Setter;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Getter
@Setter
public class UpdateProductRequest {
    private String name;
    private String description;
    @Min(1)
    private Long priceKobo;
    @Min(0)
    private Integer stockQty;
    private String categoryId;
    private List<MultipartFile> productMediaFiles;
}
