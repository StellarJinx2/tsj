package ru.tsj.tsjserver.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.tsj.tsjserver.entity.Building;

public interface BuildingRepository extends JpaRepository<Building, Long> {
}
