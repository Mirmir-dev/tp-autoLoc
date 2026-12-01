package tn.esprit.autoloc.service;

import org.springframework.context.annotation.Primary;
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

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Primary
public class AgenceServiceImpl extends GenericServiceImpl<Agence, Long> implements IAgenceService {

    private final IAgenceRepository agenceRepository;
    private final IVehiculeService vehiculeService;
    private final IEmployeService employeService;

    public AgenceServiceImpl(IAgenceRepository agenceRepository, IVehiculeService vehiculeService, IEmployeService employeService) {
        super(agenceRepository);
        this.agenceRepository = agenceRepository;
        this.vehiculeService = vehiculeService;
        this.employeService = employeService;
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
    public String simuler(Long id, int nbJours, VehiculeOffre offre) {
        Agence agence = findById(id);
        return simuler(agence, nbJours, offre);
    }

    @Override
    @Transactional(readOnly = true)
    public String simuler(Agence agence, int nbJours, VehiculeOffre offre) {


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
    public Agence ajouterEmployes(Long agenceId, Agence agence){
        Set<Employe> nouveaux = agence.getEmploye() ==null
                ? new HashSet<>() : new HashSet<>(agence.getEmploye());
        agence.setEmploye(new HashSet<>());

        Agence maj = update(agenceId, agence);

        for(Employe e : nouveaux){
            maj.addEmploye(e);
            employeService.create(e);
        }
        maj.setEffectif(nouveaux.size());
        return update(agenceId, maj);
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
