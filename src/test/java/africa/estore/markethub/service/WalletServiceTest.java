package africa.estore.markethub.service;

import africa.estore.markethub.dto.response.PagedResponse;
import africa.estore.markethub.dto.response.TransactionResponse;
import africa.estore.markethub.dto.response.WalletResponse;
import africa.estore.markethub.exception.ResourceNotFoundException;
import africa.estore.markethub.model.Transaction;
import africa.estore.markethub.model.User;
import africa.estore.markethub.model.Wallet;
import africa.estore.markethub.repository.TransactionRepository;
import africa.estore.markethub.repository.UserRepository;
import africa.estore.markethub.repository.WalletRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class WalletServiceTest {
    @Mock
    private WalletRepository walletRepository;
    @Mock
    private TransactionRepository transactionRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private ModelMapper modelMapper;
    @InjectMocks
    private WalletServiceImpl walletService;

    @AfterEach
    void clear() { SecurityContextHolder.clearContext(); }

    @Test
    public void testCanCreateWalletSuccessfully() {
        final String userId = "u1";
        User user = new User(); user.setId(userId);
        Wallet savedWallet = new Wallet(); savedWallet.setUser(user); savedWallet.setId("w1"); savedWallet.setBalanceKobo(0L);
        when(walletRepository.findByUserId(userId)).thenReturn(Optional.empty());
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(walletRepository.save(any(Wallet.class))).thenReturn(savedWallet);
        WalletResponse wallet = walletService.createWalletFor(userId);
        assertThat(wallet).isNotNull();
        assertThat(wallet.getUserId()).isEqualTo(userId);
        assertThat(wallet.getBalanceKobo()).isEqualTo(0L);
    }

    @Test
    public void testMyTransactionsReturnsPage() {
        User user = new User(); user.setId("u1");
        var principal = new africa.estore.markethub.security.AuthenticatedUser("u1","a@b.com","p",true, java.util.Set.of(africa.estore.markethub.model.Role.CUSTOMER));
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities()));

        Transaction tx = new Transaction(); tx.setId("t1");
        when(transactionRepository.findByWalletUserIdOrderByCreatedAtDesc(eq("u1"), any(PageRequest.class)))
                .thenReturn(new PageImpl<>(List.of(tx)));
        when(modelMapper.map(tx, TransactionResponse.class)).thenReturn(new TransactionResponse());

        PagedResponse<TransactionResponse> res = walletService.myTransactions(0, 10);
        assertThat(res.getContent()).hasSize(1);
    }

    @Test
    public void testGetMyWalletThrowsWhenMissing() {
        var principal = new africa.estore.markethub.security.AuthenticatedUser("u1","a@b.com","p",true, java.util.Set.of(africa.estore.markethub.model.Role.CUSTOMER));
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities()));
        when(walletRepository.findByUserId("u1")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> walletService.getMyWallet()).isInstanceOf(ResourceNotFoundException.class);
    }
}
