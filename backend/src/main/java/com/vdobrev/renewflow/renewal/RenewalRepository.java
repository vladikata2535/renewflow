package com.vdobrev.renewflow.renewal;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RenewalRepository extends JpaRepository<RenewalRequest, Long> {

    boolean existsByCustomerIdAndStatusIn(Long customerId, Collection<RenewalStatus> statuses);

    @EntityGraph(attributePaths = {"customer", "offer", "createdBy"})
    List<RenewalRequest> findByCustomerIdOrderByCreatedAtDesc(Long customerId);

    @EntityGraph(attributePaths = {"customer", "offer", "createdBy"})
    Page<RenewalRequest> findByStatus(RenewalStatus status, Pageable pageable);

    @EntityGraph(attributePaths = {"customer", "offer", "createdBy"})
    @Query("select r from RenewalRequest r")
    Page<RenewalRequest> findAllWithSummary(Pageable pageable);

    @EntityGraph(attributePaths = {
            "customer", "offer", "offer.plan", "previousContract", "previousContract.plan",
            "createdBy", "newContract", "newContract.plan"})
    @Query("select r from RenewalRequest r where r.id = :id")
    Optional<RenewalRequest> findDetailed(@Param("id") Long id);
}
