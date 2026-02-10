package ru.tsj.tsjserver.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "owners")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class Owner {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    @Column(length = 30)
    private String phone;

    @Column(length = 100)
    private String email;

    @JsonIgnore
    @Builder.Default
    @ManyToMany(mappedBy = "owners")
    private Set<Apartment> apartments = new HashSet<>();
}
