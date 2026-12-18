package africa.estore.markethub.service;

import africa.estore.markethub.dto.request.FundWalletRequest;
import africa.estore.markethub.dto.response.PagedResponse;
import africa.estore.markethub.dto.response.TransactionResponse;
import africa.estore.markethub.dto.response.WalletResponse;
import africa.estore.markethub.model.Wallet;

public interface WalletService {
    WalletResponse createWalletFor(String userId);
    WalletResponse getMyWallet();
    WalletResponse fundWallet(FundWalletRequest request);
    PagedResponse<TransactionResponse> myTransactions(int page, int size);
    Wallet getWalletByUserIdForUpdate(String userId);
    Wallet getWalletByUserId(String userId);
}
