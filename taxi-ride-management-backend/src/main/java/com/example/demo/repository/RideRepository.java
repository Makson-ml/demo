package com.example.demo.repository;

import com.example.demo.entity.Ride;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface RideRepository extends JpaRepository<Ride, Long> {
    @Query("""
            select r
            from Ride r
            where (:status is null or r.status = :status)
              and (:requestedClass is null or r.requestedClass = :requestedClass)
            """)
    Page<Ride> findAllByFilters(@Param("status") String status,
                                @Param("requestedClass") String requestedClass,
                                Pageable pageable);

    @Query("""
            select r
            from Ride r
            where r.status = :status
              and r.createdAt between :dateFrom and :dateTo
              and (:driverId is null or r.driver.id = :driverId)
            order by r.createdAt asc
            """)
    List<Ride> findByStatusAndDateRangeAndDriverId(@Param("status") String status,
                                                   @Param("dateFrom") LocalDateTime dateFrom,
                                                   @Param("dateTo") LocalDateTime dateTo,
                                                   @Param("driverId") Long driverId);
}
