package btvn.it210_ss14_ex3.repository;

import jakarta.persistence.criteria.Order;

public interface OrderRepository {
    void save(Order order);
}

