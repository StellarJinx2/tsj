package ru.tsj.tsjserver.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "services")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class Service {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 100)
    @Column(nullable = false, length = 100, unique = true)
    private String name;

    @Size(max = 20)
    @Column(length = 20)
    private String unit;

    @Column(name = "tariff_rate", precision = 10, scale = 2, nullable = false)
    private BigDecimal tariffRate;

    @Builder.Default
    @Column(name = "is_mandatory", nullable = false)
    private boolean mandatory = true;

    @Column(columnDefinition = "TEXT")
    private String description;
}
