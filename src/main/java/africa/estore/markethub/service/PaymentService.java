package africa.estore.markethub.service;

import africa.estore.markethub.dto.request.InitializePaymentRequest;
import africa.estore.markethub.dto.response.PaymentInitResponse;

public interface PaymentService {
    PaymentInitResponse initializeWalletFunding(InitializePaymentRequest request);
}
