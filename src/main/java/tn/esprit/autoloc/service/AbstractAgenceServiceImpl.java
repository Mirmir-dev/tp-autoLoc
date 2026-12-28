package tn.esprit.autoloc.service;

import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.Utils;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.MultipleChoicesException;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.dto.AgenceVehiculeCountDTO;

import java.util.List;

public abstract class AbstractAgenceServiceImpl extends GenericServiceImpl<Agence, Long> implements IAgenceService {

    protected final IAgenceRepository agenceRepository;

    protected AbstractAgenceServiceImpl(IAgenceRepository agenceRepository) {
        super(agenceRepository);
        this.agenceRepository = agenceRepository;
    }

    @Override
    protected String getEntityName() {
        return "Agence";
    }

    @Override
    protected Long getId(Agence entity) {
        return entity.getIdAgence();
    }

    @Override
    protected void setFields(Agence source, Agence target) {
        target.setNom(source.getNom());
        target.setVille(source.getVille());
        target.setAdresse(source.getAdresse());
        target.setTelephone(source.getTelephone());
        target.setEffectif(source.getEffectif());
    }

    @Override
    public boolean check(Agence agence, boolean isNew) {
        if (agence == null) {
            return false;
        }
        return Utils.isNotEmpty(agence.getNom())
                && Utils.isNotEmpty(agence.getVille())
                && Utils.isNotEmpty(agence.getAdresse())
                && Utils.isNotEmpty(agence.getTelephone());
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        Agence agence = findById(id);
        if (agence.getVehicule() != null) {
            for (Vehicule vehicule : agence.getVehicule()) {
                vehicule.setAgence(null);
            }
            agence.getVehicule().clear();
        }
        if (agence.getEmploye() != null) {
            for (Employe employe : agence.getEmploye()) {
                employe.setAgence(null);
            }
            agence.getEmploye().clear();
        }
        repository.delete(agence);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasVehicules(Long id) {
        Agence agence = findById(id);
        return agence.getVehicule() != null && !agence.getVehicule().isEmpty();
    }

    @Override
    @Transactional(readOnly = true)
    public Agence findByNom(String nom) {
        if (!Utils.isNotEmpty(nom)) {
            throw new IllegalArgumentException("Le nom de l'agence ne peut pas être vide");
        }
        List<Agence> agences = agenceRepository.findByNom(nom);
        if (agences.isEmpty()) {
            throw new ResourceNotFoundException(getEntityName(), "nom", nom);
        }
        if (agences.size() > 1) {
            throw new MultipleChoicesException(getEntityName(), "nom", nom);
        }
        return agences.get(0);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Agence> findByAdresseContaining(String adresse) {
        if (!Utils.isNotEmpty(adresse)) {
            throw new IllegalArgumentException("L'adresse ne peut pas être vide");
        }
        return agenceRepository.findByAdresseContainingIgnoreCase(adresse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AgenceVehiculeCountDTO> findAgencesWithVehiculeCount() {
        return agenceRepository.findAgencesWithVehiculeCount();
    }
}
