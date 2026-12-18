package africa.estore.markethub.service;

import africa.estore.markethub.dto.request.FundWalletRequest;
import africa.estore.markethub.dto.response.PagedResponse;
import africa.estore.markethub.dto.response.TransactionResponse;
import africa.estore.markethub.dto.response.WalletResponse;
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
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class WalletServiceImpl implements WalletService {
    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;
    private final ModelMapper modelMapper;

    @Override
    @Transactional
    public WalletResponse createWalletFor(String userId) {
        return walletRepository.findByUserId(userId)
                .map(this::toResponse)
                .orElseGet(() -> {
                    User user = userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("User not found"));
                    Wallet wallet = new Wallet();
                    wallet.setUser(user);
                    wallet.setBalanceKobo(0L);
                    return toResponse(walletRepository.save(wallet));
                });
    }

    @Override
    public WalletResponse getMyWallet() {
        return toResponse(getWalletByUserId(SecurityUtils.currentUser().getId()));
    }

    @Override
    @Transactional
    public WalletResponse fundWallet(FundWalletRequest request) {
        String userId = SecurityUtils.currentUser().getId();
        Wallet wallet = getWalletByUserIdForUpdate(userId);
        wallet.setBalanceKobo(wallet.getBalanceKobo() + request.getAmountKobo());
        walletRepository.save(wallet);

        Transaction tx = new Transaction();
        tx.setWallet(wallet);
        tx.setType(TransactionType.CREDIT);
        tx.setAmountKobo(request.getAmountKobo());
        tx.setStatus(TransactionStatus.COMPLETED);
        transactionRepository.save(tx);

        return toResponse(wallet);
    }

    @Override
    public PagedResponse<TransactionResponse> myTransactions(int page, int size) {
        if (page < 0) page = 0;
        if (size < 1 || size > 100) size = 20;
        String userId = SecurityUtils.currentUser().getId();
        Page<Transaction> result = transactionRepository.findByWalletUserIdOrderByCreatedAtDesc(userId, PageRequest.of(page, size, Sort.by("createdAt").descending()));
        return new PagedResponse<>(result.getContent().stream().map(t -> modelMapper.map(t, TransactionResponse.class)).toList(),
                result.getNumber(), result.getSize(), result.getTotalElements(), result.getTotalPages());
    }

    @Override
    public Wallet getWalletByUserIdForUpdate(String userId) {
        return walletRepository.findByUserIdForUpdate(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Wallet not found"));
    }

    @Override
    public Wallet getWalletByUserId(String userId) {
        return walletRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Wallet not found"));
    }

    private WalletResponse toResponse(Wallet wallet) {
        WalletResponse r = new WalletResponse();
        r.setId(wallet.getId());
        r.setUserId(wallet.getUser().getId());
        r.setBalanceKobo(wallet.getBalanceKobo());
        return r;
    }
}
