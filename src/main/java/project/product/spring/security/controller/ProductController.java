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
import project.product.spring.security.dto.request.ProductRequest;
import project.product.spring.security.dto.response.ProductResponse;
import project.product.spring.security.services.ProductService;

@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
@Slf4j
public class ProductController {

    private final ProductService productServices;

    @PostMapping("/saveProduct")
    public ResponseEntity<ProductResponse> saveProduct(@RequestBody @Valid ProductRequest productRequest) {
        log.info("POST /products/saveProduct - name '{}'", productRequest.name());
        return ResponseEntity.status(HttpStatus.CREATED).body(productServices.createProduct(productRequest));
    }

    @GetMapping("/findAll")
    public ResponseEntity<Page<ProductResponse>> getAllProduct(Pageable pageable){
        log.debug("GET /products/findAll - page {}", pageable.getPageNumber());
        return ResponseEntity.status(HttpStatus.CREATED).body(productServices.findAllProduct(pageable));
    }

    @PutMapping(value = "/{productId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public  ResponseEntity<ProductResponse> updateProduct(@PathVariable  Long productId,  @RequestBody @Valid  ProductRequest productRequest){
        log.info("PUT /products/{} - name '{}'", productId, productRequest.name());
        return ResponseEntity.ok().body( productServices.updateProduct(productId,productRequest));
    }

    @GetMapping(value = "/{productId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public  ResponseEntity<ProductResponse> getOneProduct(@PathVariable Long productId){
        log.debug("GET /products/{}", productId);
        return ResponseEntity.status(HttpStatus.OK).body(productServices.findByIdProduct(productId));
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity<Void> delete(@PathVariable Long productId){
        log.info("DELETE /products/{}", productId);
        productServices.deleteProduct(productId);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}