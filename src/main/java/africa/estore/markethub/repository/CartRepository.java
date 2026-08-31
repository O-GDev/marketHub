package africa.estore.markethub.repository;

import africa.estore.markethub.model.Item;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CartRepository extends JpaRepository<Item, String> {
}
