package africa.estore.markethub.controller;

import africa.estore.markethub.dto.request.AddProductRequest;
import africa.estore.markethub.dto.request.UpdateProductRequest;
import africa.estore.markethub.dto.response.PagedResponse;
import africa.estore.markethub.dto.response.ProductResponse;
import africa.estore.markethub.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
public class ProductController {
    private final ProductService productService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('VENDOR','ADMIN')")
    public ProductResponse addProduct(@Valid @ModelAttribute AddProductRequest addProductRequest) {
        return productService.addProduct(addProductRequest);
    }

    @GetMapping
    public PagedResponse<ProductResponse> list(@RequestParam(required = false) String name,
                                               @RequestParam(required = false) Long minPrice,
                                               @RequestParam(required = false) Long maxPrice,
                                               @RequestParam(required = false) String categoryId,
                                               @RequestParam(required = false) Boolean inStock,
                                               @RequestParam(defaultValue = "0") int page,
                                               @RequestParam(defaultValue = "20") int size,
                                               @RequestParam(required = false) String sort) {
        return productService.listProducts(name, minPrice, maxPrice, categoryId, inStock, page, size, sort);
    }

    @GetMapping("/mine")
    @PreAuthorize("hasAnyRole('VENDOR','ADMIN')")
    public PagedResponse<ProductResponse> mine(@RequestParam(defaultValue = "0") int page,
                                               @RequestParam(defaultValue = "20") int size) {
        return productService.myProducts(page, size);
    }

    @GetMapping("/{id}")
    public ProductResponse get(@PathVariable String id) {
        return productService.findProductById(id);
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('VENDOR','ADMIN')")
    public ProductResponse update(@PathVariable String id, @ModelAttribute UpdateProductRequest request) {
        return productService.updateProduct(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('VENDOR','ADMIN')")
    public void delete(@PathVariable String id) {
        productService.deleteProduct(id);
    }
}
