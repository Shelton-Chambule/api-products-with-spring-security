package project.product.spring.security.controller;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import project.product.spring.security.dto.request.CategoryRequest;
import project.product.spring.security.dto.response.CategoryResponse;
import project.product.spring.security.dto.response.ProductResponse;
import project.product.spring.security.entity.Category;
import project.product.spring.security.services.CategoryService;
import tools.jackson.databind.ObjectMapper;
import org.springframework.test.web.servlet.request.AbstractMockHttpServletRequestBuilder;

import java.util.List;

import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
class CategoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CategoryService categoryService;

    @Autowired
    private ObjectMapper objectMapper;

    private CategoryResponse categoryResponse;

    private CategoryRequest categoryRequest;

    @BeforeEach
    void setUp() {

        categoryResponse = new CategoryResponse(1L, "Alimentary");

        categoryRequest = new CategoryRequest("Alimentary");

    }

    @Test
    @DisplayName("Should find by id category when id exist")
    void shouldFindByIdCategory() throws Exception {

        when(categoryService.findById(1L)).thenReturn(categoryResponse);

        mockMvc.perform(get("/categorys/{id}", 1))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1)));


        verify(categoryService, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Should delete category with id exist")
    void shouldDeleteCategory() throws Exception {

        mockMvc.perform(delete("/categorys/{categoryId}", 1))
                .andExpect(status().isNoContent());

        verify(categoryService, times(1)).deleteCategory(1L);

    }

    @Test
    @DisplayName("Should create category successfully")
    void shouldCreateCategory() throws Exception {

        when(categoryService.createCategory(any(CategoryRequest.class))).thenReturn(categoryResponse);

        mockMvc.perform(post("/categorys/createCategory")
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(objectMapper.writeValueAsString(categoryRequest)))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", is(1)));

        verify(categoryService, times(1)).createCategory(any(CategoryRequest.class));

    }

    @Test @DisplayName("Should update category with id exist")
    void shouldUpdateCategory() throws Exception {

        when(categoryService.update(1L, categoryRequest)).thenReturn(categoryResponse);

        mockMvc.perform(put("/categorys/1")
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .content(objectMapper.writeValueAsString(categoryRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(jsonPath("$.id", is(1)));

        verify(categoryService, times(1)).update(1L, categoryRequest);
    }


    @Test @DisplayName("Should bad request for ")
    void shouldNotUpdate() throws Exception {

        CategoryRequest categoryRequest = new CategoryRequest("");

        mockMvc.perform(put("/categorys/{id}", 1L)
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .content(objectMapper.writeValueAsString(categoryRequest)))
                .andExpect(status().isBadRequest());

        verify(categoryService, times(0)).update(any(),any());

    }

    @Test @DisplayName("Should find all products with page")
    void shouldFindAllCategorys() throws Exception {

        Pageable pageable = PageRequest.of(0,20);

        CategoryResponse categoryResponse = new CategoryResponse(1L,"Alimentary");

        List<CategoryResponse> categoryResponsesList = List.of(categoryResponse);

        Page<CategoryResponse> categoryResponsePage = new PageImpl<>(categoryResponsesList, pageable, categoryResponsesList.size());

        when(categoryService.findAll(pageable)).thenReturn(categoryResponsePage);

        mockMvc.perform(get("/categorys/findAll"))
                .andExpect(status().isOk());

        verify(categoryService, times(1)).findAll(pageable);
    }

}