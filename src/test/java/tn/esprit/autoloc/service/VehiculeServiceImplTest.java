package tn.esprit.autoloc.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class VehiculeServiceImplTest {

    @Autowired IVehiculeService vehiculeService;
    @Autowired IVehiculeRepository vehiculeRepository;
    @Autowired IAgenceRepository agenceRepository;

    @Test
    void desaffecter_le_vehicule_existe_encore_sans_agence() {

        Vehicule vehicule = vehiculeRepository.findAll().get(0);
        Agence agence = agenceRepository.findAll().get(0);
        Long id = vehicule.getIdVehicule();


        vehiculeService.affecterAgence(id, agence.getIdAgence());
        assertNotNull(vehiculeRepository.findById(id).orElseThrow().getAgence());


        vehiculeService.desaffecter(id);


        assertTrue(vehiculeRepository.existsById(id));
        assertNull(vehiculeRepository.findById(id).orElseThrow().getAgence());
    }
}