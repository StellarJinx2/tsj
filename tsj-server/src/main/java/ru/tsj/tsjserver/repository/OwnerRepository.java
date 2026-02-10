package ru.tsj.tsjserver.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.tsj.tsjserver.entity.Owner;

public interface OwnerRepository extends JpaRepository<Owner, Long> {
}
