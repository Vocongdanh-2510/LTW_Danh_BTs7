package vn.iotstar.services.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import vn.iotstar.dto.ProductInput;
import vn.iotstar.entity.Category;
import vn.iotstar.entity.Product;
import vn.iotstar.repository.CategoryRepository;
import vn.iotstar.repository.ProductRepository;
import vn.iotstar.services.ProductService;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    @Override
    public List<Product> findAll() {
        return productRepository.findAll();
    }

    @Override
    public List<Product> findAllOrderByPriceAsc() {
        return productRepository.findAllByOrderByPriceAsc();
    }

    @Override
    public List<Product> findByCategoryId(Integer categoryId) {
        return productRepository.findByCategoryCategoryId(categoryId);
    }

    @Override
    public Product findById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Product với id = " + id));
    }

    @Override
    public Page<Product> findPage(String keyword, Integer categoryId, Pageable pageable) {
        boolean hasKeyword = StringUtils.hasText(keyword);
        boolean hasCategory = categoryId != null && categoryId > 0;

        if (hasKeyword && hasCategory) {
            return productRepository.findByNameContainingIgnoreCaseAndCategoryCategoryId(keyword.trim(), categoryId, pageable);
        } else if (hasKeyword) {
            return productRepository.findByNameContainingIgnoreCase(keyword.trim(), pageable);
        } else if (hasCategory) {
            return productRepository.findByCategoryCategoryId(categoryId, pageable);
        }
        return productRepository.findAll(pageable);
    }

    @Override
    public Product create(ProductInput input) {
        Category category = resolveCategory(input.getCategoryId());
        Product product = Product.builder()
                .name(input.getName().trim())
                .price(BigDecimal.valueOf(input.getPrice()))
                .quantity(input.getQuantity())
                .description(input.getDescription())
                .images(input.getImages())
                .createdAt(LocalDateTime.now())
                .category(category)
                .build();
        return productRepository.save(product);
    }

    @Override
    public Product update(Long id, ProductInput input) {
        Product product = findById(id);
        product.setName(input.getName().trim());
        product.setPrice(BigDecimal.valueOf(input.getPrice()));
        product.setQuantity(input.getQuantity());
        product.setDescription(input.getDescription());
        product.setImages(StringUtils.hasText(input.getImages()) ? input.getImages().trim() : null);
        product.setCategory(resolveCategory(input.getCategoryId()));
        return productRepository.save(product);
    }

    @Override
    public boolean deleteById(Long id) {
        if (!productRepository.existsById(id)) {
            return false;
        }
        productRepository.deleteById(id);
        return true;
    }

    private Category resolveCategory(Integer categoryId) {
        if (categoryId == null || categoryId <= 0) {
            return null;
        }
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Category với id = " + categoryId));
    }
}
