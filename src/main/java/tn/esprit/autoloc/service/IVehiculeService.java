package tn.esprit.autoloc.service;

import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Vehicule;

import java.util.List;

public interface IVehiculeService extends IGenericService<Vehicule, Long> {
    double calculTarif(Vehicule vehicule, int nbJours);
    double calculTarif(Vehicule vehicule, int nbJours, VehiculeOffre offre);
    Vehicule desaffecter(Long id);
    Vehicule affecterAgence(Long vehiculeId, Long agenceId);
    Vehicule affecterEquipement(Long vehiculeId, Long equipmentId);
    List<Vehicule> findByTarifJournalierGreaterThanEqual(Double tarif);
    Vehicule findByImmatriculation(String immatriculation);
    List<Vehicule> findByAgenceEffectifMin(Integer effectif);
    List<String> findAllMarques();
    List<Vehicule> findVehiculesTarifSuperieurMoyenne();
    Vehicule ajouterVehiculeParDefaut();
}
