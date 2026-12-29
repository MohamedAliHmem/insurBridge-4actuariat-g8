package com.insurbridge.customercenter.repository;

import com.insurbridge.customercenter.entity.Customer;
import com.insurbridge.customercenter.entity.CustomerStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    // Espace client : retrouve la fiche liée au compte connecté
    Optional<Customer> findByEmail(String email);

    long countByStatus(CustomerStatus status);

    // Contrôles d'unicité (création)
    boolean existsByNationalId(String nationalId);
    boolean existsByEmail(String email);

    // Contrôles d'unicité (modification : on exclut le client lui-même)
    boolean existsByNationalIdAndIdNot(String nationalId, Long id);
    boolean existsByEmailAndIdNot(String email, Long id);

    // Recherche : chaque critère est facultatif (null = ignoré)
    @Query("""
            SELECT c FROM Customer c
            WHERE (:status IS NULL OR c.status = :status)
              AND (:city IS NULL OR LOWER(c.address.city) = LOWER(:city))
              AND (:keyword IS NULL
                   OR LOWER(c.firstName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(c.lastName)  LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(c.email)     LIKE LOWER(CONCAT('%', :keyword, '%')))
            ORDER BY c.lastName, c.firstName
            """)
    List<Customer> search(@Param("keyword") String keyword,
                          @Param("status") CustomerStatus status,
                          @Param("city") String city);
}