package com.vdobrev.renewflow.renewal;

import java.util.Collection;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RenewalRepository extends JpaRepository<RenewalRequest, Long> {

    boolean existsByCustomerIdAndStatusIn(Long customerId, Collection<RenewalStatus> statuses);
}
