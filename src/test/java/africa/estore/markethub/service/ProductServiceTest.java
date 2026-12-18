package africa.estore.markethub.service;

import africa.estore.markethub.dto.request.AddProductRequest;
import africa.estore.markethub.dto.request.UpdateProductRequest;
import africa.estore.markethub.dto.response.ProductResponse;
import africa.estore.markethub.exception.ProductNotFoundException;
import africa.estore.markethub.model.Category;
import africa.estore.markethub.model.Product;
import africa.estore.markethub.model.Role;
import africa.estore.markethub.model.User;
import africa.estore.markethub.repository.CategoryRepository;
import africa.estore.markethub.repository.ProductRepository;
import africa.estore.markethub.repository.UserRepository;
import africa.estore.markethub.security.AuthenticatedUser;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static africa.estore.markethub.util.TestUtils.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@ExtendWith(MockitoExtension.class)
public class ProductServiceTest {
    @Mock
    private ProductRepository productRepository;
    @Mock
    private CategoryRepository categoryRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private ModelMapper modelMapper;
    @InjectMocks
    private ProductServiceImpl productService;

    @AfterEach
    void clear(){ SecurityContextHolder.clearContext(); }

    private void authVendor(String id) {
        AuthenticatedUser p = new AuthenticatedUser(id, "v@e.com", "p", true, Set.of(Role.VENDOR));
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(p,null,p.getAuthorities()));
    }

    @Test
    public void testCanCreateProductSuccessfully() {
        authVendor("vendor-1");
        AddProductRequest addProductRequest = buildTestProductRequest();
        Product product = buildMockTestProduct();
        Category category = product.getCategory();
        User vendor = product.getVendor();
        Mockito.when(userRepository.findById("vendor-1")).thenReturn(Optional.of(vendor));
        Mockito.when(categoryRepository.findById("cat-1")).thenReturn(Optional.of(category));
        Mockito.when(productRepository.save(Mockito.any(Product.class))).thenAnswer(i -> i.getArgument(0));

        ProductResponse response = productService.addProduct(addProductRequest);
        assertThat(response).isNotNull();
        assertThat(response.getCategoryName()).isEqualTo("Gadget");
        assertThat(response.getPriceKobo()).isEqualTo(100000L);
    }

    @Test
    public void testCanFindProductById() {
        String id = UUID.randomUUID().toString();
        Product product = buildMockTestProduct();
        Mockito.when(productRepository.findById(id)).thenReturn(Optional.of(product));
        ProductResponse response = productService.findProductById(id);
        assertThat(response).isNotNull();
        assertThat(response.getCategoryName()).isEqualTo("Gadget");
    }

    @Test
    public void testFindProductByIdThrowsWhenProductDoesNotExist() {
        String id = UUID.randomUUID().toString();
        Mockito.when(productRepository.findById(id)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> productService.findProductById(id))
                .isInstanceOf(ProductNotFoundException.class)
                .hasMessageContaining(id);
    }

    @Test
    public void testCanUpdateProduct() {
        authVendor("vendor-1");
        String id = UUID.randomUUID().toString();
        Product product = buildMockTestProduct();
        UpdateProductRequest updateProductRequest = new UpdateProductRequest();
        updateProductRequest.setPriceKobo(100000L);
        Mockito.when(productRepository.findById(id)).thenReturn(Optional.of(product));
        Mockito.when(productRepository.save(product)).thenReturn(product);
        ProductResponse response = productService.updateProduct(id, updateProductRequest);
        assertThat(response).isNotNull();
        Mockito.verify(productRepository).save(product);
        assertThat(response.getPriceKobo()).isEqualTo(100000L);
    }

    @Test
    public void testUpdateProductThrowsWhenProductDoesNotExist() {
        String id = UUID.randomUUID().toString();
        Mockito.when(productRepository.findById(id)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> productService.updateProduct(id, new UpdateProductRequest()))
                .isInstanceOf(ProductNotFoundException.class);
        Mockito.verify(productRepository, Mockito.never()).save(Mockito.any());
    }

    @Test
    public void testCanDeleteProduct() {
        authVendor("vendor-1");
        String id = UUID.randomUUID().toString();
        Product product = buildMockTestProduct();
        Mockito.when(productRepository.findById(id)).thenReturn(Optional.of(product));
        productService.deleteProduct(id);
        Mockito.verify(productRepository).delete(product);
    }

    @Test
    public void testDeleteProductThrowsWhenProductDoesNotExist() {
        String id = UUID.randomUUID().toString();
        Mockito.when(productRepository.findById(id)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> productService.deleteProduct(id))
                .isInstanceOf(ProductNotFoundException.class);
        Mockito.verify(productRepository, Mockito.never()).delete(Mockito.<Product>any());
    }
}
