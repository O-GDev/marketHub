package africa.estore.markethub.service;

import africa.estore.markethub.dto.request.AddProductRequest;
import africa.estore.markethub.dto.request.UpdateProductRequest;
import africa.estore.markethub.dto.response.PagedResponse;
import africa.estore.markethub.dto.response.ProductResponse;
import africa.estore.markethub.exception.ForbiddenException;
import africa.estore.markethub.exception.ProductNotFoundException;
import africa.estore.markethub.exception.ResourceNotFoundException;
import africa.estore.markethub.integration.cloud.CloudService;
import africa.estore.markethub.model.Category;
import africa.estore.markethub.model.Product;
import africa.estore.markethub.model.Role;
import africa.estore.markethub.model.User;
import africa.estore.markethub.repository.CategoryRepository;
import africa.estore.markethub.repository.ProductRepository;
import africa.estore.markethub.repository.UserRepository;
import africa.estore.markethub.security.AuthenticatedUser;
import africa.estore.markethub.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final CloudService cloudService;
    private final ModelMapper modelMapper;

    @Override
    @Transactional
    public ProductResponse addProduct(AddProductRequest request) {
        AuthenticatedUser current = SecurityUtils.currentUser();
        User vendor = userRepository.findById(current.getId()).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        Product product = new Product();
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPriceKobo(request.getPriceKobo());
        product.setStockQty(request.getStockQty());
        product.setCategory(category);
        product.setVendor(vendor);
        if (request.getProductMediaFiles() != null && !request.getProductMediaFiles().isEmpty()) {
            product.setProductMediaFiles(cloudService.upload(request.getProductMediaFiles()));
        }
        return toResponse(productRepository.save(product));
    }

    @Override
    public ProductResponse findProductById(String id) {
        return toResponse(getProductById(id));
    }

    @Override
    public PagedResponse<ProductResponse> listProducts(String name, Long minPrice, Long maxPrice, String categoryId, Boolean inStock, int page, int size, String sort) {
        if (page < 0) page = 0;
        if (size < 1 || size > 100) size = 20;
        Sort s = Sort.by(Sort.Direction.DESC, "createdAt");
        if (sort != null && !sort.isBlank()) {
            String[] parts = sort.split(",");
            s = (parts.length == 2 && "asc".equalsIgnoreCase(parts[1])) ? Sort.by(parts[0]).ascending() : Sort.by(parts[0]).descending();
        }
        Pageable pageable = PageRequest.of(page, size, s);
        Specification<Product> spec = (root, q, cb) -> cb.conjunction();
        if (name != null && !name.isBlank()) spec = spec.and((root, q, cb) -> cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%"));
        if (minPrice != null) spec = spec.and((root, q, cb) -> cb.greaterThanOrEqualTo(root.get("priceKobo"), minPrice));
        if (maxPrice != null) spec = spec.and((root, q, cb) -> cb.lessThanOrEqualTo(root.get("priceKobo"), maxPrice));
        if (categoryId != null && !categoryId.isBlank()) spec = spec.and((root, q, cb) -> cb.equal(root.get("category").get("id"), categoryId));
        if (Boolean.TRUE.equals(inStock)) spec = spec.and((root, q, cb) -> cb.greaterThan(root.get("stockQty"), 0));
        Page<Product> result = productRepository.findAll(spec, pageable);
        List<ProductResponse> content = result.getContent().stream().map(this::toResponse).toList();
        return new PagedResponse<>(content, result.getNumber(), result.getSize(), result.getTotalElements(), result.getTotalPages());
    }

    @Override
    public PagedResponse<ProductResponse> myProducts(int page, int size) {
        AuthenticatedUser current = SecurityUtils.currentUser();
        if (page < 0) page = 0;
        if (size < 1 || size > 100) size = 20;
        Page<Product> result = productRepository.findByVendorId(current.getId(), PageRequest.of(page, size, Sort.by("createdAt").descending()));
        List<ProductResponse> content = result.getContent().stream().map(this::toResponse).toList();
        return new PagedResponse<>(content, result.getNumber(), result.getSize(), result.getTotalElements(), result.getTotalPages());
    }

    @Override
    @Transactional
    public ProductResponse updateProduct(String id, UpdateProductRequest request) {
        Product product = getProductById(id);
        assertOwnerOrAdmin(product);
        if (request.getName() != null) product.setName(request.getName());
        if (request.getDescription() != null) product.setDescription(request.getDescription());
        if (request.getPriceKobo() != null) product.setPriceKobo(request.getPriceKobo());
        if (request.getStockQty() != null) product.setStockQty(request.getStockQty());
        if (request.getCategoryId() != null) {
            Category category = categoryRepository.findById(request.getCategoryId()).orElseThrow(() -> new ResourceNotFoundException("Category not found"));
            product.setCategory(category);
        }
        if (request.getProductMediaFiles() != null && !request.getProductMediaFiles().isEmpty()) {
            product.setProductMediaFiles(cloudService.upload(request.getProductMediaFiles()));
        }
        return toResponse(productRepository.save(product));
    }

    @Override
    @Transactional
    public void deleteProduct(String id) {
        Product product = getProductById(id);
        assertOwnerOrAdmin(product);
        productRepository.delete(product);
    }

    private Product getProductById(String id) {
        return productRepository.findById(id).orElseThrow(() -> new ProductNotFoundException(id));
    }

    private void assertOwnerOrAdmin(Product product) {
        AuthenticatedUser current = SecurityUtils.currentUser();
        boolean admin = current.getRoles().contains(Role.ADMIN);
        if (!admin && !product.getVendor().getId().equals(current.getId())) {
            throw new ForbiddenException("You can only modify your own product");
        }
    }

    private ProductResponse toResponse(Product product) {
        ProductResponse r = new ProductResponse();
        r.setId(product.getId());
        r.setName(product.getName());
        r.setDescription(product.getDescription());
        r.setPriceKobo(product.getPriceKobo());
        r.setStockQty(product.getStockQty());
        r.setCategoryId(product.getCategory().getId());
        r.setCategoryName(product.getCategory().getName());
        r.setVendorId(product.getVendor().getId());
        r.setProductMediaFiles(product.getProductMediaFiles());
        return r;
    }
}
