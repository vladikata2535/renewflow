package com.vdobrev.renewflow.customer;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    @Query("""
            select c from Customer c
            where lower(c.customerNumber) like :text
               or c.phoneNumber like :phone
               or lower(concat(c.firstName, ' ', c.lastName)) like :text
               or lower(concat(c.lastName, ' ', c.firstName)) like :text
            """)
    Page<Customer> search(@Param("text") String text, @Param("phone") String phone, Pageable pageable);
}
