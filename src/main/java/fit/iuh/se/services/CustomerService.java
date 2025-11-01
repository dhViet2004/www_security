package fit.iuh.se.services;



import fit.iuh.se.entities.Customer;

import java.util.List;
import java.util.Optional;

public interface CustomerService {
    List<Customer> findAll();
    Customer save(Customer customer);
    Optional<Customer> findByName(String name);
}
