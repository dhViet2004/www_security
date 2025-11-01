package fit.iuh.se.services;



import fit.iuh.se.entities.Product;

import java.util.List;
import java.util.Optional;

public interface ProductService {
    List<Product> findAll();
    Optional<Product> findById(int id);
    Product save(Product product);
    void deleteById(int id);
}
