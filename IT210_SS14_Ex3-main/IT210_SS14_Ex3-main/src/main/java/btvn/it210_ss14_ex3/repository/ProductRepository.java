package btvn.it210_ss14_ex3.repository;


import btvn.it210_ss14_ex3.entity.Product;

public interface ProductRepository {
    Product findById(Long id);
    void update(Product product);
    void saveProduct(Product product);
}

