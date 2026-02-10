package ru.tsj.tsjserver.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ru.tsj.tsjserver.entity.Building;
import ru.tsj.tsjserver.repository.BuildingRepository;

import java.util.List;

@RestController
@RequestMapping("/api/buildings")
@RequiredArgsConstructor
public class BuildingController {

    private final BuildingRepository buildingRepository;

    @GetMapping
    public List<Building> getAll() {
        return buildingRepository.findAll();
    }

    @PostMapping
    public Building create(@RequestBody Building building) {
        return buildingRepository.save(building);
    }

    @PutMapping("/{id}")
    public Building update(@PathVariable Long id, @RequestBody Building updated) {
        updated.setId(id);
        return buildingRepository.save(updated);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        buildingRepository.deleteById(id);
    }
}
