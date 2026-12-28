package tn.esprit.autoloc.service;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.repository.IAgenceRepository;

import java.util.HashSet;
import java.util.Set;

@Service
@Primary
public class AgenceServiceImpl extends AbstractAgenceServiceImpl {

    private final IVehiculeService vehiculeService;
    private final IEmployeService employeService;

    public AgenceServiceImpl(IAgenceRepository agenceRepository, IVehiculeService vehiculeService, IEmployeService employeService) {
        super(agenceRepository);
        this.vehiculeService = vehiculeService;
        this.employeService = employeService;
    }

    @Override
    @Transactional(readOnly = true)
    public String simuler(Long id, int nbJours, VehiculeOffre offre) {
        Agence agence = findById(id);
        return buildSimulationRapport(agence, nbJours, offre);
    }

    @Override
    @Transactional(readOnly = true)
    public String simuler(Agence agence, int nbJours, VehiculeOffre offre) {
        return buildSimulationRapport(agence, nbJours, offre);
    }

    private String buildSimulationRapport(Agence agence, int nbJours, VehiculeOffre offre) {
        StringBuilder rapport = new StringBuilder();
        rapport.append("Id : ").append(agence.getIdAgence())
                .append(" | Nom : ").append(agence.getNom())
                .append(" | Telephone : ").append(agence.getTelephone())
                .append("\n");

        double total = 0;
        if (agence.getVehicule() != null) {
            for (Vehicule vehicule : agence.getVehicule()) {
                total += vehiculeService.calculTarif(vehicule, nbJours, offre);
            }
        }
        rapport.append("Total tarif : ").append(total).append("\n");

        return rapport.toString();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Agence ajouterEmployes(Long agenceId, Agence agence) {
        Set<Employe> nouveaux = agence.getEmploye() == null
                ? new HashSet<>() : new HashSet<>(agence.getEmploye());
        agence.setEmploye(new HashSet<>());

        Agence maj = update(agenceId, agence);

        for (Employe e : nouveaux) {
            maj.addEmploye(e);
            employeService.create(e);
        }
        maj.setEffectif(nouveaux.size());
        return update(agenceId, maj);
    }
}
