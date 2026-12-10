package vn.iotstar.services;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.iotstar.dto.CategoryInput;
import vn.iotstar.entity.Category;

import java.util.List;

public interface CategoryService {
    List<Category> findAll();
    Category findById(Integer id);
    Page<Category> findPage(String keyword, Pageable pageable);
    Category create(CategoryInput input);
    Category update(Integer id, CategoryInput input);
    boolean deleteById(Integer id);
}
