package vn.iotstar;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import vn.iotstar.entity.Category;
import vn.iotstar.service.ICategoryService;

@SpringBootTest
@AutoConfigureMockMvc
class SpringbootApiCrudApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ICategoryService categoryService;

    @Test
    void testCategoryCrudApiAndSwagger3() throws Exception {
        // 1. Add Category with icon file
        MockMultipartFile iconFile = new MockMultipartFile(
                "icon", "cat.png", "image/png", "fake-icon".getBytes()
        );

        mockMvc.perform(multipart("/api/category/addCategory")
                        .file(iconFile)
                        .param("categoryName", "Quần Áo Trẻ Em"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(true))
                .andExpect(jsonPath("$.body.categoryName").value("Quần Áo Trẻ Em"));

        Category saved = categoryService.findByCategoryName("Quần Áo Trẻ Em").orElseThrow();
        assertThat(saved.getIcon()).isNotBlank();
        Path iconPath = Paths.get("target/test-uploads").resolve(saved.getIcon());
        assertThat(Files.exists(iconPath)).isTrue();

        // 2. Get All Categories
        mockMvc.perform(get("/api/category"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(true))
                .andExpect(jsonPath("$.body[0].categoryName").value("Quần Áo Trẻ Em"));

        // 3. Get Category by ID
        mockMvc.perform(post("/api/category/getCategory")
                        .param("id", saved.getCategoryId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(true))
                .andExpect(jsonPath("$.body.categoryId").value(saved.getCategoryId()));

        // 4. Update Category (PUT multipart without new icon -> keeps old icon)
        mockMvc.perform(multipart("/api/category/updateCategory")
                        .with(req -> {
                            req.setMethod("PUT");
                            return req;
                        })
                        .param("categoryId", saved.getCategoryId().toString())
                        .param("categoryName", "Quần Áo Trẻ Em 2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(true))
                .andExpect(jsonPath("$.body.categoryName").value("Quần Áo Trẻ Em 2"))
                .andExpect(jsonPath("$.body.icon").value(saved.getIcon()));

        // 5. Verify Swagger 3 OpenAPI docs & UI
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.openapi").exists())
                .andExpect(jsonPath("$.paths['/api/category']").exists())
                .andExpect(jsonPath("$.paths['/api/category/addCategory']").exists());

        mockMvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk());

        // 6. Delete Category
        mockMvc.perform(delete("/api/category/deleteCategory")
                        .param("categoryId", saved.getCategoryId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(true));

        assertThat(categoryService.findById(saved.getCategoryId())).isEmpty();
    }
}
