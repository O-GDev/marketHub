package africa.estore.markethub.controller;

import africa.estore.markethub.exception.ResourceNotFoundException;
import africa.estore.markethub.integration.payment.PaystackPaymentVerifier;
import africa.estore.markethub.service.PayStackWebhookService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/webhook")
@Slf4j
@RequiredArgsConstructor
public class WebhookController {
    private final PaystackPaymentVerifier paystackPaymentVerifier;
    private final PayStackWebhookService payStackWebhookService;

    @PostMapping
    public void paystackWebhook(@RequestBody String payload, @RequestHeader(name = "x-paystack-signature", required = false) String hash) throws ResourceNotFoundException {
        try {
            if (hash == null || !paystackPaymentVerifier.isValidPaymentSignature(payload, hash)) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid signature");
            }
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid signature");
        }
        payStackWebhookService.updateTransaction(payload);
    }
}
