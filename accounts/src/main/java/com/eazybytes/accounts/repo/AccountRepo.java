package com.eazybytes.accounts.repo;

import com.eazybytes.accounts.model.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
public interface AccountRepo extends JpaRepository<Account, Long> {
    Optional<Account> findByCustomerId(@Param("customerId") Long customerId);
    @Transactional
    void deleteByCustomerId(@Param("customerId") Long customerId);
}
