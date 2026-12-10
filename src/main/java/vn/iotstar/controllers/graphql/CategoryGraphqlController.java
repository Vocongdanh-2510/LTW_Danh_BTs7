package vn.iotstar.controllers.graphql;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;
import vn.iotstar.dto.CategoryInput;
import vn.iotstar.dto.CategoryPageDTO;
import vn.iotstar.entity.Category;
import vn.iotstar.entity.Product;
import vn.iotstar.services.CategoryService;
import vn.iotstar.services.ProductService;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class CategoryGraphqlController {

    private final CategoryService categoryService;
    private final ProductService productService;

    @QueryMapping
    public List<Category> allCategories() {
        return categoryService.findAll();
    }

    @QueryMapping
    public Category categoryById(@Argument Integer id) {
        return categoryService.findById(id);
    }

    @QueryMapping
    public CategoryPageDTO categoriesPage(
            @Argument String keyword,
            @Argument Integer page,
            @Argument Integer size) {
        int p = page != null ? page : 0;
        int s = size != null ? size : 5;
        Page<Category> pageData = categoryService.findPage(
                keyword,
                PageRequest.of(p, s, Sort.by(Sort.Direction.DESC, "categoryId"))
        );
        return CategoryPageDTO.builder()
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
    public Category createCategory(@Argument CategoryInput input) {
        return categoryService.create(input);
    }

    @MutationMapping
    public Category updateCategory(@Argument Integer id, @Argument CategoryInput input) {
        return categoryService.update(id, input);
    }

    @MutationMapping
    public Boolean deleteCategory(@Argument Integer id) {
        return categoryService.deleteById(id);
    }

    @SchemaMapping(typeName = "Category", field = "products")
    public List<Product> products(Category category) {
        return productService.findByCategoryId(category.getCategoryId());
    }
}
