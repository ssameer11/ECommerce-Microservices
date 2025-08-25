package org.example.service;


import org.example.entity.Product;
import org.example.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ProductService {

    @Value("${server.port}")
    String serverPort;

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public Product createProduct(Product product) {
        return productRepository.save(product);
    }

    public List<Product> getAllProducts() {
        System.out.println("THIS IS THE PORT FOR PRODUCT " + serverPort);
        return productRepository.findAll();
    }
}
