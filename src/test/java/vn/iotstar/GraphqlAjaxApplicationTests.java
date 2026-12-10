package vn.iotstar;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class GraphqlAjaxApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void graphQlQueriesAndPagesWork() throws Exception {
        // 1. Test Thymeleaf views load
        mockMvc.perform(get("/")).andExpect(status().isOk());
        mockMvc.perform(get("/categories")).andExpect(status().isOk());
        mockMvc.perform(get("/products")).andExpect(status().isOk());

        // 2. Test GraphQL productsOrderByPriceAsc
        String priceAscPayload = """
                {
                  "query": "query { productsOrderByPriceAsc { id name price } }"
                }
                """;
        mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(priceAscPayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errors").doesNotExist())
                .andExpect(jsonPath("$.data.productsOrderByPriceAsc").isArray());

        // 3. Test GraphQL categoriesPage & productsPage
        String pagePayload = """
                {
                  "query": "query { categoriesPage(keyword: \\"\\", page: 0, size: 5) { totalElements content { categoryId categoryname } } productsPage(keyword: \\"\\", page: 0, size: 5) { totalElements content { id name } } }"
                }
                """;
        mockMvc.perform(post("/graphql")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(pagePayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.errors").doesNotExist())
                .andExpect(jsonPath("$.data.categoriesPage.content").isArray())
                .andExpect(jsonPath("$.data.productsPage.content").isArray());
    }
}
