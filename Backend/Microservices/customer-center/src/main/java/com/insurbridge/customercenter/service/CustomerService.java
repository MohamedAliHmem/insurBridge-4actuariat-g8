package com.insurbridge.customercenter.service;

import com.insurbridge.customercenter.dto.CustomerRequest;
import com.insurbridge.customercenter.entity.Customer;
import com.insurbridge.customercenter.entity.CustomerStatus;
import com.insurbridge.customercenter.exception.CustomerConflictException;
import com.insurbridge.customercenter.exception.CustomerNotFoundException;
import com.insurbridge.customercenter.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class CustomerService {

    private static final int MIN_AGE = 18;
    private static final int MAX_AGE = 120;

    private final CustomerRepository repository;

    public CustomerService(CustomerRepository repository) {
        this.repository = repository;
    }

    // POST /api/customers
    public Customer createCustomer(CustomerRequest request) {
        validateAge(request.birthDate());
        if (repository.existsByNationalId(request.nationalId())) {
            throw new CustomerConflictException("Ce numéro d'identité nationale existe déjà.");
        }
        if (repository.existsByEmail(request.email())) {
            throw new CustomerConflictException("Cet email est déjà utilisé.");
        }

        Customer customer = new Customer();
        copyRequestToCustomer(request, customer);
        customer.setStatus(CustomerStatus.ACTIVE);

        return repository.save(customer);
    }

    // GET /api/customers?keyword=&status=&city=
    @Transactional(readOnly = true)
    public List<Customer> searchCustomers(String keyword, CustomerStatus status, String city) {
        return repository.search(blankToNull(keyword), status, blankToNull(city));
    }

    // GET /api/customers/{id}
    @Transactional(readOnly = true)
    public Customer getCustomerById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new CustomerNotFoundException("Client introuvable avec l'ID : " + id));
    }

    // PUT /api/customers/{id}
    public Customer updateCustomer(Long id, CustomerRequest request) {
        validateAge(request.birthDate());
        Customer customer = getCustomerById(id);

        if (repository.existsByNationalIdAndIdNot(request.nationalId(), id)) {
            throw new CustomerConflictException("Ce numéro d'identité nationale existe déjà.");
        }
        if (repository.existsByEmailAndIdNot(request.email(), id)) {
            throw new CustomerConflictException("Cet email est déjà utilisé.");
        }

        copyRequestToCustomer(request, customer);
        return repository.save(customer);
    }

    // PATCH /api/customers/{id}/status
    public Customer updateStatus(Long id, CustomerStatus newStatus) {
        Customer customer = getCustomerById(id);

        switch (newStatus) {
            case ACTIVE -> customer.activate();
            case INACTIVE -> customer.deactivate();
        }

        return repository.save(customer);
    }

    /** Seule une personne majeure peut souscrire un contrat. */
    private void validateAge(LocalDate birthDate) {
        LocalDate today = LocalDate.now();
        if (birthDate.isAfter(today.minusYears(MIN_AGE))) {
            throw new IllegalArgumentException("Le client doit avoir au moins " + MIN_AGE + " ans.");
        }
        if (birthDate.isBefore(today.minusYears(MAX_AGE))) {
            throw new IllegalArgumentException("La date de naissance est trop ancienne.");
        }
    }

    private void copyRequestToCustomer(CustomerRequest request, Customer customer) {
        customer.setNationalId(request.nationalId().trim().toUpperCase());
        customer.setFirstName(request.firstName().trim());
        customer.setLastName(request.lastName().trim());
        customer.setEmail(request.email().trim().toLowerCase());
        customer.setPhone(request.phone());
        customer.setBirthDate(request.birthDate());
        customer.setProfession(request.profession());
        customer.setAddress(request.address());
    }

    private String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}