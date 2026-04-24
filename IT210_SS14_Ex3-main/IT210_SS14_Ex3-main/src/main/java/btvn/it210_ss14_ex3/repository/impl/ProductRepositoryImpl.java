package btvn.it210_ss14_ex3.repository.impl;

import btvn.it210_ss14_ex3.entity.Product;
import btvn.it210_ss14_ex3.repository.ProductRepository;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

@Repository
public class ProductRepositoryImpl implements ProductRepository {

    @Autowired
    private SessionFactory sessionFactory;

    @Override
    public Product findById(Long id) {
        Session session = sessionFactory.getCurrentSession();
        return session.find(Product.class, id);
    }

    @Override
    public void update(Product product) {
        Session session = sessionFactory.getCurrentSession();
        session.merge(product);
    }

    @Override
    public void saveProduct(Product product) {
        Session session = sessionFactory.getCurrentSession();
        session.persist(product);
    }
}
