package ru.tsj.tsjserver.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ru.tsj.tsjserver.entity.Apartment;
import ru.tsj.tsjserver.entity.ApartmentStatus;
import ru.tsj.tsjserver.entity.Owner;
import ru.tsj.tsjserver.repository.ApartmentRepository;
import ru.tsj.tsjserver.repository.BuildingRepository;
import ru.tsj.tsjserver.repository.OwnerRepository;

import java.util.List;

@RestController
@RequestMapping("/api/apartments")
@RequiredArgsConstructor
public class ApartmentController {

    private final ApartmentRepository apartmentRepository;
    private final BuildingRepository buildingRepository;
    private final OwnerRepository ownerRepository;

    @GetMapping
    public List<Apartment> getAll(
            @RequestParam(name = "buildingId") Long buildingId,
            @RequestParam(name = "status", required = false) ApartmentStatus status
    ) {
        if (status == null) {
            return apartmentRepository.findByBuildingIdAndActiveTrue(buildingId);
        }
        return apartmentRepository.findByBuildingIdAndStatusAndActiveTrue(buildingId, status);
    }

    @PostMapping
    public Apartment create(@RequestBody Apartment apartment) {
        Long buildingId = apartment.getBuilding().getId();
        apartment.setBuilding(
                buildingRepository.findById(buildingId).orElseThrow()
        );
        return apartmentRepository.save(apartment);
    }

    @PutMapping("/{id}")
    public Apartment update(@PathVariable Long id, @RequestBody Apartment apartment) {
        Apartment existing = apartmentRepository.findById(id).orElseThrow();

        existing.setApartmentNumber(apartment.getApartmentNumber());
        existing.setTotalArea(apartment.getTotalArea());
        existing.setLivingArea(apartment.getLivingArea());
        existing.setRoomsCount(apartment.getRoomsCount());
        existing.setStatus(apartment.getStatus());

        return apartmentRepository.save(existing);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        Apartment existing = apartmentRepository.findById(id).orElseThrow();
        existing.setActive(false);
        apartmentRepository.save(existing);
    }

    @PostMapping("/{apartmentId}/owners/{ownerId}")
    public Apartment addOwner(@PathVariable Long apartmentId, @PathVariable Long ownerId) {
        Apartment apartment = apartmentRepository.findById(apartmentId).orElseThrow();
        Owner owner = ownerRepository.findById(ownerId).orElseThrow();

        apartment.getOwners().add(owner);
        return apartmentRepository.save(apartment);
    }

    @DeleteMapping("/{apartmentId}/owners/{ownerId}")
    public Apartment removeOwner(@PathVariable Long apartmentId, @PathVariable Long ownerId) {
        Apartment apartment = apartmentRepository.findById(apartmentId).orElseThrow();
        Owner owner = ownerRepository.findById(ownerId).orElseThrow();

        apartment.getOwners().remove(owner);
        return apartmentRepository.save(apartment);
    }
}
