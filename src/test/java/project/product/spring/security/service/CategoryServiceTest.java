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
import project.product.spring.security.dto.request.CategoryRequest;
import project.product.spring.security.dto.response.CategoryResponse;
import project.product.spring.security.entity.Category;
import project.product.spring.security.exception.ResourceNotFound;
import project.product.spring.security.mapper.CategoryMapper;
import project.product.spring.security.repository.CategoryRepository;
import project.product.spring.security.service.CategoryService;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CategoryServiceTest {


    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private CategoryService categoryService;

    @Mock
    private CategoryMapper categoryMapper;

    @Mock
    private CategoryRequest categoryRequest;

    @Mock
    private CategoryResponse categoryResponse;

    @BeforeEach
    void setUp(){
            categoryRequest = new CategoryRequest("Food");
            categoryResponse = new CategoryResponse(1L, "Food");
    }

    @Test
    void create_should_createCategorySuccessfully(){

        Category entity = new Category();
        entity.setName(categoryRequest.name());

        Category saveCategory = new Category();
        saveCategory.setId(1L);
        saveCategory.setName("Food");

        when(categoryMapper.toEntity(categoryRequest)).thenReturn(entity);
        when(categoryRepository.save(entity)).thenReturn(saveCategory);
        when(categoryMapper.toResponse(saveCategory)).thenReturn(categoryResponse);

        CategoryResponse result  = categoryService.createCategory(categoryRequest);

        assertEquals(1L,result.getId());
        assertEquals("Food", result.getName());

        verify(categoryRepository, times(1)).save(entity);

    }

    @Test
    void find_should_findById_when_categoryIdExists(){

        CategoryResponse response = new CategoryResponse(1L, "Food");
        Category categoryExist  = new Category(1L,"Food");

        when(categoryRepository.findById(1L)).thenReturn(Optional.of(categoryExist));
        when(categoryMapper.toResponse(categoryExist)).thenReturn(response);

        CategoryResponse result = categoryService.findById(1L);

        assertEquals(1L, result.getId());
        assertEquals("Food", result.getName());

        verify(categoryRepository, times(1)).findById(1L);
    }

    @Test
    void find_should_notFind_when_categoryIdNotExists(){

        long categoryIdNotExist = 4L;

        when(categoryRepository.findById(categoryIdNotExist)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFound.class, (() -> categoryService.findById(categoryIdNotExist)));

        verify(categoryRepository, times(1)).findById(categoryIdNotExist);
    }

    @Test
    void  delete_should_delete_when_categoryIdExists(){

        Category categoryExist = new Category();
        categoryExist.setId(1L);
        categoryExist.setName("Food");

        when(categoryRepository.findById(1L)).thenReturn(Optional.of(categoryExist));

        assertDoesNotThrow((() -> categoryService.deleteCategory(1L)));
        assertEquals(1L, categoryExist.getId());
        verify(categoryRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("Should throw exception delete category with id invalid or not exists")
    void delete_should_notDelete_when_categoryIdNotExists(){

        Category categoryExist = new Category();
        categoryExist.setId(1L);
        categoryExist.setName("Food");

        long  categoryIdNotExist =  4L;

        when(categoryRepository.findById(4L)).thenReturn(Optional.of(categoryExist));

        doThrow(new ResourceNotFound(categoryIdNotExist)).when(categoryRepository).deleteById(categoryIdNotExist);

        assertThrows(ResourceNotFound.class, (() -> categoryService.deleteCategory(categoryIdNotExist)));

        verify(categoryRepository, times(1)).deleteById(categoryIdNotExist);
    }

    @Test
    @DisplayName("Should find all products with page")
    void shouldFindAllProducts(){

        Pageable pageable = PageRequest.of(0,5);

        Category category = new Category(1L,"Alimentary");

        List<Category> categoryList = List.of(category);

        Page<Category> categoryPage = new PageImpl<>(categoryList, pageable, categoryList.size());

        CategoryResponse response = new CategoryResponse(1L,"Alimentary");

        when(categoryRepository.findAll(pageable)).thenReturn(categoryPage);
        when(categoryMapper.toResponse(category)).thenReturn(response);

        Page<CategoryResponse> categoryResponses = categoryService.findAll(pageable);


        assertEquals(1, categoryResponses.getTotalElements());
        assertEquals(1,categoryResponses.getContent().size());
        assertEquals(1, categoryResponses.getContent().get(0).getId());

        verify(categoryRepository, times(1)).findAll(pageable);

    }
}
