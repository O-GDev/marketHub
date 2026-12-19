package africa.estore.markethub.service;

import africa.estore.markethub.config.PayStackConfig;
import africa.estore.markethub.dto.request.InitializePaymentRequest;
import africa.estore.markethub.dto.request.PaystackPaymentRequest;
import africa.estore.markethub.dto.response.PaymentInitResponse;
import africa.estore.markethub.dto.response.PaystackPaymentResponse;
import africa.estore.markethub.exception.BadRequestException;
import africa.estore.markethub.exception.ResourceNotFoundException;
import africa.estore.markethub.model.Transaction;
import africa.estore.markethub.model.TransactionStatus;
import africa.estore.markethub.model.TransactionType;
import africa.estore.markethub.model.User;
import africa.estore.markethub.model.Wallet;
import africa.estore.markethub.repository.TransactionRepository;
import africa.estore.markethub.repository.UserRepository;
import africa.estore.markethub.repository.WalletRepository;
import africa.estore.markethub.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

@Service
@RequiredArgsConstructor
public class PayStackPaymentService implements PaymentService {
    private final PayStackConfig payStackConfig;
    private final RestTemplate restTemplate;
    private final UserRepository userRepository;
    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;

    @Override
    @Transactional
    public PaymentInitResponse initializeWalletFunding(InitializePaymentRequest request) {
        if (payStackConfig.getKey() == null || payStackConfig.getKey().isBlank() || payStackConfig.getKey().equals("paystack_test_secret_key")) {
            throw new BadRequestException("Paystack is not configured");
        }
        String userId = SecurityUtils.currentUser().getId();
        User user = userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Wallet wallet = walletRepository.findByUserId(userId).orElseThrow(() -> new ResourceNotFoundException("Wallet not found"));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(payStackConfig.getKey());
        PaystackPaymentRequest body = new PaystackPaymentRequest(user.getEmail(), request.getAmountKobo());
        HttpEntity<PaystackPaymentRequest> entity = new HttpEntity<>(body, headers);
        ResponseEntity<PaystackPaymentResponse> resp = restTemplate.postForEntity(payStackConfig.getUrl(), entity, PaystackPaymentResponse.class);
        PaystackPaymentResponse response = resp.getBody();
        if (response == null || !Boolean.TRUE.equals(response.getStatus()) || response.getData() == null) {
            throw new BadRequestException("Unable to initialize payment");
        }

        Transaction tx = new Transaction();
        tx.setWallet(wallet);
        tx.setType(TransactionType.CREDIT);
        tx.setAmountKobo(request.getAmountKobo());
        tx.setStatus(TransactionStatus.PENDING);
        tx.setReference(response.getData().getReference());
        transactionRepository.save(tx);

        PaymentInitResponse out = new PaymentInitResponse();
        out.setAuthorizationUrl(response.getData().getAuthorizationUrl());
        out.setAccessCode(response.getData().getAccessCode());
        out.setReference(response.getData().getReference());
        return out;
    }
}
