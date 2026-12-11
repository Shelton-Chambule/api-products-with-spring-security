package project.product.spring.security.service;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import project.product.spring.security.dto.request.ProductRequest;
import project.product.spring.security.dto.response.ProductResponse;
import project.product.spring.security.entity.Category;
import project.product.spring.security.entity.Product;
import project.product.spring.security.exception.ResourceNotFound;
import project.product.spring.security.mapper.ProductMapper;
import project.product.spring.security.repository.CategoryRepository;
import project.product.spring.security.repository.ProductRepository;
import project.product.spring.security.service.ProductService;

import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    @Mock
    private ProductMapper productMapper;

    @Mock
    private ProductRequest productRequest;

    @Mock
    private Product savedProduct;

    @Mock
    private Product entity;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private ProductResponse productResponse;

    @Mock
    private Category category;

    @BeforeEach
    void setUp(){

        category = new Category(1L, "Alimentary");

        productRequest = new ProductRequest("Rice",200.0, 1L);

        productResponse = new ProductResponse(1L,"Rice",200.0, 1L);

        entity = new Product(1L,"Rice",200.0,category);

        savedProduct = new Product();
        savedProduct.setId(1L);
        savedProduct.setName("Rice");
        savedProduct.setPrice(200.0);


    }


    @Test
    void create_should_createProductSuccessfully(){

        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(productMapper.toEntity(productRequest)).thenReturn(entity);
        when(productRepository.save(entity)).thenReturn(savedProduct);
        when(productMapper.toResponse(savedProduct)).thenReturn(productResponse);

        ProductResponse result = productService.createProduct(productRequest);

        assertEquals(1L, result.getId());
        assertEquals("Rice", result.getName());
        assertEquals(200.0, result.getPrice());
        assertEquals(1L, result.getCategoryId());

        verify(productRepository, times(1)).save(entity);

    }

    @Test
    void find_should_findById_when_ProductIdExists(){

        ProductResponse productResponse = new ProductResponse(1L,"Rice", 200.0, 2L);

        Product product = new Product();
        product.setId(1L);
        product.setName("Rice");
        product.setPrice(200.0);

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productMapper.toResponse(product)).thenReturn(productResponse);

        ProductResponse result = productService.findByIdProduct(1L);

        assertEquals(1L, result.getId());
        assertEquals("Rice", result.getName());
        assertEquals(200.0, result.getPrice());

        verify(productRepository, times(1)). findById(1L);
    }

    @Test
    void find_should_notFindById_when_productIdNotExists(){

        long productIdNotExists = 2L;

        when(productRepository.findById(productIdNotExists)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFound.class,(() -> productService.findByIdProduct(productIdNotExists)));

        verify(productRepository, times(1)).findById(productIdNotExists);
    }

    @Test
    void delete_should_deleteProduct_when_productIdExists(){

        Product product = new Product();
        product.setId(1L);
        product.setName("Rice");
        product.setPrice(200.0);

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        assertDoesNotThrow(() -> productService.deleteProduct(1L));

        assertEquals(1L, product.getId());
        verify(productRepository, times(1)).deleteById(1L);
    }

    @Test
    void should_notDeleteProduct_when_productIdNotExists(){

        Product product = new Product();
        product.setId(1L);
        product.setName("Rice");
        product.setPrice(200.0);

        long productIdNotExists = 4L;

        when(productRepository.findById(productIdNotExists)).thenReturn(Optional.of(product));

        doThrow(new ResourceNotFound(productIdNotExists)).when(productRepository).deleteById(productIdNotExists);

        assertThrows(ResourceNotFound.class, (() -> productService.deleteProduct(productIdNotExists)));

        verify(productRepository, times(1)).deleteById(productIdNotExists);
    }

    @Test
     void should_updateProduct_when_productIdExists(){

        Product productExisting = new Product();
        productExisting.setId(1L);
        productExisting.setName("Butter");
        productExisting.setPrice(250.0);

        ProductRequest update = new ProductRequest("Milk",600.0, 1L);

        when(productRepository.findById(productExisting.getId())).thenReturn(Optional.of(productExisting));
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(productRepository.save(any(Product.class))).thenAnswer(invocation ->  invocation.getArgument(0));

        ProductResponse result = productService.updateProduct(1L, update);

        assertEquals(1L,  result.getId());
        assertEquals("Milk", result.getName());
        assertEquals(600.0, result.getPrice());
        assertEquals(1L, result.getCategoryId());
        verify(productRepository, times(1)).save(productExisting);
     }

     @Test
     void update_should_ThrowException_when_productIdNotExists(){

        Product productNotExist = new Product();
        productNotExist.setId(4L);
        productNotExist.setName("Rice");
        productNotExist.setPrice(100.0);

         ProductRequest update = new ProductRequest("Milk", 600.0,1L);


        when(productRepository.findById(productNotExist.getId())).thenReturn(Optional.of(productNotExist));
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        doThrow(new ResourceNotFound(productNotExist.getId())).when(productRepository).save(productNotExist);

         assertThrows(ResourceNotFound.class, () -> productService.updateProduct(4L,update));

         verify(productRepository, times(1)).save(productNotExist);
     }

     @Test
     @DisplayName("Should find all products with page")
     void shouldFindAllProducts(){

        Category category = new Category(1L,"Alimentary");

         Pageable pageable = PageRequest.of(0,5);

         Product product = new Product(1L,"Rice",200.0, category);

         List<Product> productList = List.of(product);

         Page<Product> productPage = new PageImpl<>(productList, pageable, productList.size());

         ProductResponse response = new ProductResponse(1L,"Rice",200.0, 1L);

         when(productRepository.findAll(pageable)).thenReturn(productPage);
         when(productMapper.toResponse(product)).thenReturn(response);

         Page<ProductResponse> productResponse = productService.findAllProduct(pageable);
         assertEquals(1, productResponse.getTotalElements());
         assertEquals(1, productResponse.getContent().size());
         assertEquals(1, productResponse.getContent().get(0).getId())
         ;
         verify(productRepository, times(1)).findAll(pageable);

     }
}
