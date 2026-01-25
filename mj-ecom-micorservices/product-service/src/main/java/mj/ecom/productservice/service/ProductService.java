package mj.ecom.productservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mj.ecom.productservice.dto.ProductRequest;
import mj.ecom.productservice.dto.ProductResponse;
import mj.ecom.productservice.model.Product;
import mj.ecom.productservice.repository.ProductRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    public ProductResponse createProduct(ProductRequest productRequest) {
        Product product = new Product();
        updateProductFromRequest(product, productRequest);
        Product savedProduct = productRepository.save(product);
        return mapToProductResponse(savedProduct);
    }

    private ProductResponse mapToProductResponse(Product savedProduct) {
        ProductResponse response = new ProductResponse();
        response.setId(savedProduct.getId());
        response.setName(savedProduct.getName());
        response.setActive(savedProduct.getActive());
        response.setCategory(savedProduct.getCategory());
        response.setDescription(savedProduct.getDescription());
        response.setPrice(savedProduct.getPrice());
        response.setImageUrl(savedProduct.getImageUrl());
        response.setStockQuantity(savedProduct.getStockQuantity());
        return response;
    }

    private void updateProductFromRequest(Product product, ProductRequest productRequest) {
        product.setName(productRequest.getName());
        product.setCategory(productRequest.getCategory());
        product.setDescription(productRequest.getDescription());
        product.setPrice(productRequest.getPrice());
        product.setImageUrl(productRequest.getImageUrl());
        product.setStockQuantity(productRequest.getStockQuantity());
    }

    private void patchProductFromRequest(Product product, int quantity, String transaction) {
        if (transaction.equals("reduceStock")) product.setStockQuantity(product.getStockQuantity() - quantity);
        else product.setStockQuantity(product.getStockQuantity() + quantity);
    }

    @CacheEvict(value = "productById", key = "#id")
    public Optional<ProductResponse> updateProduct(String id, ProductRequest productRequest) {
        return productRepository.findById(id)
                .map(existingProduct -> {
                    updateProductFromRequest(existingProduct, productRequest);
                    Product savedProduct = productRepository.save(existingProduct);
                    return mapToProductResponse(savedProduct);
                });
    }

    // For cache of all products list
    @Cacheable(value = "productList", key = "'all'")
    public List<ProductResponse> getAllProducts() {
        log.info("Getting all products from database");
        return productRepository.findByActiveTrue().stream()
                .map(this::mapToProductResponse)
                .toList();
    }

    @CacheEvict(value = "products", key = "#id")
    public boolean deleteProduct(String id) {
        return productRepository.findById(id)
                .map(product -> {
                    product.setActive(false);
                    productRepository.save(product);
                    return true;
                }).orElse(false);
    }

    public List<ProductResponse> searchProducts(String keyword) {
        String regex = ".*" + Pattern.quote(keyword) + ".*"; // Escapes special regex characters
        return productRepository.findByActiveTrueAndStockQuantityGreaterThanAndNameRegexIgnoreCase(0, regex).stream()
                .map(this::mapToProductResponse)
                .toList();
    }

    // For cache of single product by id
    @Cacheable(value = "productById", key = "#id")
    public Optional<ProductResponse> getAllProductById(String id) {
        return productRepository.findByIdAndActiveTrue(id)
                .map(this::mapToProductResponse);
    }

    @CacheEvict(value = {"productById", "productList"}, key = "#productId")
    public Optional<String> reduceStock(String productId, int quantity) {
        return productRepository.findById(productId)
                .map(existingProduct -> {
                    patchProductFromRequest(existingProduct, quantity, "reduceStock");
                    Product savedProduct = productRepository.save(existingProduct);
                    return "Updated Quantity for product" + productId + " and total available quantity" + savedProduct.getStockQuantity();
                });
    }

    @Caching(evict = {
            @CacheEvict(value = "products", key = "#productId"),
            @CacheEvict(value = "products", key = "'all'")
    })
    public Optional<String> addStock(String productId, int quantity) {
        return productRepository.findById(productId)
                .map(existingProduct -> {
                    patchProductFromRequest(existingProduct, quantity, "addStock");
                    Product savedProduct = productRepository.save(existingProduct);
                    return "Updated Quantity for product" + productId + " and total available quantity" + savedProduct.getStockQuantity();
                });
    }
}
