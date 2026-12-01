package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.Vehicule;

import java.util.List;

public interface IVehiculeRepository extends JpaRepository<Vehicule, Long> {
    List<Vehicule> findByTarifJournalierGreaterThanEqualOrderByTarifJournalierDesc(Double tarif);

    @Query("SELECT v FROM Vehicule v WHERE v.immatriculation = :immatriculation")
    List<Vehicule> findByImmatriculationJpql(@Param("immatriculation") String immatriculation);

    @Query("SELECT v FROM Vehicule v WHERE v.agence.effectif >= :effectif")
    List<Vehicule> findByAgenceEffectifGreaterThanEqual(@Param("effectif") Integer effectif);

    @Query("SELECT DISTINCT v.marque FROM Vehicule v WHERE v.marque IS NOT NULL ORDER BY v.marque ASC")
    List<String> findAllMarques();

    @Query("SELECT v FROM Vehicule v WHERE v.tarifJournalier > (SELECT AVG(v2.tarifJournalier) FROM Vehicule v2) ORDER BY v.tarifJournalier DESC")
    List<Vehicule> findVehiculesTarifSuperieurMoyenne();
}
