package com.vdobrev.renewflow.contract;

import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

interface ContractRepository extends JpaRepository<Contract, Long> {

    @EntityGraph(attributePaths = "plan")
    List<Contract> findByCustomerIdOrderByStartDateDesc(Long customerId);
}
