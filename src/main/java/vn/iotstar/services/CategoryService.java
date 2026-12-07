package vn.iotstar.services;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.iotstar.entity.Category;

import java.util.List;
import java.util.Optional;

public interface CategoryService {
    List<Category> findAll();
    Page<Category> findAll(String keyword, Pageable pageable);
    Optional<Category> findById(Integer id);
    Optional<Category> findByCategoryname(String categoryname);
    Category save(Category category);
    void deleteById(Integer id);
    long count();
}
