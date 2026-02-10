package ru.tsj.tsjserver.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ru.tsj.tsjserver.entity.Request;
import ru.tsj.tsjserver.entity.RequestStatus;
import ru.tsj.tsjserver.repository.ApartmentRepository;
import ru.tsj.tsjserver.repository.OwnerRepository;
import ru.tsj.tsjserver.repository.RequestRepository;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/requests")
@RequiredArgsConstructor
public class RequestController {

    private final RequestRepository requestRepository;
    private final ApartmentRepository apartmentRepository;
    private final OwnerRepository ownerRepository;

    @GetMapping
    public List<Request> getAll(
            @RequestParam(required = false) Long apartmentId,
            @RequestParam(required = false) Long ownerId,
            @RequestParam(required = false) RequestStatus status
    ) {
        if (apartmentId != null) return requestRepository.findByApartmentId(apartmentId);
        if (ownerId != null) return requestRepository.findByOwnerId(ownerId);
        if (status != null) return requestRepository.findByStatus(status);
        return requestRepository.findAll();
    }

    @PostMapping
    public Request create(@RequestBody Request req) {
        req.setApartment(apartmentRepository.findById(req.getApartment().getId()).orElseThrow());
        req.setOwner(ownerRepository.findById(req.getOwner().getId()).orElseThrow());

        if (req.getStatus() == null) req.setStatus(RequestStatus.NEW);
        if (req.getCreatedAt() == null) req.setCreatedAt(LocalDateTime.now());

        return requestRepository.save(req);
    }

    @PutMapping("/{id}")
    public Request update(@PathVariable Long id, @RequestBody Request updated) {
        Request existing = requestRepository.findById(id).orElseThrow();

        existing.setTitle(updated.getTitle());
        existing.setDescription(updated.getDescription());
        existing.setStatus(updated.getStatus());

        return requestRepository.save(existing);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        requestRepository.deleteById(id);
    }
}
