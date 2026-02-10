package ru.tsj.tsjserver.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.tsj.tsjserver.entity.Service;

public interface ServiceRepository extends JpaRepository<Service, Long> {
}
