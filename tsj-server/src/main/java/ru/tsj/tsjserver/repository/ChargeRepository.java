package ru.tsj.tsjserver.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.tsj.tsjserver.entity.Charge;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface ChargeRepository extends JpaRepository<Charge, Long> {

    List<Charge> findByApartmentId(Long apartmentId);

    List<Charge> findByApartmentIdAndPeriodMonth(Long apartmentId, LocalDate periodMonth);

    @Query("select coalesce(sum(c.amount), 0) from Charge c where c.apartment.id = :apartmentId")
    BigDecimal sumChargesByApartment(@Param("apartmentId") Long apartmentId);

    @Query("""
           select coalesce(sum(c.amount), 0)
           from Charge c
           where c.apartment.id = :apartmentId
             and c.periodMonth = :periodMonth
           """)
    BigDecimal sumChargesByApartmentAndPeriod(@Param("apartmentId") Long apartmentId,
                                              @Param("periodMonth") LocalDate periodMonth);

    @Query("""
           select coalesce(sum(c.amount), 0)
           from Charge c
           where c.apartment.building.id = :buildingId
           """)
    BigDecimal sumChargesByBuilding(@Param("buildingId") Long buildingId);
}
