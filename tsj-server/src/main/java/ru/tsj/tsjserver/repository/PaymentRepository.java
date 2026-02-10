package ru.tsj.tsjserver.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.tsj.tsjserver.entity.Payment;

import java.math.BigDecimal;
import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    List<Payment> findByApartmentId(Long apartmentId);
    List<Payment> findByOwnerId(Long ownerId);

    @Query("select coalesce(sum(p.amount), 0) from Payment p where p.apartment.id = :apartmentId")
    BigDecimal sumPaymentsByApartment(@Param("apartmentId") Long apartmentId);

    @Query("""
           select coalesce(sum(p.amount), 0)
           from Payment p
           where p.apartment.building.id = :buildingId
           """)
    BigDecimal sumPaymentsByBuilding(@Param("buildingId") Long buildingId);
}
