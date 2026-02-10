package ru.tsj.tsjserver.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ru.tsj.tsjserver.entity.Payment;
import ru.tsj.tsjserver.repository.ApartmentRepository;
import ru.tsj.tsjserver.repository.OwnerRepository;
import ru.tsj.tsjserver.repository.PaymentRepository;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentRepository paymentRepository;
    private final ApartmentRepository apartmentRepository;
    private final OwnerRepository ownerRepository;

    @GetMapping
    public List<Payment> getAll(
            @RequestParam(required = false) Long apartmentId,
            @RequestParam(required = false) Long ownerId
    ) {
        if (apartmentId != null) return paymentRepository.findByApartmentId(apartmentId);
        if (ownerId != null) return paymentRepository.findByOwnerId(ownerId);
        return paymentRepository.findAll();
    }

    @PostMapping
    public Payment create(@RequestBody Payment payment) {
        Long apartmentId = payment.getApartment().getId();
        Long ownerId = payment.getOwner().getId();

        payment.setApartment(apartmentRepository.findById(apartmentId).orElseThrow());
        payment.setOwner(ownerRepository.findById(ownerId).orElseThrow());

        return paymentRepository.save(payment);
    }

    @PutMapping("/{id}")
    public Payment update(@PathVariable Long id, @RequestBody Payment updated) {
        Payment existing = paymentRepository.findById(id).orElseThrow();

        existing.setPaymentDate(updated.getPaymentDate());
        existing.setAmount(updated.getAmount());
        existing.setMethod(updated.getMethod());

        if (updated.getApartment() != null) {
            existing.setApartment(apartmentRepository.findById(updated.getApartment().getId()).orElseThrow());
        }
        if (updated.getOwner() != null) {
            existing.setOwner(ownerRepository.findById(updated.getOwner().getId()).orElseThrow());
        }

        return paymentRepository.save(existing);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        paymentRepository.deleteById(id);
    }
}
