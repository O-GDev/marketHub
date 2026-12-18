package africa.estore.markethub.controller;

import africa.estore.markethub.dto.request.FundWalletRequest;
import africa.estore.markethub.dto.response.PagedResponse;
import africa.estore.markethub.dto.response.TransactionResponse;
import africa.estore.markethub.dto.response.WalletResponse;
import africa.estore.markethub.service.WalletService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/wallet")
@RequiredArgsConstructor
public class WalletController {
    private final WalletService walletService;

    @GetMapping
    public WalletResponse myWallet() {
        return walletService.getMyWallet();
    }

    @PostMapping("/fund")
    public WalletResponse fund(@Valid @RequestBody FundWalletRequest request) {
        return walletService.fundWallet(request);
    }

    @GetMapping("/transactions")
    public PagedResponse<TransactionResponse> transactions(@RequestParam(defaultValue = "0") int page,
                                                           @RequestParam(defaultValue = "20") int size) {
        return walletService.myTransactions(page, size);
    }
}
