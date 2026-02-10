package ru.tsj.tsjserver.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "buildings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Building {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 200)
    @Column(nullable = false, length = 200)
    private String address;

    @Min(1)
    @Column(name = "total_floors", nullable = false)
    private Integer totalFloors;

    @Min(1)
    @Column(name = "total_apartments", nullable = false)
    private Integer totalApartments;

    @Min(1800)
    @Column(name = "year_built", nullable = false)
    private Integer yearBuilt;

    @Column(name = "management_start_date", nullable = false)
    private LocalDate managementStartDate;

    @Column(columnDefinition = "TEXT")
    private String description;
}
