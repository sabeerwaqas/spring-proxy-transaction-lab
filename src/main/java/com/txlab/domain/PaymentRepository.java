package com.txlab.domain;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    /** Loads the payment and its account in one SQL statement, so the account is usable after the transaction. */
    @Query("select p from Payment p join fetch p.account where p.id = :id")
    Optional<Payment> findWithAccountById(Long id);
}
