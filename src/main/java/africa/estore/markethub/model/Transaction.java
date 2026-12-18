package africa.estore.markethub.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Getter
@Setter
@Table(name = "transactions")
public class Transaction {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    @ManyToOne(optional = false)
    private Wallet wallet;
    @Enumerated(EnumType.STRING)
    private TransactionType type;
    @Column(nullable = false)
    private Long amountKobo;
    @Column(unique = true)
    private String reference;
    @CreationTimestamp
    private LocalDateTime createdAt;
    @Enumerated(EnumType.STRING)
    private TransactionStatus status;
    private String orderId;

    @PrePersist
    private void generateReference() {
        if (this.reference == null || this.reference.isBlank()) {
            this.reference = UUID.randomUUID().toString().replace("-", "").substring(0, 12);
        }
    }
}
