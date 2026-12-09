package project.product.spring.security.dto.request;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import project.product.spring.security.entity.Product;

public record ProductRequest(
        @NotBlank(message = "Required filed") String name,
        @NotNull(message = "Required filed") Double price,
        @NotNull(message = "Required filed") Long categoryId
) {
    public ProductRequest(Product product) {
        this(product.getName(), product.getPrice(), product.getCategory().getId());
    }
}