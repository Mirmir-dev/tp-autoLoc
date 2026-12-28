package tn.esprit.autoloc.service;

import org.springframework.stereotype.Service;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.repository.IAgenceRepository;

@Service
public class BasicAgenceServiceImpl extends AbstractAgenceServiceImpl {

    private static final String UNSUPPORTED_SIMULATION_MSG =
            "La simulation n'est pas supportée dans l'implémentation basique BasicAgenceServiceImpl";

    public BasicAgenceServiceImpl(IAgenceRepository agenceRepository) {
        super(agenceRepository);
    }

    @Override
    public String simuler(Long id, int nbJours, VehiculeOffre offre) {
        throw new UnsupportedOperationException(UNSUPPORTED_SIMULATION_MSG);
    }

    @Override
    public String simuler(Agence agence, int nbJours, VehiculeOffre offre) {
        throw new UnsupportedOperationException(UNSUPPORTED_SIMULATION_MSG);
    }

    @Override
    public Agence ajouterEmployes(Long agenceId, Agence agence) {
        return null;
    }
}
