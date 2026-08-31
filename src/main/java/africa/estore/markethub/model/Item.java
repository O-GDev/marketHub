package africa.estore.markethub.model;

import jakarta.persistence.Entity;
import lombok.*;

@Entity
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Item {
    private String productId;
    private String productName;
    private int quantity;
}
