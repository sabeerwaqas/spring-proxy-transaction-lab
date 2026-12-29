package com.txlab.domain;

import java.util.Optional;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

/** Spring Data writes the implementation at startup. You never write `class ... implements AccountRepository`. */
public interface AccountRepository extends JpaRepository<Account, Long> {

    Optional<Account> findByOwner(String owner);

    /** SELECT ... FOR UPDATE: other transactions wanting this row wait until we commit or roll back. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from Account a where a.id = :id")
    Optional<Account> findForUpdate(Long id);
}
