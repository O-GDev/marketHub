package africa.estore.markethub.controller;

import africa.estore.markethub.dto.request.InitializePaymentRequest;
import africa.estore.markethub.dto.response.PaymentInitResponse;
import africa.estore.markethub.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
public class PaymentController {
    private final PaymentService paymentService;

    @PostMapping("/paystack/initialize")
    @PreAuthorize("hasAnyRole('CUSTOMER','VENDOR','ADMIN')")
    public PaymentInitResponse initialize(@Valid @RequestBody InitializePaymentRequest request) {
        return paymentService.initializeWalletFunding(request);
    }
}
