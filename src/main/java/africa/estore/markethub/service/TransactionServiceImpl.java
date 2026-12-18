package africa.estore.markethub.service;

import africa.estore.markethub.dto.request.CreateTransactionRequest;
import africa.estore.markethub.dto.response.TransactionResponse;
import africa.estore.markethub.exception.ResourceNotFoundException;
import africa.estore.markethub.model.Transaction;
import africa.estore.markethub.model.TransactionStatus;
import africa.estore.markethub.model.Wallet;
import africa.estore.markethub.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {
    private final TransactionRepository transactionRepository;
    private final ModelMapper modelMapper;

    @Override
    public List<TransactionResponse> getTransactionsBy(String walletId, int page, int size) {
        if (page < 0) page = 0;
        if (size < 1 || size > 100) size = 10;
        Page<Transaction> transactions = transactionRepository.findByWalletId(walletId, PageRequest.of(page, size, Sort.by("createdAt").descending()));
        return transactions.getContent().stream().map(t -> modelMapper.map(t, TransactionResponse.class)).toList();
    }

    @Override
    public Transaction createTransaction(CreateTransactionRequest transactionRequest, Wallet wallet) {
        Transaction transaction = new Transaction();
        transaction.setAmountKobo(transactionRequest.getAmountKobo());
        transaction.setType(transactionRequest.getTransactionType());
        transaction.setStatus(TransactionStatus.PENDING);
        transaction.setWallet(wallet);
        transaction.setOrderId(transactionRequest.getOrderId());
        transaction.setReference(transactionRequest.getReference());
        return transactionRepository.save(transaction);
    }

    @Override
    public Transaction getTransactionBy(String reference) throws ResourceNotFoundException {
        return transactionRepository.findByReference(reference).orElseThrow(() -> new ResourceNotFoundException("failed to find transaction"));
    }

    @Override
    public void save(Transaction transaction) {
        transactionRepository.save(transaction);
    }
}
