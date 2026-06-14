package ua.opnu.labwork2.service;

import java.util.Comparator;
import java.util.List;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.opnu.labwork2.dto.CustomerCreateRequest;
import ua.opnu.labwork2.dto.CustomerResponse;
import ua.opnu.labwork2.dto.CustomerUpdateRequest;
import ua.opnu.labwork2.dto.ReservationResponse;
import ua.opnu.labwork2.exception.ConflictOperationException;
import ua.opnu.labwork2.exception.DatabaseOperationException;
import ua.opnu.labwork2.exception.DuplicateResourceException;
import ua.opnu.labwork2.exception.ResourceNotFoundException;
import ua.opnu.labwork2.model.Customer;
import ua.opnu.labwork2.model.ReservationStatus;
import ua.opnu.labwork2.repository.ReservationRepository;
import ua.opnu.labwork2.repository.CustomerRepository;

@Service
@Transactional
public class CustomerService {
    private final CustomerRepository customerRepository;
    private final ReservationRepository reservationRepository;

    public CustomerService(CustomerRepository customerRepository, ReservationRepository reservationRepository) {
        this.customerRepository = customerRepository;
        this.reservationRepository = reservationRepository;
    }

    public CustomerResponse create(CustomerCreateRequest request) {
        ensureEmailUnique(request.getEmail(), null);
        Customer customer = new Customer();
        applyRequest(customer, request);
        try {
            return toResponse(customerRepository.save(customer));
        } catch (DataAccessException exception) {
            throw new DatabaseOperationException("Failed to create customer", exception);
        }
    }

    @Transactional(readOnly = true)
    public List<CustomerResponse> getAll() {
        return customerRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public CustomerResponse getById(Long id) {
        return toResponse(getEntity(id));
    }

    public CustomerResponse update(Long id, CustomerUpdateRequest request) {
        ensureEmailUnique(request.getEmail(), id);
        Customer customer = getEntity(id);
        applyRequest(customer, request);
        try {
            return toResponse(customerRepository.save(customer));
        } catch (DataAccessException exception) {
            throw new DatabaseOperationException("Failed to update customer", exception);
        }
    }

    public void delete(Long id) {
        if (reservationRepository.existsByCustomerIdAndStatusIn(id, List.of(ReservationStatus.CREATED, ReservationStatus.CONFIRMED))) {
            throw new ConflictOperationException("Cannot delete customer with active reservations");
        }
        customerRepository.delete(getEntity(id));
    }

    @Transactional(readOnly = true)
    public List<ReservationResponse> getReservations(Long id) {
        Customer customer = getEntity(id);
        return customer.getReservations().stream()
                .sorted(Comparator.comparing(ua.opnu.labwork2.model.Reservation::getId))
                .map(ReservationService::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CustomerResponse> search(String query) {
        return customerRepository
                .findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrPhoneContainingIgnoreCase(query, query, query, query)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public long count() {
        return customerRepository.count();
    }

    @Transactional(readOnly = true)
    public Customer getEntity(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer with id " + id + " not found"));
    }

    private void ensureEmailUnique(String email, Long excludedCustomerId) {
        customerRepository.findByEmailIgnoreCase(email.trim()).ifPresent(found -> {
            if (excludedCustomerId == null || !found.getId().equals(excludedCustomerId)) {
                throw new DuplicateResourceException("Customer with this email already exists");
            }
        });
    }

    private void applyRequest(Customer customer, CustomerCreateRequest request) {
        customer.setFirstName(request.getFirstName().trim());
        customer.setLastName(request.getLastName().trim());
        customer.setEmail(request.getEmail().trim());
        customer.setPhone(request.getPhone().trim());
    }

    private void applyRequest(Customer customer, CustomerUpdateRequest request) {
        customer.setFirstName(request.getFirstName().trim());
        customer.setLastName(request.getLastName().trim());
        customer.setEmail(request.getEmail().trim());
        customer.setPhone(request.getPhone().trim());
    }

    private CustomerResponse toResponse(Customer customer) {
        return new CustomerResponse(customer.getId(), customer.getFirstName(), customer.getLastName(),
                customer.getEmail(), customer.getPhone());
    }
}
