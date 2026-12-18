package africa.estore.markethub.service;

import africa.estore.markethub.dto.request.CategoryRequest;
import africa.estore.markethub.dto.response.CategoryResponse;
import africa.estore.markethub.exception.ConflictException;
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
        if (categoryRepository.existsByNameIgnoreCase(request.getName())) {
            throw new ConflictException("Category already exists");
        }
        Category category = new Category();
        category.setName(request.getName().trim());
        return modelMapper.map(categoryRepository.save(category), CategoryResponse.class);
    }

    @Override
    public List<CategoryResponse> list() {
        return categoryRepository.findAll().stream()
                .map(c -> modelMapper.map(c, CategoryResponse.class))
                .toList();
    }
}
