package ru.petclinic.service;

import ru.petclinic.model.Owner;
import ru.petclinic.repository.OwnerRepository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Fake: владельцы в памяти. */
class InMemoryOwnerRepository implements OwnerRepository {

    private final Map<Long, Owner> storage = new LinkedHashMap<>();
    private long sequence = 0;

    @Override
    public Owner save(Owner owner) {
        if (owner.getId() == null) {
            owner.setId(++sequence);
        }
        storage.put(owner.getId(), owner);
        return owner;
    }

    @Override
    public Optional<Owner> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<Owner> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public List<Owner> findAllByOrderByFullNameAsc() {
        List<Owner> sorted = findAll();
        sorted.sort(java.util.Comparator.comparing(Owner::getFullName));
        return sorted;
    }

    @Override
    public void deleteById(Long id) {
        storage.remove(id);
    }
}
