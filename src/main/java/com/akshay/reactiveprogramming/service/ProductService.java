package com.akshay.reactiveprogramming.service;




import com.akshay.reactiveprogramming.model.Product;
import com.akshay.reactiveprogramming.repository.ProductRepository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class ProductService {

    private final ProductRepository repository;

    public ProductService(ProductRepository repository) {
        this.repository = repository;
    }

    public Flux<Product> getAll() {
        return repository.findAll();
    }

    public Mono<Product> getById(Long id) {
        return repository.findById(id);
    }

    public Mono<Product> create(Product product) {
        return repository.save(new Product(null, product.name(), product.price()));
    }

    public Mono<Product> update(Long id, Product updated) {
        return repository.findById(id)
                .flatMap(existing -> repository.save(new Product(existing.id(), updated.name(), updated.price())));
    }

    public Mono<Void> delete(Long id) {
        return repository.deleteById(id);
    }
}

