package ru.tsj.tsjserver.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.tsj.tsjserver.entity.Apartment;
import ru.tsj.tsjserver.entity.ApartmentStatus;

import java.util.List;

public interface ApartmentRepository extends JpaRepository<Apartment, Long> {

    List<Apartment> findByBuildingIdAndActiveTrue(Long buildingId);

    List<Apartment> findByBuildingIdAndStatusAndActiveTrue(Long buildingId, ApartmentStatus status);
}
