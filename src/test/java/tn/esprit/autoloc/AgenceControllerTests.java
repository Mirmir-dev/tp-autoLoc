package tn.esprit.autoloc;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.domain.enums.CategorieVehicule;
import tn.esprit.autoloc.domain.enums.StatutVehicule;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.service.IAgenceService;
import tn.esprit.autoloc.service.IVehiculeService;

import java.util.HashSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
class AgenceControllerTests {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private IAgenceRepository agenceRepository;

    @Autowired
    private IVehiculeService vehiculeService;

    @Autowired
    @Qualifier("basicAgenceServiceImpl")
    private IAgenceService basicAgenceService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void testAgenceCrudSimulationAndOpenApi() throws Exception {
        int ts = (int) System.currentTimeMillis();

        // 1. Liste (GET /agences -> 200 OK, non-cyclic JSON)
        mockMvc.perform(get("/agences"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));

        // 2. Ajout-sans-id (POST /agences -> 201 Created)
        String validJson = """
                {
                  "nom": "Agence REST %d",
                  "ville": "Sousse",
                  "adresse": "Corniche %d",
                  "telephone": "73123456"
                }
                """.formatted(ts, ts);

        mockMvc.perform(post("/agences")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idAgence").isNumber())
                .andExpect(jsonPath("$.nom").value("Agence REST " + ts));

        // 3. Ajout-avec-id (POST /agences -> 400 Bad Request)
        String withIdJson = """
                {
                  "idAgence": 999,
                  "nom": "Agence Avec ID",
                  "ville": "Tunis",
                  "adresse": "Centre Urbain Nord",
                  "telephone": "71000000"
                }
                """;

        mockMvc.perform(post("/agences")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(withIdJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statut").value(400));

        // Create an agency with a vehicle (200.0 DT/day) to test simulation, consultation, update, and deletion
        Agence agenceWithVehicule = new Agence();
        agenceWithVehicule.setNom("Agence SimTest " + ts);
        agenceWithVehicule.setVille("Tunis");
        agenceWithVehicule.setAdresse("Lac 2");
        agenceWithVehicule.setTelephone("71999888");

        Vehicule vehicule = new Vehicule();
        vehicule.setImmatriculation("SIM-" + ts);
        vehicule.setMarque("Peugeot");
        vehicule.setModele("208");
        vehicule.setCategorie(CategorieVehicule.CITADINE);
        vehicule.setTarifJournalier(200.0);
        vehicule.setStatut(StatutVehicule.DISPONIBLE);
        vehicule.setAgence(agenceWithVehicule);

        Set<Vehicule> vehicules = new HashSet<>();
        vehicules.add(vehicule);
        agenceWithVehicule.setVehicule(vehicules);
        Agence saved = agenceRepository.save(agenceWithVehicule);
        Long id = saved.getIdAgence();

        // Verify calculTarif rules directly
        assertThat(vehiculeService.calculTarif(vehicule, 5, VehiculeOffre.STANDARD)).isEqualTo(1000.0);
        assertThat(vehiculeService.calculTarif(vehicule, 5, VehiculeOffre.WEEKEND)).isEqualTo(800.0);
        assertThat(vehiculeService.calculTarif(vehicule, 10, VehiculeOffre.LONGUE_DUREE)).isEqualTo(1500.0);
        // 20 days * (200 * 0.75 = 150) = 3000 > 2000 -> 3000 * 0.95 = 2850.0
        assertThat(vehiculeService.calculTarif(vehicule, 20, VehiculeOffre.LONGUE_DUREE)).isEqualTo(2850.0);

        // Verify BasicAgenceServiceImpl throws exception on simuler
        assertThatThrownBy(() -> basicAgenceService.simuler(id, 5, VehiculeOffre.STANDARD))
                .isInstanceOf(UnsupportedOperationException.class);

        // Three REST simulation tests passing nbJours and offre in URL (STANDARD, WEEKEND, LONGUE_DUREE)
        mockMvc.perform(get("/agences/{id}/simuler", id)
                        .param("nbJours", "5")
                        .param("offre", "STANDARD"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Nom : Agence SimTest " + ts)))
                .andExpect(content().string(containsString("Total tarif : 1000.0")));

        mockMvc.perform(get("/agences/{id}/simuler", id)
                        .param("nbJours", "5")
                        .param("offre", "WEEKEND"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Total tarif : 800.0")));

        mockMvc.perform(get("/agences/{id}/simuler", id)
                        .param("nbJours", "20")
                        .param("offre", "LONGUE_DUREE"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Total tarif : 2850.0")));

        // 4. Consultation-existant (GET /agences/{id} -> 200 OK)
        mockMvc.perform(get("/agences/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idAgence").value(id));

        // 5. Consultation-inexistant (GET /agences/999999 -> 404 Not Found)
        mockMvc.perform(get("/agences/{id}", 999999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.statut").value(404))
                .andExpect(jsonPath("$.message").value("Agence introuvable avec l'identifiant 999999"));

        // 6. Modification-existant (PUT /agences/{id} -> 200 OK) & Modification-inexistant (404)
        String updateJson = """
                {
                  "nom": "Agence Modifiee %d",
                  "ville": "Sfax",
                  "adresse": "Route de Tunis",
                  "telephone": "74111222"
                }
                """.formatted(ts);

        mockMvc.perform(put("/agences/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ville").value("Sfax"));

        mockMvc.perform(put("/agences/{id}", 999999L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.statut").value(404));

        // 7. Suppression-existant avec vehicules (DELETE /agences/{id} -> 204 No Content) & Suppression-inexistant (404)
        mockMvc.perform(delete("/agences/{id}", id))
                .andExpect(status().isNoContent());

        mockMvc.perform(delete("/agences/{id}", 999999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.statut").value(404));

        // 8. SpringDoc OpenAPI specification (GET /v3/api-docs -> 200 OK)
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("AutoLoc API"))
                .andExpect(jsonPath("$.info.version").value("1.0.0"));
    }

}
