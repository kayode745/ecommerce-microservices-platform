package com.example.productService.service;

import com.example.productService.entity.Product;
import com.example.productService.exception.ProductNotFoundException;
import com.example.productService.kafka.ProductEventProducer;
import com.example.productService.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    private static final Logger log = LoggerFactory.getLogger(ProductService.class);

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ProductEventProducer productEventProducer;

    @CachePut(value = "product", key = "#result.id")
    public Product saveProduct(Product product) {
        Product saved = productRepository.save(product);
        productEventProducer.sendMessage("product created: " + saved.getName());
        return saved;
    }

    public List<Product> getAll() {
        return productRepository.findAll();
    }

    @Cacheable(value = "product", key = "#id")
    public Product getProduct(long id) {
        log.debug("Cache miss for product {} — fetching from database", id);
        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("No product found with id " + id));
    }

    @CacheEvict(value = "product", key = "#id")
    public void deleteProduct(long id) {
        if (!productRepository.existsById(id)) {
            throw new ProductNotFoundException("No product found with id " + id);
        }
        productRepository.deleteById(id);
        log.info("Product {} deleted", id);
    }
}
