package project.product.spring.security.controller;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import project.product.spring.security.dto.request.CategoryRequest;
import project.product.spring.security.dto.response.CategoryResponse;
import project.product.spring.security.services.CategoryService;

@RestController
@RequestMapping("/categorys")
@Slf4j
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @PostMapping(value = "/createCategory", produces = MediaType.APPLICATION_JSON_VALUE, consumes =  MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<CategoryResponse> createCategory(@RequestBody @Valid CategoryRequest categoryRequest) {
        log.info("POST /category/createCategory - name '{}'", categoryRequest.name());
        return ResponseEntity.status(HttpStatus.CREATED).body(categoryService.createCategory(categoryRequest));
    }

    @GetMapping("/findAll")
    public  ResponseEntity<Page<CategoryResponse>> getAllCategory(Pageable pageable){
        log.debug("GET /category/findAll - page {}", pageable.getPageNumber());
        return ResponseEntity.status(HttpStatus.OK).body( categoryService.findAll(pageable));
    }

    @GetMapping("/{categoryId}")
    public  ResponseEntity<CategoryResponse> getOneCategory(@PathVariable Long categoryId){
        log.debug("GET /category/{} ", categoryId);
        return ResponseEntity.status(HttpStatus.OK).body(categoryService.findById(categoryId));
    }

    @PutMapping("/{categoryId}")
    public  ResponseEntity<CategoryResponse> updateCategory(@PathVariable  Long categoryId, @Valid @RequestBody  CategoryRequest categoryRequest){
        log.info("PUT /category/{} - name '{}'", categoryId, categoryRequest.name());
        return ResponseEntity.status(HttpStatus.OK).body(categoryService.update(categoryId,categoryRequest));
    }

    @DeleteMapping("/{categoryId}")
    public ResponseEntity<Void> deleteOneCategory(@PathVariable Long categoryId){
        log.info("DELETE /category/{}", categoryId);
        categoryService.deleteCategory(categoryId);
        return ResponseEntity.noContent().build();
    }
}