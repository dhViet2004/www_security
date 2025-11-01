package fit.iuh.se.services;


import fit.iuh.se.entities.Order;

import java.util.List;

public interface OrderService {
    List<Order> findAll();
    Order findById(int id);
    Order save(Order order);
}
