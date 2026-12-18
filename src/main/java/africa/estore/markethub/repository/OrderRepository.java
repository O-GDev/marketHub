package africa.estore.markethub.repository;

import africa.estore.markethub.model.Order;
import africa.estore.markethub.model.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, String> {
    @EntityGraph(attributePaths = {"items", "items.product", "customer"})
    Optional<Order> findDetailedById(String id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @EntityGraph(attributePaths = {"items", "items.product", "items.product.vendor", "customer"})
    @Query("select o from Order o where o.id = :id")
    Optional<Order> findDetailedByIdForUpdate(@Param("id") String id);

    @EntityGraph(attributePaths = {"items", "items.product", "customer"})
    Page<Order> findByCustomerId(String customerId, Pageable pageable);

    @EntityGraph(attributePaths = {"items", "items.product", "customer"})
    @Query("select distinct o from Order o join o.items i where i.product.vendor.id = :vendorId")
    Page<Order> findByVendorId(@Param("vendorId") String vendorId, Pageable pageable);

    @EntityGraph(attributePaths = {"items", "items.product", "customer"})
    Page<Order> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
