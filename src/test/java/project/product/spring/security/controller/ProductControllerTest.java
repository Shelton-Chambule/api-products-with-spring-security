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
import project.product.spring.security.dto.request.ProductRequest;
import project.product.spring.security.dto.response.ProductResponse;
import project.product.spring.security.entity.Category;
import project.product.spring.security.entity.Product;
import project.product.spring.security.services.ProductService;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

import static net.bytebuddy.matcher.ElementMatchers.is;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
class ProductControllerTest {

    @MockitoBean
    private ProductService productService;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private ProductRequest productRequest;

    private ProductResponse productResponse;

    @BeforeEach
    void setUp() {

        productRequest = new ProductRequest("Rice",200.0, 1L);

        productResponse =  new ProductResponse(1L,"Rice", 200.0, 1L);
    }

    @Test
    @DisplayName("Should create product with successfully")
    void shouldCreateProduct() throws Exception {

        when(productService.createProduct(any(ProductRequest.class))).thenReturn(productResponse);

        mockMvc.perform(MockMvcRequestBuilders.post("/products/saveProduct")
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .content(objectMapper.writeValueAsString(productRequest)))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON_VALUE))
                .andExpect(status().isCreated());

        verify(productService, times(1)).createProduct(any(ProductRequest.class));
    }

    @Test
    @DisplayName("Should find by id product with id exists")
    void shouldFindByIdProduct() throws Exception {

        when(productService.findByIdProduct(1L)).thenReturn(productResponse);

        mockMvc.perform(get("/products/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON_VALUE));

        verify(productService, times(1)).findByIdProduct(1L);
    }

    @Test
    @DisplayName("Should delete product with id exist")
    void shouldDeleteProduct() throws Exception {

        mockMvc.perform(delete("/products/1"))
                .andExpect(status().isNoContent());

        verify(productService, times(1)).deleteProduct(1L);
    }

    @Test
    @DisplayName("Should update product with id")
    void shouldUpdateProduct() throws Exception {

        ProductRequest request = new ProductRequest("Rice", 200.0, 1L);

        ProductResponse response = new ProductResponse(1L, "Rice", 200.0, 1L);

        when(productService.updateProduct(1L , request)).thenReturn(response);

        mockMvc.perform(put("/products/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON_VALUE));

        verify(productService, times(1)).updateProduct(1L, request);
    }

        @Test
        @DisplayName("Should bad request for update")
        void shouldNotUpdate() throws Exception {
        ProductRequest request = new ProductRequest("",200.0,1L);

        mockMvc.perform(put("/products/{id}",1)
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(productService, times(0)).updateProduct(any(),any());

        }

        @Test
        @DisplayName("Should find all products with page")
        void shouldFindAllProducts() throws Exception {

            Pageable pageable = PageRequest.of(0,20);

            ProductResponse product  = new ProductResponse(1L,"Rice", 200.0,1L);

            List<ProductResponse> productResponses = List.of(product);

            Page<ProductResponse> productPage = new PageImpl<>(productResponses, pageable, productResponses.size());

            when(productService.findAllProduct(pageable)).thenReturn(productPage);

            mockMvc.perform(get("/products/findAll"))
                    .andExpect(status().isOk());

            verify(productService, times(1)).findAllProduct(pageable);

        }
}