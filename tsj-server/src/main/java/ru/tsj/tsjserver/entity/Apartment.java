package ru.tsj.tsjserver.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.Set;
import java.util.HashSet;

@Entity
@Table(name = "apartments")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class Apartment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "building_id", nullable = false)
    private Building building;

    @Column(name = "apartment_number", length = 10, nullable = false)
    private String apartmentNumber;

    @Column(name = "total_area", precision = 8, scale = 2, nullable = false)
    private BigDecimal totalArea;

    @Column(name = "living_area", precision = 8, scale = 2, nullable = false)
    private BigDecimal livingArea;

    @Column(name = "rooms_count", nullable = false)
    private Integer roomsCount;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private ApartmentStatus status;

    @Builder.Default
    @Column(nullable = false)
    private boolean active = true;

    @Builder.Default
    @ManyToMany
    @JoinTable(
            name = "apartment_owners",
            joinColumns = @JoinColumn(name = "apartment_id"),
            inverseJoinColumns = @JoinColumn(name = "owner_id")
    )
    private Set<Owner> owners = new HashSet<>();
}
