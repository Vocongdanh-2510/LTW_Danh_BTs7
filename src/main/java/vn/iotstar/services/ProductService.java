package vn.iotstar.services;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.iotstar.dto.ProductInput;
import vn.iotstar.entity.Product;

import java.util.List;

public interface ProductService {
    List<Product> findAll();
    List<Product> findAllOrderByPriceAsc();
    List<Product> findByCategoryId(Integer categoryId);
    Product findById(Long id);
    Page<Product> findPage(String keyword, Integer categoryId, Pageable pageable);
    Product create(ProductInput input);
    Product update(Long id, ProductInput input);
    boolean deleteById(Long id);
}
