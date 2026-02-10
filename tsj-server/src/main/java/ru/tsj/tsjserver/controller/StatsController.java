package ru.tsj.tsjserver.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ru.tsj.tsjserver.dto.DebtResponse;
import ru.tsj.tsjserver.dto.RequestsStatusStats;
import ru.tsj.tsjserver.entity.RequestStatus;
import ru.tsj.tsjserver.repository.ChargeRepository;
import ru.tsj.tsjserver.repository.PaymentRepository;
import ru.tsj.tsjserver.repository.RequestRepository;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/stats")
@RequiredArgsConstructor
public class StatsController {

    private final ChargeRepository chargeRepository;
    private final PaymentRepository paymentRepository;
    private final RequestRepository requestRepository;

    @GetMapping("/debt/apartment/{apartmentId}")
    public DebtResponse debtByApartment(@PathVariable Long apartmentId) {
        BigDecimal charges = chargeRepository.sumChargesByApartment(apartmentId);
        BigDecimal payments = paymentRepository.sumPaymentsByApartment(apartmentId);
        BigDecimal debt = charges.subtract(payments);

        return DebtResponse.builder()
                .objectId(apartmentId)
                .chargesSum(charges)
                .paymentsSum(payments)
                .debt(debt)
                .build();
    }

    @GetMapping("/debt/building/{buildingId}")
    public DebtResponse debtByBuilding(@PathVariable Long buildingId) {
        BigDecimal charges = chargeRepository.sumChargesByBuilding(buildingId);
        BigDecimal payments = paymentRepository.sumPaymentsByBuilding(buildingId);
        BigDecimal debt = charges.subtract(payments);

        return DebtResponse.builder()
                .objectId(buildingId)
                .chargesSum(charges)
                .paymentsSum(payments)
                .debt(debt)
                .build();
    }

    @GetMapping("/requests/by-status")
    public RequestsStatusStats requestsByStatus() {
        return RequestsStatusStats.builder()
                .NEW(requestRepository.countByStatus(RequestStatus.NEW))
                .IN_PROGRESS(requestRepository.countByStatus(RequestStatus.IN_PROGRESS))
                .DONE(requestRepository.countByStatus(RequestStatus.DONE))
                .CANCELED(requestRepository.countByStatus(RequestStatus.CANCELED))
                .build();
    }
}
