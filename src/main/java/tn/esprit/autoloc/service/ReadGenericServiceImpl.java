package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.exception.ResourceNotFoundException;

import java.util.List;

@RequiredArgsConstructor
public abstract class ReadGenericServiceImpl<T, K> implements IReadGenericService<T, K> {

    protected final JpaRepository<T, K> repository;

    protected abstract String getEntityName();

    @Override
    public T findById(K id) {
        if (id == null) {
            throw new IllegalArgumentException("L'identifiant de " + getEntityName() + " ne peut pas être null");
        }
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(getEntityName(), String.valueOf(id)));
    }

    @Override
    public List<T> findAll() {
        return repository.findAll();
    }
}
