package ua.opnu.labwork2.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import ua.opnu.labwork2.model.Customer;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    List<Customer> findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrPhoneContainingIgnoreCase(
            String firstNameQuery, String lastNameQuery, String emailQuery, String phoneQuery);

    Optional<Customer> findByEmailIgnoreCase(String email);
}
