package tn.esprit.autoloc.service;

import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.repository.dto.AgenceVehiculeCountDTO;

import java.util.List;

public interface IAgenceService extends IGenericService<Agence, Long> {
    boolean hasVehicules(Long id);
    String simuler(Long id, int nbJours, VehiculeOffre offre);
    String simuler(Agence agence, int nbJours, VehiculeOffre offre);

    @Transactional
    Agence ajouterEmployes(Long agenceId, Agence agence);

    Agence findByNom(String nom);

    List<Agence> findByAdresseContaining(String adresse);

    List<AgenceVehiculeCountDTO> findAgencesWithVehiculeCount();
}
