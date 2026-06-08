package com.example.demo.repository;

import com.example.demo.entity.DriverProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface DriverRepository extends JpaRepository<DriverProfile, Long> {
    @Query("""
            select d
            from DriverProfile d
            join d.vehicle v
            where d.available = true
              and v.comfortClass = :comfortClass
            order by d.rating desc
            """)
    List<DriverProfile> findAvailableByVehicleClass(@Param("comfortClass") String comfortClass);
}
