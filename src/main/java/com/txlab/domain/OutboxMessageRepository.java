package com.txlab.domain;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface OutboxMessageRepository extends JpaRepository<OutboxMessage, Long> {

    List<OutboxMessage> findBySentAtIsNullOrderByIdAsc();
}
