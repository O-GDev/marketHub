package africa.estore.markethub.service;

import africa.estore.markethub.dto.request.CategoryRequest;
import africa.estore.markethub.dto.response.CategoryResponse;
import africa.estore.markethub.exception.ConflictException;
import africa.estore.markethub.exception.ResourceNotFoundException;
import africa.estore.markethub.model.Category;
import africa.estore.markethub.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {
    private final CategoryRepository categoryRepository;
    private final ModelMapper modelMapper;

    @Override
    public CategoryResponse create(CategoryRequest request) {
        String name = request.getName().trim();
        if (categoryRepository.existsByNameIgnoreCase(name)) {
            throw new ConflictException("Category already exists");
        }
        Category category = new Category();
        category.setName(name);
        return modelMapper.map(categoryRepository.save(category), CategoryResponse.class);
    }

    @Override
    public CategoryResponse get(String id) {
        return modelMapper.map(findById(id), CategoryResponse.class);
    }

    @Override
    public List<CategoryResponse> list() {
        return categoryRepository.findAll().stream()
                .map(c -> modelMapper.map(c, CategoryResponse.class))
                .toList();
    }

    @Override
    public CategoryResponse update(String id, CategoryRequest request) {
        Category category = findById(id);
        String name = request.getName().trim();
        if (!category.getName().equalsIgnoreCase(name) && categoryRepository.existsByNameIgnoreCase(name)) {
            throw new ConflictException("Category already exists");
        }
        category.setName(name);
        return modelMapper.map(categoryRepository.save(category), CategoryResponse.class);
    }

    @Override
    public void delete(String id) {
        Category category = findById(id);
        categoryRepository.delete(category);
    }

    private Category findById(String id) {
        return categoryRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Category not found"));
    }
}
