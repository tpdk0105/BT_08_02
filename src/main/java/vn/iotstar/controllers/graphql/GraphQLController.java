package vn.iotstar.controllers.graphql;

import java.util.Date;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import lombok.RequiredArgsConstructor;
import vn.iotstar.entity.Category;
import vn.iotstar.entity.Product;
import vn.iotstar.model.CategoryInput;
import vn.iotstar.model.PageResult;
import vn.iotstar.model.ProductInput;
import vn.iotstar.service.ICategoryService;
import vn.iotstar.service.IProductService;

@Controller
@RequiredArgsConstructor
public class GraphQLController {

    private final ICategoryService categoryService;
    private final IProductService productService;

    // =====================================================
    // QUERIES - HOME
    // =====================================================
    @QueryMapping
    public List<Product> productsByPriceAsc() {
        return productService.findAllOrderByUnitPriceAsc();
    }

    @QueryMapping
    public List<Product> productsByCategory(@Argument Long categoryId) {
        return productService.findByCategoryId(categoryId);
    }

    // =====================================================
    // QUERIES - CATEGORY (LIST / SEARCH / PAGINATION)
    // =====================================================
    @QueryMapping
    public List<Category> categories() {
        return categoryService.findAll(Sort.by("categoryId").descending());
    }

    @QueryMapping
    public Category categoryById(@Argument Long id) {
        return categoryService.findById(id).orElse(null);
    }

    @QueryMapping
    public PageResult<Category> categoriesPage(
            @Argument String keyword,
            @Argument Integer page,
            @Argument Integer size) {

        int p = (page == null || page < 0) ? 0 : page;
        int s = (size == null || size <= 0) ? 5 : size;
        Pageable pageable = PageRequest.of(p, s, Sort.by("categoryId").descending());

        Page<Category> result = (keyword == null || keyword.isBlank())
                ? categoryService.findAll(pageable)
                : categoryService.findByCategoryNameContaining(keyword.trim(), pageable);

        return new PageResult<>(
                result.getContent(),
                result.getTotalElements(),
                result.getTotalPages(),
                result.getNumber(),
                result.getSize()
        );
    }

    // =====================================================
    // QUERIES - PRODUCT (SEARCH / PAGINATION)
    // =====================================================
    @QueryMapping
    public Product productById(@Argument Long id) {
        return productService.findById(id).orElse(null);
    }

    @QueryMapping
    public PageResult<Product> productsPage(
            @Argument String keyword,
            @Argument Integer page,
            @Argument Integer size) {

        int p = (page == null || page < 0) ? 0 : page;
        int s = (size == null || size <= 0) ? 5 : size;
        Pageable pageable = PageRequest.of(p, s, Sort.by("productId").descending());

        Page<Product> result = (keyword == null || keyword.isBlank())
                ? productService.findAll(pageable)
                : productService.findByProductNameContaining(keyword.trim(), pageable);

        return new PageResult<>(
                result.getContent(),
                result.getTotalElements(),
                result.getTotalPages(),
                result.getNumber(),
                result.getSize()
        );
    }

    // =====================================================
    // MUTATIONS - CATEGORY CRUD
    // =====================================================
    @MutationMapping
    public Category createCategory(@Argument CategoryInput input) {
        Category category = new Category();
        category.setCategoryName(input.getCategoryName());
        category.setIcon(input.getIcon());
        return categoryService.save(category);
    }

    @MutationMapping
    public Category updateCategory(@Argument Long id, @Argument CategoryInput input) {
        Category existing = categoryService.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Category: " + id));
        existing.setCategoryName(input.getCategoryName());
        if (input.getIcon() != null) {
            existing.setIcon(input.getIcon());
        }
        return categoryService.save(existing);
    }

    @MutationMapping
    public Boolean deleteCategory(@Argument Long id) {
        if (categoryService.findById(id).isEmpty()) {
            return false;
        }
        categoryService.deleteById(id);
        return true;
    }

    // =====================================================
    // MUTATIONS - PRODUCT CRUD
    // =====================================================
    @MutationMapping
    public Product createProduct(@Argument ProductInput input) {
        Category category = categoryService.findById(input.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Category: " + input.getCategoryId()));

        Product product = new Product();
        product.setProductName(input.getProductName());
        product.setQuantity(input.getQuantity() != null ? input.getQuantity() : 0);
        product.setUnitPrice(input.getUnitPrice() != null ? input.getUnitPrice() : 0.0);
        product.setImages(input.getImages());
        product.setDescription(input.getDescription() != null ? input.getDescription() : "");
        product.setDiscount(input.getDiscount() != null ? input.getDiscount() : 0.0);
        product.setStatus(input.getStatus() != null ? input.getStatus().shortValue() : (short) 1);
        product.setCreateDate(new Date());
        product.setCategory(category);
        return productService.save(product);
    }

    @MutationMapping
    public Product updateProduct(@Argument Long id, @Argument ProductInput input) {
        Product existing = productService.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Product: " + id));
        Category category = categoryService.findById(input.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Category: " + input.getCategoryId()));

        existing.setProductName(input.getProductName());
        existing.setQuantity(input.getQuantity() != null ? input.getQuantity() : existing.getQuantity());
        existing.setUnitPrice(input.getUnitPrice() != null ? input.getUnitPrice() : existing.getUnitPrice());
        if (input.getImages() != null) {
            existing.setImages(input.getImages());
        }
        existing.setDescription(input.getDescription() != null ? input.getDescription() : "");
        existing.setDiscount(input.getDiscount() != null ? input.getDiscount() : 0.0);
        existing.setStatus(input.getStatus() != null ? input.getStatus().shortValue() : (short) 1);
        existing.setCategory(category);
        return productService.save(existing);
    }

    @MutationMapping
    public Boolean deleteProduct(@Argument Long id) {
        if (productService.findById(id).isEmpty()) {
            return false;
        }
        productService.deleteById(id);
        return true;
    }
}
