package vn.iotstar.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import vn.iotstar.entity.Category;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Integer> {
    List<Category> findByCategorynameContainingIgnoreCase(String keyword);
    Page<Category> findByCategorynameContainingIgnoreCase(String keyword, Pageable pageable);
    Optional<Category> findByCategorynameIgnoreCase(String categoryname);
}
