package africa.estore.markethub.service;

import africa.estore.markethub.exception.ResourceNotFoundException;
import africa.estore.markethub.model.Transaction;
import africa.estore.markethub.model.TransactionStatus;
import africa.estore.markethub.model.TransactionType;
import africa.estore.markethub.repository.TransactionRepository;
import africa.estore.markethub.repository.WalletRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Service
@RequiredArgsConstructor
public class PayStackWebhookService {
    private final TransactionRepository transactionRepository;
    private final WalletRepository walletRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    public void updateTransaction(String payload) throws ResourceNotFoundException {
        JsonNode root = objectMapper.readTree(payload);
        JsonNode data = root.path("data");
        String reference = data.path("reference").asText();
        String status = data.path("status").asText();
        Transaction transaction = transactionRepository.findByReference(reference)
                .orElseThrow(() -> new ResourceNotFoundException("failed to find transaction"));
        if (transaction.getStatus() == TransactionStatus.COMPLETED) return;
        if ("success".equalsIgnoreCase(status)) {
            var wallet = walletRepository.findByIdForUpdate(transaction.getWallet().getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Wallet not found"));
            if (transaction.getType() == TransactionType.CREDIT) {
                wallet.setBalanceKobo(wallet.getBalanceKobo() + transaction.getAmountKobo());
                walletRepository.save(wallet);
            }
            transaction.setStatus(TransactionStatus.COMPLETED);
        } else {
            transaction.setStatus(TransactionStatus.FAILED);
        }
        transactionRepository.save(transaction);
    }
}
