package tn.esprit.autoloc.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.Utils;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.repository.IEquipementRepository;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.enums.CategorieVehicule;
import tn.esprit.autoloc.domain.enums.StatutVehicule;
import tn.esprit.autoloc.exception.MultipleChoicesException;
import tn.esprit.autoloc.exception.ResourceNotFoundException;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class VehiculeServiceImpl extends GenericServiceImpl<Vehicule, Long> implements IVehiculeService {

    private final IVehiculeRepository vehiculeRepository;
    private final IAgenceRepository agenceRepository;
    private final IEquipementRepository equipementRepository;

    public VehiculeServiceImpl(IVehiculeRepository vehiculeRepository,
                               IAgenceRepository agenceRepository,
                               IEquipementRepository equipementRepository) {
        super(vehiculeRepository);
        this.vehiculeRepository = vehiculeRepository;
        this.agenceRepository = agenceRepository;
        this.equipementRepository = equipementRepository;
    }

    @Override
    protected String getEntityName() {
        return "Vehicule";
    }

    @Override
    protected Long getId(Vehicule entity) {
        return entity.getIdVehicule();
    }

    @Override
    protected void setFields(Vehicule source, Vehicule target) {
        target.setImmatriculation(source.getImmatriculation());
        target.setMarque(source.getMarque());
        target.setModele(source.getModele());
        target.setCategorie(source.getCategorie());
        target.setTarifJournalier(source.getTarifJournalier());
        target.setStatut(source.getStatut());
        target.setAgence(source.getAgence());
    }

    @Override
    public boolean check(Vehicule entity, boolean isNew) {
        if (entity == null) {
            return false;
        }
        return Utils.isNotEmpty(entity.getImmatriculation())
                && Utils.isNotEmpty(entity.getMarque())
                && Utils.isNotEmpty(entity.getModele())
                && entity.getCategorie() != null
                && entity.getTarifJournalier() != null
                && entity.getTarifJournalier() > 0
                && entity.getStatut() != null;
    }

    @Override
    public double calculTarif(Vehicule vehicule, int nbJours) {
        return calculTarif(vehicule, nbJours, VehiculeOffre.STANDARD);
    }

    @Override
    public double calculTarif(Vehicule vehicule, int nbJours, VehiculeOffre offre) {
        if (vehicule == null) {
            throw new IllegalArgumentException("Le véhicule ne peut pas être null");
        }
        if (nbJours <= 0) {
            throw new IllegalArgumentException("Le nombre de jours doit être supérieur à 0");
        }
        if (offre == null) {
            throw new IllegalArgumentException("Le type d'offre ne peut pas être null");
        }

        double tarifJournalier = vehicule.getTarifJournalier() != null ? vehicule.getTarifJournalier() : 0.0;
        if (offre == VehiculeOffre.WEEKEND) {
            tarifJournalier *= 0.8;
        } else if (offre == VehiculeOffre.LONGUE_DUREE) {
            tarifJournalier *= 0.75;
        }

        double total = tarifJournalier * nbJours;

        if (offre == VehiculeOffre.LONGUE_DUREE && total > 2000) {
            total *= 0.95;
        }
        return total;
    }

    @Transactional
    public Vehicule desaffecter(Long id){
        Vehicule v = vehiculeRepository.findById(id).orElseThrow();
        v.setAgence(null);
        return v;
    }

    @Override
    @Transactional
    public Vehicule affecterAgence(Long vehiculeId, Long agenceId){
        Vehicule v = vehiculeRepository.findById(vehiculeId).orElseThrow();
        v.setAgence(agenceRepository.findById(agenceId).orElseThrow());
        return v;
    }

    @Override
    public Vehicule affecterEquipement(Long vehiculeId, Long equipmentId) {
        Vehicule v = vehiculeRepository.findById(vehiculeId).orElseThrow();
        Equipement e = equipementRepository.findById(equipmentId).orElseThrow();
        v.getEquipement().add(e);
        return v;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Vehicule> findByTarifJournalierGreaterThanEqual(Double tarif) {
        if (tarif == null || tarif < 0) {
            throw new IllegalArgumentException("Le tarif journalier doit être positif ou nul");
        }
        return vehiculeRepository.findByTarifJournalierGreaterThanEqualOrderByTarifJournalierDesc(tarif);
    }

    @Override
    @Transactional(readOnly = true)
    public Vehicule findByImmatriculation(String immatriculation) {
        if (!Utils.isNotEmpty(immatriculation)) {
            throw new IllegalArgumentException("L'immatriculation ne peut pas être vide");
        }
        List<Vehicule> vehicules = vehiculeRepository.findByImmatriculationJpql(immatriculation);
        if (vehicules.isEmpty()) {
            throw new ResourceNotFoundException(getEntityName(), "immatriculation", immatriculation);
        }
        if (vehicules.size() > 1) {
            throw new MultipleChoicesException(getEntityName(), "immatriculation", immatriculation);
        }
        return vehicules.get(0);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Vehicule> findByAgenceEffectifMin(Integer effectif) {
        if (effectif == null || effectif < 0) {
            throw new IllegalArgumentException("L'effectif minimum doit être positif ou nul");
        }
        return vehiculeRepository.findByAgenceEffectifGreaterThanEqual(effectif);
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> findAllMarques() {
        return vehiculeRepository.findAllMarques();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Vehicule> findVehiculesTarifSuperieurMoyenne() {
        return vehiculeRepository.findVehiculesTarifSuperieurMoyenne();
    }

    @Override
    @Transactional
    public Vehicule ajouterVehiculeParDefaut() {
        String datePart = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-SSS")
                .format(LocalDateTime.now(Clock.systemUTC()));
        Vehicule vehicule = new Vehicule();
        vehicule.setImmatriculation("DEF-" + datePart);
        vehicule.setMarque("Toyota");
        vehicule.setModele("Corolla");
        vehicule.setCategorie(CategorieVehicule.CITADINE);
        vehicule.setTarifJournalier(100.0);
        vehicule.setStatut(StatutVehicule.DISPONIBLE);
        return vehiculeRepository.save(vehicule);
    }
}
