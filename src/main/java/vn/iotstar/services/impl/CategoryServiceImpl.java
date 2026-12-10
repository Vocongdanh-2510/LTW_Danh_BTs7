package vn.iotstar.services.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import vn.iotstar.dto.CategoryInput;
import vn.iotstar.entity.Category;
import vn.iotstar.repository.CategoryRepository;
import vn.iotstar.services.CategoryService;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;

    @Override
    public List<Category> findAll() {
        return categoryRepository.findAll();
    }

    @Override
    public Category findById(Integer id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Category với id = " + id));
    }

    @Override
    public Page<Category> findPage(String keyword, Pageable pageable) {
        if (StringUtils.hasText(keyword)) {
            return categoryRepository.findByCategorynameContainingIgnoreCase(keyword.trim(), pageable);
        }
        return categoryRepository.findAll(pageable);
    }

    @Override
    public Category create(CategoryInput input) {
        Category category = Category.builder()
                .categoryname(input.getCategoryname().trim())
                .images(input.getImages())
                .status(input.getStatus() != null ? input.getStatus() : 1)
                .build();
        return categoryRepository.save(category);
    }

    @Override
    public Category update(Integer id, CategoryInput input) {
        Category category = findById(id);
        category.setCategoryname(input.getCategoryname().trim());
        category.setImages(StringUtils.hasText(input.getImages()) ? input.getImages().trim() : null);
        if (input.getStatus() != null) {
            category.setStatus(input.getStatus());
        }
        return categoryRepository.save(category);
    }

    @Override
    public boolean deleteById(Integer id) {
        if (!categoryRepository.existsById(id)) {
            return false;
        }
        categoryRepository.deleteById(id);
        return true;
    }
}
