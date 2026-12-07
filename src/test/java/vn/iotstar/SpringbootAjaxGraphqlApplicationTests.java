package vn.iotstar;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import vn.iotstar.entity.Category;
import vn.iotstar.entity.Product;
import vn.iotstar.service.ICategoryService;
import vn.iotstar.service.IProductService;

@SpringBootTest
@AutoConfigureMockMvc
class SpringbootAjaxGraphqlApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ICategoryService categoryService;

    @Autowired
    private IProductService productService;

    @Test
    void testViewsRestApisAndGraphQL() throws Exception {
        // 1. Verify all Thymeleaf views render 200 OK
        mockMvc.perform(get("/")).andExpect(status().isOk());
        mockMvc.perform(get("/rest/categories")).andExpect(status().isOk());
        mockMvc.perform(get("/rest/products")).andExpect(status().isOk());
        mockMvc.perform(get("/graphql/categories")).andExpect(status().isOk());
        mockMvc.perform(get("/graphql/products")).andExpect(status().isOk());

        // 2. Test REST Category & Product CRUD (Mục 4)
        MockMultipartFile icon = new MockMultipartFile("icon", "c.png", "image/png", "data".getBytes());
        mockMvc.perform(multipart("/api/category/addCategory")
                        .file(icon)
                        .param("categoryName", "Máy ảnh"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(true));

        Category camCat = categoryService.findByCategoryName("Máy ảnh").orElseThrow();

        MockMultipartFile prodImg = new MockMultipartFile("imageFile", "p.png", "image/png", "img".getBytes());
        mockMvc.perform(multipart("/api/product/addProduct")
                        .file(prodImg)
                        .param("productName", "Sony A7 IV")
                        .param("unitPrice", "55000000")
                        .param("discount", "5")
                        .param("quantity", "3")
                        .param("description", "Full-frame mirrorless")
                        .param("categoryId", camCat.getCategoryId().toString())
                        .param("status", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(true))
                .andExpect(jsonPath("$.body.productName").value("Sony A7 IV"));

        Product camProd = productService.findByProductName("Sony A7 IV").orElseThrow();

        mockMvc.perform(delete("/api/product/deleteProduct").param("productId", camProd.getProductId().toString()))
                .andExpect(status().isOk());
        mockMvc.perform(delete("/api/category/deleteCategory").param("categoryId", camCat.getCategoryId().toString()))
                .andExpect(status().isOk());

        // 3. Test GraphQL Queries: productsByPriceAsc & productsByCategory & pagination (Mục 5)
        String priceAscQuery = "{\"query\":\"{ productsByPriceAsc { productId productName unitPrice } }\"}";
        mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(priceAscQuery))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.productsByPriceAsc[0].unitPrice").value(320000.0));

        Category phoneCat = categoryService.findByCategoryName("Điện thoại").orElseThrow();
        String byCatQuery = "{\"query\":\"query($cid: ID!){ productsByCategory(categoryId: $cid) { productName } }\",\"variables\":{\"cid\":" + phoneCat.getCategoryId() + "}}";
        mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(byCatQuery))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.productsByCategory.length()").value(2));

        String pageQuery = "{\"query\":\"{ productsPage(keyword: \\\"Laptop\\\", page: 0, size: 5) { totalElements content { productName } } }\"}";
        mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(pageQuery))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.productsPage.totalElements").value(1));

        // 4. Test GraphQL Mutation: createCategory + deleteCategory
        String createCatMutation = "{\"query\":\"mutation { createCategory(input: { categoryName: \\\"Đồng hồ\\\" }) { categoryId categoryName } }\"}";
        mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createCatMutation))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.createCategory.categoryName").value("Đồng hồ"));

        Category watchCat = categoryService.findByCategoryName("Đồng hồ").orElseThrow();
        String deleteCatMutation = "{\"query\":\"mutation($id: ID!){ deleteCategory(id: $id) }\",\"variables\":{\"id\":" + watchCat.getCategoryId() + "}}";
        mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(deleteCatMutation))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.deleteCategory").value(true));

        assertThat(categoryService.findById(watchCat.getCategoryId())).isEmpty();
    }
}
