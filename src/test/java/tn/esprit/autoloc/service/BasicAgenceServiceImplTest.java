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
class BasicAgenceServiceImplTest {

    @Mock
    private IAgenceRepository agenceRepository;

    @InjectMocks
    private BasicAgenceServiceImpl basicAgenceService;

    private Agence buildValidAgence(Long id) {
        Agence agence = new Agence();
        agence.setIdAgence(id);
        agence.setNom("Agence Basic");
        agence.setVille("Tunis");
        agence.setAdresse("Lac 1");
        agence.setTelephone("71111111");
        return agence;
    }

    @Test
    void check_shouldValidateFields() {
        assertThat(basicAgenceService.check(null, true)).isFalse();
        assertThat(basicAgenceService.check(buildValidAgence(null), true)).isTrue();

        Agence invalid = buildValidAgence(null);
        invalid.setTelephone("");
        assertThat(basicAgenceService.check(invalid, true)).isFalse();
    }

    @Test
    void create_shouldValidateAndSave() {
        Agence valid = buildValidAgence(null);
        when(agenceRepository.save(valid)).thenReturn(valid);
        assertThat(basicAgenceService.create(valid)).isSameAs(valid);

        assertThatThrownBy(() -> basicAgenceService.create(null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> basicAgenceService.create(buildValidAgence(1L)))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> basicAgenceService.create(new Agence()))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void findByIdAndFindAll_shouldWorkAndThrowOnInvalid() {
        Agence agence = buildValidAgence(1L);
        when(agenceRepository.findById(1L)).thenReturn(Optional.of(agence));
        assertThat(basicAgenceService.findById(1L)).isSameAs(agence);

        when(agenceRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> basicAgenceService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
        assertThatThrownBy(() -> basicAgenceService.findById(null))
                .isInstanceOf(IllegalArgumentException.class);

        when(agenceRepository.findAll()).thenReturn(List.of(agence));
        assertThat(basicAgenceService.findAll()).containsExactly(agence);
    }

    @Test
    void update_shouldValidateAndSave() {
        Agence existing = buildValidAgence(1L);
        when(agenceRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(agenceRepository.save(any(Agence.class))).thenAnswer(inv -> inv.getArgument(0));

        Agence payload = buildValidAgence(null);
        payload.setVille("Sousse");
        Agence updated = basicAgenceService.update(1L, payload);
        assertThat(updated.getVille()).isEqualTo("Sousse");

        assertThatThrownBy(() -> basicAgenceService.update(1L, null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> basicAgenceService.update(1L, new Agence()))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void deleteById_shouldDetachRelationsAndDelete() {
        Agence agence = buildValidAgence(1L);
        Vehicule vehicule = new Vehicule();
        vehicule.setAgence(agence);
        Employe employe = new Employe();
        employe.setAgence(agence);
        agence.setVehicule(new HashSet<>(Set.of(vehicule)));
        agence.setEmploye(new HashSet<>(Set.of(employe)));

        when(agenceRepository.findById(1L)).thenReturn(Optional.of(agence));
        basicAgenceService.deleteById(1L);

        assertThat(vehicule.getAgence()).isNull();
        assertThat(employe.getAgence()).isNull();
        verify(agenceRepository).delete(agence);

        Agence empty = buildValidAgence(2L);
        empty.setVehicule(null);
        empty.setEmploye(null);
        when(agenceRepository.findById(2L)).thenReturn(Optional.of(empty));
        basicAgenceService.deleteById(2L);
        verify(agenceRepository).delete(empty);
    }

    @Test
    void hasVehiculesSimulerAndAjouterEmployes_shouldBehaveAsExpected() {
        Agence withV = buildValidAgence(1L);
        withV.setVehicule(Set.of(new Vehicule()));
        when(agenceRepository.findById(1L)).thenReturn(Optional.of(withV));
        assertThat(basicAgenceService.hasVehicules(1L)).isTrue();

        Agence withoutV = buildValidAgence(2L);
        withoutV.setVehicule(Set.of());
        when(agenceRepository.findById(2L)).thenReturn(Optional.of(withoutV));
        assertThat(basicAgenceService.hasVehicules(2L)).isFalse();

        assertThatThrownBy(() -> basicAgenceService.simuler(1L, 3, VehiculeOffre.STANDARD))
                .isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> basicAgenceService.simuler(withV, 3, VehiculeOffre.WEEKEND))
                .isInstanceOf(UnsupportedOperationException.class);

        assertThat(basicAgenceService.ajouterEmployes(1L, withV)).isNull();
    }

    @Test
    void queries_shouldHandleAllBranches() {
        Agence agence = buildValidAgence(1L);
        when(agenceRepository.findByNom("Basic")).thenReturn(List.of(agence));
        assertThat(basicAgenceService.findByNom("Basic")).isSameAs(agence);

        when(agenceRepository.findByNom("None")).thenReturn(List.of());
        assertThatThrownBy(() -> basicAgenceService.findByNom("None"))
                .isInstanceOf(ResourceNotFoundException.class);

        when(agenceRepository.findByNom("Dup")).thenReturn(List.of(agence, buildValidAgence(2L)));
        assertThatThrownBy(() -> basicAgenceService.findByNom("Dup"))
                .isInstanceOf(MultipleChoicesException.class);

        assertThatThrownBy(() -> basicAgenceService.findByNom(""))
                .isInstanceOf(IllegalArgumentException.class);

        when(agenceRepository.findByAdresseContainingIgnoreCase("Lac")).thenReturn(List.of(agence));
        assertThat(basicAgenceService.findByAdresseContaining("Lac")).containsExactly(agence);
        assertThatThrownBy(() -> basicAgenceService.findByAdresseContaining(" "))
                .isInstanceOf(IllegalArgumentException.class);

        AgenceVehiculeCountDTO dto = new AgenceVehiculeCountDTO(1L, "Agence Basic", 1L);
        when(agenceRepository.findAgencesWithVehiculeCount()).thenReturn(List.of(dto));
        assertThat(basicAgenceService.findAgencesWithVehiculeCount()).containsExactly(dto);
    }
}
