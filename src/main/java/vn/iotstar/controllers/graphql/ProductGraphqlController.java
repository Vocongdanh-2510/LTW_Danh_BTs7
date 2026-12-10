package vn.iotstar.controllers.graphql;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;
import vn.iotstar.dto.ProductInput;
import vn.iotstar.dto.ProductPageDTO;
import vn.iotstar.entity.Product;
import vn.iotstar.services.ProductService;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class ProductGraphqlController {

    private final ProductService productService;

    @QueryMapping
    public List<Product> productsOrderByPriceAsc() {
        return productService.findAllOrderByPriceAsc();
    }

    @QueryMapping
    public List<Product> productsByCategory(@Argument Integer categoryId) {
        return productService.findByCategoryId(categoryId);
    }

    @QueryMapping
    public List<Product> allProducts() {
        return productService.findAll();
    }

    @QueryMapping
    public Product productById(@Argument Long id) {
        return productService.findById(id);
    }

    @QueryMapping
    public ProductPageDTO productsPage(
            @Argument String keyword,
            @Argument Integer categoryId,
            @Argument Integer page,
            @Argument Integer size) {
        int p = page != null ? page : 0;
        int s = size != null ? size : 5;
        Page<Product> pageData = productService.findPage(
                keyword,
                categoryId,
                PageRequest.of(p, s, Sort.by(Sort.Direction.DESC, "id"))
        );
        return ProductPageDTO.builder()
                .content(pageData.getContent())
                .totalElements(pageData.getTotalElements())
                .totalPages(pageData.getTotalPages())
                .number(pageData.getNumber())
                .size(pageData.getSize())
                .first(pageData.isFirst())
                .last(pageData.isLast())
                .build();
    }

    @MutationMapping
    public Product createProduct(@Argument ProductInput input) {
        return productService.create(input);
    }

    @MutationMapping
    public Product updateProduct(@Argument Long id, @Argument ProductInput input) {
        return productService.update(id, input);
    }

    @MutationMapping
    public Boolean deleteProduct(@Argument Long id) {
        return productService.deleteById(id);
    }
}
