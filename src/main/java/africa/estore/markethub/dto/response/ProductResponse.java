package africa.estore.markethub.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class ProductResponse {
    private String id;
    private String name;
    private String description;
    private Long priceKobo;
    private Integer stockQty;
    private String categoryId;
    private String categoryName;
    private String vendorId;
    private List<String> productMediaFiles;
}
