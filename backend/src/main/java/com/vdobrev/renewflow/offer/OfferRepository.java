package com.vdobrev.renewflow.offer;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

interface OfferRepository extends JpaRepository<Offer, Long> {

    @Query("""
            select o from Offer o join fetch o.plan
            where o.active = true
              and o.validFrom <= :today
              and o.validTo >= :today
              and o.segment in :segments
            order by o.monthlyPrice, o.id
            """)
    List<Offer> findAvailable(@Param("today") LocalDate today, @Param("segments") Collection<OfferSegment> segments);

    @Override
    @EntityGraph(attributePaths = "plan")
    Page<Offer> findAll(Pageable pageable);
}
