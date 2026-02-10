package ru.tsj.tsjserver.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ru.tsj.tsjserver.entity.Charge;
import ru.tsj.tsjserver.repository.ApartmentRepository;
import ru.tsj.tsjserver.repository.ChargeRepository;
import ru.tsj.tsjserver.repository.ServiceRepository;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/charges")
@RequiredArgsConstructor
public class ChargeController {

    private final ChargeRepository chargeRepository;
    private final ApartmentRepository apartmentRepository;
    private final ServiceRepository serviceRepository;

    @GetMapping
    public List<Charge> getAll(
            @RequestParam(required = false) Long apartmentId,
            @RequestParam(required = false) LocalDate periodMonth
    ) {
        if (apartmentId != null && periodMonth != null) {
            return chargeRepository.findByApartmentIdAndPeriodMonth(apartmentId, periodMonth);
        }
        if (apartmentId != null) {
            return chargeRepository.findByApartmentId(apartmentId);
        }
        return chargeRepository.findAll();
    }

    @PostMapping
    public Charge create(@RequestBody Charge charge) {
        Long apartmentId = charge.getApartment().getId();
        Long serviceId = charge.getService().getId();

        charge.setApartment(apartmentRepository.findById(apartmentId).orElseThrow());
        charge.setService(serviceRepository.findById(serviceId).orElseThrow());

        return chargeRepository.save(charge);
    }

    @PutMapping("/{id}")
    public Charge update(@PathVariable Long id, @RequestBody Charge updated) {
        Charge existing = chargeRepository.findById(id).orElseThrow();

        existing.setPeriodMonth(updated.getPeriodMonth());
        existing.setAmount(updated.getAmount());
        existing.setPaid(updated.isPaid());

        if (updated.getApartment() != null) {
            existing.setApartment(apartmentRepository.findById(updated.getApartment().getId()).orElseThrow());
        }
        if (updated.getService() != null) {
            existing.setService(serviceRepository.findById(updated.getService().getId()).orElseThrow());
        }

        return chargeRepository.save(existing);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        chargeRepository.deleteById(id);
    }
}
