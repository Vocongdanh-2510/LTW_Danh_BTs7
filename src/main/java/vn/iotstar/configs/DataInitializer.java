package vn.iotstar.configs;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import vn.iotstar.entity.Category;
import vn.iotstar.entity.Product;
import vn.iotstar.repository.CategoryRepository;
import vn.iotstar.repository.ProductRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    @Override
    public void run(String... args) {
        if (categoryRepository.count() == 0) {
            categoryRepository.saveAll(List.of(
                    Category.builder().categoryname("Công Nghệ & Lập Trình").images("https://images.unsplash.com/photo-1518770660439-4636190af475?w=500").status(1).build(),
                    Category.builder().categoryname("Âm Nhạc & Giải Trí").images("https://images.unsplash.com/photo-1511671782779-c97d3d27a1d4?w=500").status(1).build(),
                    Category.builder().categoryname("Giáo Dục & Bài Giảng").images("https://images.unsplash.com/photo-1524995997946-a1c2e315a42f?w=500").status(1).build()
            ));
        }

        List<Category> categories = categoryRepository.findAll();
        if (categories.isEmpty()) {
            return;
        }

        // Gán category mặc định cho sản phẩm cũ chưa có category_id nếu cần
        List<Product> existingProducts = productRepository.findAll();
        Category defaultCategory = categories.get(0);
        for (Product p : existingProducts) {
            if (p.getCategory() == null) {
                p.setCategory(defaultCategory);
                productRepository.save(p);
            }
        }

        // Seed thêm dữ liệu mẫu nếu bảng products còn ít dữ liệu
        if (productRepository.count() < 3) {
            Category cat1 = categories.get(0);
            Category cat2 = categories.size() > 1 ? categories.get(1) : cat1;
            Category cat3 = categories.size() > 2 ? categories.get(2) : cat1;

            productRepository.saveAll(List.of(
                    Product.builder()
                            .name("Laptop Dell XPS 15")
                            .price(new BigDecimal("35900000.00"))
                            .quantity(10)
                            .description("Laptop mỏng nhẹ hiệu năng cao cho lập trình viên")
                            .images("https://images.unsplash.com/photo-1593642632559-0c6d3fc62b89?w=500")
                            .createdAt(LocalDateTime.now())
                            .category(cat1)
                            .build(),
                    Product.builder()
                            .name("Bàn phím cơ Keychron K2")
                            .price(new BigDecimal("1850000.00"))
                            .quantity(25)
                            .description("Bàn phím cơ không dây Bluetooth 75%")
                            .images("https://images.unsplash.com/photo-1587829741301-dc798b83add3?w=500")
                            .createdAt(LocalDateTime.now())
                            .category(cat1)
                            .build(),
                    Product.builder()
                            .name("Tai nghe Sony WH-1000XM5")
                            .price(new BigDecimal("7490000.00"))
                            .quantity(15)
                            .description("Tai nghe chống ồn chủ động cao cấp")
                            .images("https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=500")
                            .createdAt(LocalDateTime.now())
                            .category(cat2)
                            .build(),
                    Product.builder()
                            .name("Sách Spring Boot Thực Chiến")
                            .price(new BigDecimal("295000.00"))
                            .quantity(50)
                            .description("Tài liệu hướng dẫn RESTful API, Swagger và GraphQL")
                            .images("https://images.unsplash.com/photo-1532012197267-da84d127e765?w=500")
                            .createdAt(LocalDateTime.now())
                            .category(cat3)
                            .build()
            ));
        }
    }
}
