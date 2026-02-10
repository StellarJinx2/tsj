package ru.tsj.tsjserver.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.tsj.tsjserver.entity.Request;
import ru.tsj.tsjserver.entity.RequestStatus;

import java.util.List;

public interface RequestRepository extends JpaRepository<Request, Long> {

    List<Request> findByApartmentId(Long apartmentId);
    List<Request> findByStatus(RequestStatus status);
    List<Request> findByOwnerId(Long ownerId);

    @Query("select count(r) from Request r where r.status = :status")
    long countByStatus(@Param("status") RequestStatus status);
}
