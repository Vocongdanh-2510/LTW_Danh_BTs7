package vn.iotstar.services.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import vn.iotstar.dto.ProductDTO;
import vn.iotstar.entity.Product;
import vn.iotstar.repository.ProductRepository;
import vn.iotstar.services.ProductService;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;

    @Override
    public List<ProductDTO> findAll() {
        return productRepository.findAll().stream().map(this::toDTO).toList();
    }

    @Override
    public Page<ProductDTO> findAll(String keyword, Integer categoryId, Pageable pageable) {
        boolean hasKeyword = StringUtils.hasText(keyword);
        boolean hasCategory = categoryId != null && categoryId > 0;

        Page<Product> page;
        if (hasKeyword && hasCategory) {
            page = productRepository.findByNameContainingIgnoreCaseAndCategoryCategoryId(keyword.trim(), categoryId, pageable);
        } else if (hasKeyword) {
            page = productRepository.findByNameContainingIgnoreCase(keyword.trim(), pageable);
        } else if (hasCategory) {
            page = productRepository.findByCategoryCategoryId(categoryId, pageable);
        } else {
            page = productRepository.findAll(pageable);
        }
        return page.map(this::toDTO);
    }

    @Override
    public Optional<Product> findEntityById(Long id) {
        return productRepository.findById(id);
    }

    @Override
    public Optional<ProductDTO> findById(Long id) {
        return productRepository.findById(id).map(this::toDTO);
    }

    @Override
    public ProductDTO save(Product product) {
        return toDTO(productRepository.save(product));
    }

    @Override
    public void deleteById(Long id) {
        productRepository.deleteById(id);
    }

    @Override
    public ProductDTO toDTO(Product product) {
        return ProductDTO.builder()
                .id(product.getId())
                .name(product.getName())
                .price(product.getPrice())
                .quantity(product.getQuantity())
                .description(product.getDescription())
                .images(product.getImages())
                .createdAt(product.getCreatedAt())
                .categoryId(product.getCategory() != null ? product.getCategory().getCategoryId() : null)
                .categoryname(product.getCategory() != null ? product.getCategory().getCategoryname() : null)
                .build();
    }
}
