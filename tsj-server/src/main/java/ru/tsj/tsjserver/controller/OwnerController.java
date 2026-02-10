package ru.tsj.tsjserver.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ru.tsj.tsjserver.entity.Owner;
import ru.tsj.tsjserver.repository.OwnerRepository;

import java.util.List;

@RestController
@RequestMapping("/api/owners")
@RequiredArgsConstructor
public class OwnerController {

    private final OwnerRepository ownerRepository;

    @GetMapping
    public List<Owner> getAll() {
        return ownerRepository.findAll();
    }

    @PostMapping
    public Owner create(@RequestBody Owner owner) {
        return ownerRepository.save(owner);
    }

    @PutMapping("/{id}")
    public Owner update(@PathVariable Long id, @RequestBody Owner owner) {
        owner.setId(id);
        return ownerRepository.save(owner);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        ownerRepository.deleteById(id);
    }
}
