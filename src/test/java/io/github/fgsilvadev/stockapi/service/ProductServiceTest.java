package io.github.fgsilvadev.stockapi.service;

import io.github.fgsilvadev.stockapi.dto.ProductRequest;
import io.github.fgsilvadev.stockapi.dto.ProductResponse;
import io.github.fgsilvadev.stockapi.dto.StockAdjustmentRequest;
import io.github.fgsilvadev.stockapi.entity.Product;
import io.github.fgsilvadev.stockapi.exception.DuplicateSkuException;
import io.github.fgsilvadev.stockapi.exception.InsufficientStockException;
import io.github.fgsilvadev.stockapi.exception.ProductNotFoundException;
import io.github.fgsilvadev.stockapi.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

// import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository repository;

    @InjectMocks
    private ProductService service;

    private Product keyboard;

    @BeforeEach
    void setUp() {
        keyboard = productWithId(1L, "Keyboard", "SKU-001", "199.90", 10);
    }

    private Product productWithId(Long id, String name, String sku, String price, int quantity) {
        Product product = new Product(name, sku, new BigDecimal(price), quantity);
        ReflectionTestUtils.setField(product, "id", id);
        return product;
    }

    @Test
    @DisplayName("create saves the product when the SKU is free")
    void createSavesProductWhenSkuIsFree() {
        ProductRequest request = new ProductRequest("Keyboard", "SKU-001", new BigDecimal("199.90"), 10);
        when(repository.existsBySku("SKU-001")).thenReturn(false);
        when(repository.save(any(Product.class))).thenReturn(keyboard);
        ProductResponse response = service.create(request);
        ArgumentCaptor<Product> captor = ArgumentCaptor.forClass(Product.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getName()).isEqualTo("Keyboard");
        assertThat(captor.getValue().getSku()).isEqualTo("SKU-001");
        assertThat(response.id()).isEqualTo(1L);
    }

    @Test
    @DisplayName("create throws when the SKU already exists")
    void createThrowsWhenSkuAlreadyExists() {
        ProductRequest request = new ProductRequest("Keyboard", "SKU-001", new BigDecimal("199.90"), 10);
        when(repository.existsBySku("SKU-001")).thenReturn(true);
        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(DuplicateSkuException.class)
                .hasMessageContaining("SKU-001");
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("findAll returns every product as a response")
    void findAllReturnsAllProducts() {
        Product mouse = productWithId(2L, "Mouse", "SKU-002", "89.90", 5);
        when(repository.findAll()).thenReturn(List.of(keyboard, mouse));
        List<ProductResponse> result = service.findAll();
        assertThat(result).hasSize(2);
        assertThat(result).extracting(ProductResponse::name)
                .containsExactly("Keyboard", "Mouse");
    }

    @Test
    @DisplayName("findById returns the product when it exists")
    void findByIdReturnsProductWhenItExists() {
        when(repository.findById(1L)).thenReturn(Optional.of(keyboard));
        ProductResponse response = service.findById(1L);
        assertThat(response.name()).isEqualTo("Keyboard");
        assertThat(response.quantity()).isEqualTo(10);
    }

    @Test
    @DisplayName("findById throws when the product does not exist")
    void findByIdThrowsWhenProductDoesNotExist() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.findById(99L))
                .isInstanceOf(ProductNotFoundException.class)
                .hasMessageContaining("99");
    }
}
