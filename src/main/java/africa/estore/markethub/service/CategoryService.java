package africa.estore.markethub.service;

import africa.estore.markethub.dto.request.CategoryRequest;
import africa.estore.markethub.dto.response.CategoryResponse;

import java.util.List;

public interface CategoryService {
    CategoryResponse create(CategoryRequest request);
    CategoryResponse get(String id);
    List<CategoryResponse> list();
    CategoryResponse update(String id, CategoryRequest request);
    void delete(String id);
}
