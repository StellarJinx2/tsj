package ru.tsj.tsjserver.dto;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DebtResponse {
    private Long objectId;
    private BigDecimal chargesSum;
    private BigDecimal paymentsSum;
    private BigDecimal debt;
}
