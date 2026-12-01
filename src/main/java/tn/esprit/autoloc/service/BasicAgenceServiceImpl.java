package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.Utils;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.MultipleChoicesException;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.dto.AgenceVehiculeCountDTO;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BasicAgenceServiceImpl implements IAgenceService {

    private final IAgenceRepository agenceRepository;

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
    public Agence create(Agence agence) {
        if (agence == null) {
            throw new IllegalArgumentException("L'agence ne peut pas être nulle");
        }
        if (agence.getIdAgence() != null) {
            throw new IllegalArgumentException(
                    "L'identifiant de l'agence ne doit pas être renseigné lors de la création");
        }
        if (!check(agence, true)) {
            throw new IllegalArgumentException("Les données de l'agence sont invalides");
        }
        return agenceRepository.save(agence);
    }

    @Override
    public Agence findById(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("L'identifiant de l'agence ne peut pas être null");
        }
        return agenceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Agence", String.valueOf(id)));
    }

    @Override
    public List<Agence> findAll() {
        return agenceRepository.findAll();
    }

    @Override
    public Agence update(Long id, Agence agence) {
        if (agence == null) {
            throw new IllegalArgumentException("L'agence ne peut pas être nulle");
        }
        Agence existing = findById(id);
        if (!check(agence, false)) {
            throw new IllegalArgumentException("Les données de l'agence sont invalides");
        }
        existing.setNom(agence.getNom());
        existing.setVille(agence.getVille());
        existing.setAdresse(agence.getAdresse());
        existing.setTelephone(agence.getTelephone());
        return agenceRepository.save(existing);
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
        agenceRepository.delete(agence);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasVehicules(Long id) {
        Agence agence = findById(id);
        return agence.getVehicule() != null && !agence.getVehicule().isEmpty();
    }

    @Override
    public String simuler(Long id, int nbJours, VehiculeOffre offre) {
        throw new UnsupportedOperationException(
                "La simulation n'est pas supportée dans l'implémentation basique BasicAgenceServiceImpl");
    }

    @Override
    public String simuler(Agence agence, int nbJours, VehiculeOffre offre) {
        throw new UnsupportedOperationException(
                "La simulation n'est pas supportée dans l'implémentation basique BasicAgenceServiceImpl");
    }

    @Override
    public Agence ajouterEmployes(Long agenceId, Agence agence) {
        return null;
    }

    @Override
    @Transactional(readOnly = true)
    public Agence findByNom(String nom) {
        if (!Utils.isNotEmpty(nom)) {
            throw new IllegalArgumentException("Le nom de l'agence ne peut pas être vide");
        }
        List<Agence> agences = agenceRepository.findByNom(nom);
        if (agences.isEmpty()) {
            throw new ResourceNotFoundException("Agence", "nom", nom);
        }
        if (agences.size() > 1) {
            throw new MultipleChoicesException("Agence", "nom", nom);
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
