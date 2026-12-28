package tn.esprit.autoloc.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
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
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AgenceServiceImplTest {

    @Mock
    private IAgenceRepository agenceRepository;

    @Mock
    private IVehiculeService vehiculeService;

    @Mock
    private IEmployeService employeService;

    @InjectMocks
    private AgenceServiceImpl agenceService;

    private Agence buildValidAgence(Long id) {
        Agence agence = new Agence();
        agence.setIdAgence(id);
        agence.setNom("Agence Centrale");
        agence.setVille("Tunis");
        agence.setAdresse("Avenue Habib Bourguiba");
        agence.setTelephone("71000000");
        agence.setEffectif(2);
        return agence;
    }

    @Test
    void check_shouldValidateFields() {
        assertThat(agenceService.check(null, true)).isFalse();
        assertThat(agenceService.check(buildValidAgence(null), true)).isTrue();

        Agence missingNom = buildValidAgence(null);
        missingNom.setNom(" ");
        assertThat(agenceService.check(missingNom, true)).isFalse();

        Agence missingVille = buildValidAgence(null);
        missingVille.setVille(null);
        assertThat(agenceService.check(missingVille, true)).isFalse();

        Agence missingAdresse = buildValidAgence(null);
        missingAdresse.setAdresse("");
        assertThat(agenceService.check(missingAdresse, true)).isFalse();

        Agence missingTel = buildValidAgence(null);
        missingTel.setTelephone(null);
        assertThat(agenceService.check(missingTel, true)).isFalse();
    }

    @Test
    void createAndUpdate_shouldSucceedAndValidateErrors() {
        Agence valid = buildValidAgence(null);
        when(agenceRepository.save(any(Agence.class))).thenAnswer(inv -> inv.getArgument(0));

        assertThat(agenceService.create(valid)).isSameAs(valid);

        assertThatThrownBy(() -> agenceService.create(null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> agenceService.create(buildValidAgence(1L)))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> agenceService.create(new Agence()))
                .isInstanceOf(IllegalArgumentException.class);

        Agence existing = buildValidAgence(1L);
        when(agenceRepository.findById(1L)).thenReturn(Optional.of(existing));
        Agence updatePayload = buildValidAgence(null);
        updatePayload.setVille("Sfax");

        Agence updated = agenceService.update(1L, updatePayload);
        assertThat(updated.getVille()).isEqualTo("Sfax");

        assertThatThrownBy(() -> agenceService.update(1L, null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> agenceService.update(1L, new Agence()))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void deleteById_shouldDetachVehiculesAndEmployes() {
        Agence agence = buildValidAgence(1L);
        Vehicule vehicule = new Vehicule();
        vehicule.setAgence(agence);
        Employe employe = new Employe();
        employe.setAgence(agence);
        agence.setVehicule(new HashSet<>(Set.of(vehicule)));
        agence.setEmploye(new HashSet<>(Set.of(employe)));

        when(agenceRepository.findById(1L)).thenReturn(Optional.of(agence));

        agenceService.deleteById(1L);

        assertThat(vehicule.getAgence()).isNull();
        assertThat(employe.getAgence()).isNull();
        assertThat(agence.getVehicule()).isEmpty();
        assertThat(agence.getEmploye()).isEmpty();
        verify(agenceRepository).delete(agence);
    }

    @Test
    void deleteById_whenCollectionsNull_shouldDelete() {
        Agence agence = buildValidAgence(2L);
        agence.setVehicule(null);
        agence.setEmploye(null);
        when(agenceRepository.findById(2L)).thenReturn(Optional.of(agence));

        agenceService.deleteById(2L);

        verify(agenceRepository).delete(agence);
    }

    @Test
    void hasVehicules_shouldReturnTrueOrFalse() {
        Agence withVehicule = buildValidAgence(1L);
        withVehicule.setVehicule(new HashSet<>(Set.of(new Vehicule())));
        when(agenceRepository.findById(1L)).thenReturn(Optional.of(withVehicule));
        assertThat(agenceService.hasVehicules(1L)).isTrue();

        Agence emptyVehicules = buildValidAgence(2L);
        emptyVehicules.setVehicule(new HashSet<>());
        when(agenceRepository.findById(2L)).thenReturn(Optional.of(emptyVehicules));
        assertThat(agenceService.hasVehicules(2L)).isFalse();

        Agence nullVehicules = buildValidAgence(3L);
        nullVehicules.setVehicule(null);
        when(agenceRepository.findById(3L)).thenReturn(Optional.of(nullVehicules));
        assertThat(agenceService.hasVehicules(3L)).isFalse();
    }

    @Test
    void simuler_shouldCalculateTotalWithAndWithoutVehicules() {
        Agence agence = buildValidAgence(1L);
        Vehicule v1 = new Vehicule();
        agence.setVehicule(Set.of(v1));

        when(agenceRepository.findById(1L)).thenReturn(Optional.of(agence));
        when(vehiculeService.calculTarif(v1, 3, VehiculeOffre.STANDARD)).thenReturn(300.0);

        String report = agenceService.simuler(1L, 3, VehiculeOffre.STANDARD);
        assertThat(report).contains("Total tarif : 300.0").contains("Agence Centrale");

        Agence noVehicule = buildValidAgence(2L);
        noVehicule.setVehicule(null);
        assertThat(agenceService.simuler(noVehicule, 2, VehiculeOffre.WEEKEND))
                .contains("Total tarif : 0.0");
    }

    @Test
    void ajouterEmployes_shouldCreateEmployesAndUpdateEffectif() {
        Agence existing = buildValidAgence(1L);
        existing.setEmploye(new HashSet<>());

        Employe e1 = new Employe();
        e1.setNom("Ali");
        Agence payload = buildValidAgence(null);
        payload.setEmploye(new HashSet<>(Set.of(e1)));

        when(agenceRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(agenceRepository.save(any(Agence.class))).thenAnswer(inv -> inv.getArgument(0));

        Agence result = agenceService.ajouterEmployes(1L, payload);

        assertThat(result.getEffectif()).isEqualTo(1);
        verify(employeService).create(e1);

        Agence nullEmpPayload = buildValidAgence(null);
        nullEmpPayload.setEmploye(null);
        Agence resultEmpty = agenceService.ajouterEmployes(1L, nullEmpPayload);
        assertThat(resultEmpty.getEffectif()).isZero();
    }

    @Test
    void findByNom_shouldHandleFoundNotFoundMultipleAndBlank() {
        Agence agence = buildValidAgence(1L);
        when(agenceRepository.findByNom("Centrale")).thenReturn(List.of(agence));
        assertThat(agenceService.findByNom("Centrale")).isSameAs(agence);

        when(agenceRepository.findByNom("Inconnue")).thenReturn(List.of());
        assertThatThrownBy(() -> agenceService.findByNom("Inconnue"))
                .isInstanceOf(ResourceNotFoundException.class);

        when(agenceRepository.findByNom("Dup")).thenReturn(List.of(agence, buildValidAgence(2L)));
        assertThatThrownBy(() -> agenceService.findByNom("Dup"))
                .isInstanceOf(MultipleChoicesException.class);

        assertThatThrownBy(() -> agenceService.findByNom(" "))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void findByAdresseContainingAndVehiculeCount_shouldDelegate() {
        Agence agence = buildValidAgence(1L);
        when(agenceRepository.findByAdresseContainingIgnoreCase("Bourguiba")).thenReturn(List.of(agence));
        assertThat(agenceService.findByAdresseContaining("Bourguiba")).containsExactly(agence);

        assertThatThrownBy(() -> agenceService.findByAdresseContaining(""))
                .isInstanceOf(IllegalArgumentException.class);

        AgenceVehiculeCountDTO dto = new AgenceVehiculeCountDTO(1L, "Agence Centrale", 3L);
        when(agenceRepository.findAgencesWithVehiculeCount()).thenReturn(List.of(dto));
        assertThat(agenceService.findAgencesWithVehiculeCount()).containsExactly(dto);
    }
}
