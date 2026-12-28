package tn.esprit.autoloc.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.domain.enums.CategorieVehicule;
import tn.esprit.autoloc.domain.enums.StatutVehicule;
import tn.esprit.autoloc.exception.MultipleChoicesException;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IEquipementRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VehiculeServiceUnitTest {

    @Mock
    private IVehiculeRepository vehiculeRepository;

    @Mock
    private IAgenceRepository agenceRepository;

    @Mock
    private IEquipementRepository equipementRepository;

    @InjectMocks
    private VehiculeServiceImpl vehiculeService;

    private Vehicule buildValidVehicule(Long id) {
        Vehicule v = new Vehicule();
        v.setIdVehicule(id);
        v.setImmatriculation("123-TUN-456");
        v.setMarque("Peugeot");
        v.setModele("208");
        v.setCategorie(CategorieVehicule.CITADINE);
        v.setTarifJournalier(100.0);
        v.setStatut(StatutVehicule.DISPONIBLE);
        v.setEquipement(new HashSet<>());
        return v;
    }

    @Test
    void checkAndCrud_shouldCoverAllValidationBranches() {
        assertThat(vehiculeService.check(null, true)).isFalse();
        assertThat(vehiculeService.check(buildValidVehicule(null), true)).isTrue();

        Vehicule invalidTarif = buildValidVehicule(null);
        invalidTarif.setTarifJournalier(0.0);
        assertThat(vehiculeService.check(invalidTarif, true)).isFalse();

        Vehicule nullTarif = buildValidVehicule(null);
        nullTarif.setTarifJournalier(null);
        assertThat(vehiculeService.check(nullTarif, true)).isFalse();

        Vehicule existing = buildValidVehicule(1L);
        when(vehiculeRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(vehiculeRepository.save(any(Vehicule.class))).thenAnswer(inv -> inv.getArgument(0));

        Vehicule updated = vehiculeService.update(1L, buildValidVehicule(null));
        assertThat(updated.getMarque()).isEqualTo("Peugeot");

        when(vehiculeRepository.existsById(1L)).thenReturn(true);
        vehiculeService.deleteById(1L);
        verify(vehiculeRepository).deleteById(1L);

        when(vehiculeRepository.existsById(99L)).thenReturn(false);
        assertThatThrownBy(() -> vehiculeService.deleteById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
        assertThatThrownBy(() -> vehiculeService.deleteById(null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void calculTarif_shouldCoverAllOffersAndErrors() {
        Vehicule v = buildValidVehicule(1L);
        v.setTarifJournalier(200.0);

        assertThat(vehiculeService.calculTarif(v, 5)).isEqualTo(1000.0);
        assertThat(vehiculeService.calculTarif(v, 5, VehiculeOffre.WEEKEND)).isEqualTo(800.0);
        assertThat(vehiculeService.calculTarif(v, 10, VehiculeOffre.LONGUE_DUREE)).isEqualTo(1500.0);
        assertThat(vehiculeService.calculTarif(v, 20, VehiculeOffre.LONGUE_DUREE)).isEqualTo(2850.0);

        Vehicule nullTarif = buildValidVehicule(2L);
        nullTarif.setTarifJournalier(null);
        assertThat(vehiculeService.calculTarif(nullTarif, 3)).isZero();

        assertThatThrownBy(() -> vehiculeService.calculTarif(null, 3, VehiculeOffre.STANDARD))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> vehiculeService.calculTarif(v, 0, VehiculeOffre.STANDARD))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> vehiculeService.calculTarif(v, 3, null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void affectationsAndDesaffectation_shouldUpdateAssociations() {
        Vehicule v = buildValidVehicule(1L);
        Agence a = new Agence();
        a.setIdAgence(2L);
        Equipement e = new Equipement();
        e.setIdEquipement(3L);

        when(vehiculeRepository.findById(1L)).thenReturn(Optional.of(v));
        when(agenceRepository.findById(2L)).thenReturn(Optional.of(a));
        when(equipementRepository.findById(3L)).thenReturn(Optional.of(e));

        assertThat(vehiculeService.affecterAgence(1L, 2L).getAgence()).isSameAs(a);
        assertThat(vehiculeService.desaffecter(1L).getAgence()).isNull();
        assertThat(vehiculeService.affecterEquipement(1L, 3L).getEquipement()).contains(e);
    }

    @Test
    void queriesAndDefaultCreation_shouldCoverAllBranches() {
        Vehicule v = buildValidVehicule(1L);

        when(vehiculeRepository.findByTarifJournalierGreaterThanEqualOrderByTarifJournalierDesc(50.0))
                .thenReturn(List.of(v));
        assertThat(vehiculeService.findByTarifJournalierGreaterThanEqual(50.0)).containsExactly(v);
        assertThatThrownBy(() -> vehiculeService.findByTarifJournalierGreaterThanEqual(null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> vehiculeService.findByTarifJournalierGreaterThanEqual(-1.0))
                .isInstanceOf(IllegalArgumentException.class);

        when(vehiculeRepository.findByImmatriculationJpql("123-TUN-456")).thenReturn(List.of(v));
        assertThat(vehiculeService.findByImmatriculation("123-TUN-456")).isSameAs(v);
        when(vehiculeRepository.findByImmatriculationJpql("NONE")).thenReturn(List.of());
        assertThatThrownBy(() -> vehiculeService.findByImmatriculation("NONE"))
                .isInstanceOf(ResourceNotFoundException.class);
        when(vehiculeRepository.findByImmatriculationJpql("DUP")).thenReturn(List.of(v, buildValidVehicule(2L)));
        assertThatThrownBy(() -> vehiculeService.findByImmatriculation("DUP"))
                .isInstanceOf(MultipleChoicesException.class);
        assertThatThrownBy(() -> vehiculeService.findByImmatriculation(""))
                .isInstanceOf(IllegalArgumentException.class);

        when(vehiculeRepository.findByAgenceEffectifGreaterThanEqual(2)).thenReturn(List.of(v));
        assertThat(vehiculeService.findByAgenceEffectifMin(2)).containsExactly(v);
        assertThatThrownBy(() -> vehiculeService.findByAgenceEffectifMin(null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> vehiculeService.findByAgenceEffectifMin(-1))
                .isInstanceOf(IllegalArgumentException.class);

        when(vehiculeRepository.findAllMarques()).thenReturn(List.of("Peugeot"));
        assertThat(vehiculeService.findAllMarques()).containsExactly("Peugeot");

        when(vehiculeRepository.findVehiculesTarifSuperieurMoyenne()).thenReturn(List.of(v));
        assertThat(vehiculeService.findVehiculesTarifSuperieurMoyenne()).containsExactly(v);

        when(vehiculeRepository.save(any(Vehicule.class))).thenAnswer(inv -> inv.getArgument(0));
        Vehicule created = vehiculeService.ajouterVehiculeParDefaut();
        assertThat(created.getImmatriculation()).startsWith("DEF-");
        assertThat(created.getMarque()).isEqualTo("Toyota");
    }
}
