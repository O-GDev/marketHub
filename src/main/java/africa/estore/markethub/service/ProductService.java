package africa.estore.markethub.service;

import africa.estore.markethub.dto.request.AddProductRequest;
import africa.estore.markethub.dto.request.UpdateProductRequest;
import africa.estore.markethub.dto.response.PagedResponse;
import africa.estore.markethub.dto.response.ProductResponse;

public interface ProductService {
    ProductResponse addProduct(AddProductRequest addProductRequest);
    ProductResponse findProductById(String id);
    PagedResponse<ProductResponse> listProducts(String name, Long minPrice, Long maxPrice, String categoryId, Boolean inStock, int page, int size, String sort);
    ProductResponse updateProduct(String id, UpdateProductRequest updateProductRequest);
    void deleteProduct(String id);
}
