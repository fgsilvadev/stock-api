package io.github.fgsilvadev.stockapi.service;

import io.github.fgsilvadev.stockapi.dto.ProductRequest;
import io.github.fgsilvadev.stockapi.dto.ProductResponse;
import io.github.fgsilvadev.stockapi.dto.StockAdjustmentRequest;
import io.github.fgsilvadev.stockapi.entity.Product;
import io.github.fgsilvadev.stockapi.exception.DuplicateSkuException;
import io.github.fgsilvadev.stockapi.exception.InsufficientStockException;
import io.github.fgsilvadev.stockapi.exception.ProductNotFoundException;
import io.github.fgsilvadev.stockapi.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ProductService {

    private final ProductRepository repository;

    public ProductService(ProductRepository repository) {
        this.repository = repository;
    }

    public ProductResponse create(ProductRequest request) {
        if (repository.existsBySku(request.sku())) {
            throw new DuplicateSkuException(request.sku());
        }
        Product product = new Product(request.name(), request.sku(), request.price(), request.quantity());
        return ProductResponse.from(repository.save(product));
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> findAll() {
        return repository
                .findAll().stream()
                .map(ProductResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProductResponse findById(Long id) {
        return ProductResponse.from(getProduct(id));
    }

    public ProductResponse update(Long id, ProductRequest request) {
        Product product = getProduct(id);
        boolean skuUsedByAnother = repository.findBySku(request.sku())
                .filter(other -> !other.getId().equals(id))
                .isPresent();
        if (skuUsedByAnother) {
            throw new DuplicateSkuException(request.sku());
        }
        product.setName(request.name());
        product.setSku(request.sku());
        product.setPrice(request.price());
        product.setQuantity(request.quantity());
        return ProductResponse.from(product);
    }

    public void delete(Long id) {
        Product product = getProduct(id);
        repository.delete(product);
    }

    public ProductResponse adjustStock(Long id, StockAdjustmentRequest request) {
        Product product = getProduct(id);
        int newQuantity = product.getQuantity() + request.amount();
        if (newQuantity < 0) {
            throw new InsufficientStockException(product.getQuantity(), request.amount());
        }
        product.setQuantity(newQuantity);
        return ProductResponse.from(product);
    }

    private Product getProduct(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }
}
