package vn.iotstar.services;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import vn.iotstar.dto.ProductDTO;
import vn.iotstar.entity.Product;

import java.util.List;
import java.util.Optional;

public interface ProductService {
    List<ProductDTO> findAll();
    Page<ProductDTO> findAll(String keyword, Integer categoryId, Pageable pageable);
    Optional<Product> findEntityById(Long id);
    Optional<ProductDTO> findById(Long id);
    ProductDTO save(Product product);
    void deleteById(Long id);
    ProductDTO toDTO(Product product);
}
