package tn.esprit.autoloc.service;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.exception.ResourceNotFoundException;

public abstract class GenericServiceImpl<T, ID>
        extends ReadGenericServiceImpl<T, ID>
        implements IGenericService<T, ID> {

    protected GenericServiceImpl(JpaRepository<T, ID> repository) {
        super(repository);
    }

    @Override
    protected abstract String getEntityName();

    protected abstract ID getId(T entity);

    protected abstract void setFields(T source, T target);

    @Override
    public T create(T entity) {
        if (entity == null) {
            throw new IllegalArgumentException("L'entité " + getEntityName() + " ne peut pas être nulle");
        }
        if (getId(entity) != null) {
            throw new IllegalArgumentException(
                    "L'identifiant de " + getEntityName() + " ne doit pas être renseigné lors de la création");
        }
        if (!check(entity, true)) {
            throw new IllegalArgumentException("Les données de " + getEntityName() + " sont invalides");
        }
        return repository.save(entity);
    }

    @Override
    public T update(ID id, T entity) {
        if (entity == null) {
            throw new IllegalArgumentException("L'entité " + getEntityName() + " ne peut pas être nulle");
        }
        T existing = findById(id);
        if (!check(entity, false)) {
            throw new IllegalArgumentException("Les données de " + getEntityName() + " sont invalides");
        }
        setFields(entity, existing);
        return repository.save(existing);
    }

    @Override
    public void deleteById(ID id) {
        if (id == null) {
            throw new IllegalArgumentException("L'identifiant de " + getEntityName() + " ne peut pas être null");
        }
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException(getEntityName(), String.valueOf(id));
        }
        repository.deleteById(id);
    }
}
