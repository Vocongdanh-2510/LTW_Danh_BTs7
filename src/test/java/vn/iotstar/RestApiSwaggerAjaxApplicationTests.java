package vn.iotstar;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class RestApiSwaggerAjaxApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void contextLoadsAndEndpointsWork() throws Exception {
        // Thymeleaf views
        mockMvc.perform(get("/")).andExpect(status().isOk());
        mockMvc.perform(get("/categories")).andExpect(status().isOk());
        mockMvc.perform(get("/products")).andExpect(status().isOk());

        // Swagger 3 OpenAPI docs
        mockMvc.perform(get("/v3/api-docs")).andExpect(status().isOk());

        // Category & Product REST APIs
        mockMvc.perform(get("/api/category"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(true));

        mockMvc.perform(get("/api/category/page"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(true));

        mockMvc.perform(get("/api/product"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(true));

        mockMvc.perform(get("/api/product/page"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(true));
    }
}
