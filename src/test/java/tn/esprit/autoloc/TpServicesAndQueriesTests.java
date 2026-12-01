package tn.esprit.autoloc;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.domain.enums.CategorieVehicule;
import tn.esprit.autoloc.domain.enums.StatutVehicule;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IContratRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.repository.dto.AgenceVehiculeCountDTO;
import tn.esprit.autoloc.service.IAgenceService;
import tn.esprit.autoloc.service.IContratService;
import tn.esprit.autoloc.service.IVehiculeService;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@Transactional
class TpServicesAndQueriesTests {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private IAgenceRepository agenceRepository;

    @Autowired
    private IVehiculeRepository vehiculeRepository;

    @Autowired
    private IContratRepository contratRepository;

    @Autowired
    private IAgenceService agenceService;

    @Autowired
    private IVehiculeService vehiculeService;

    @Autowired
    private IContratService contratService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        this.mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    private Agence createAgence(String nom, String adresse, int effectif) {
        Agence a = new Agence();
        a.setNom(nom);
        a.setVille("Tunis");
        a.setAdresse(adresse);
        a.setTelephone("71000111");
        a.setEffectif(effectif);
        return agenceRepository.save(a);
    }

    private Vehicule createVehicule(String immat, String marque, String modele, double tarif, Agence agence) {
        Vehicule v = new Vehicule();
        v.setImmatriculation(immat);
        v.setMarque(marque);
        v.setModele(modele);
        v.setCategorie(CategorieVehicule.CITADINE);
        v.setTarifJournalier(tarif);
        v.setStatut(StatutVehicule.DISPONIBLE);
        v.setAgence(agence);
        return vehiculeRepository.save(v);
    }

    @Test
    void testFindAgenceByNomTroisCas() throws Exception {
        String uniqueName = "AgenceUnique_" + System.nanoTime();
        String duplicateName = "AgenceDup_" + System.nanoTime();
        String missingName = "AgenceInexistante_" + System.nanoTime();

        createAgence(uniqueName, "Avenue Habib Bourguiba", 5);
        createAgence(duplicateName, "Rue de Marseille 1", 3);
        createAgence(duplicateName, "Rue de Marseille 2", 4);

        // Cas 1 : Trouvée (200 OK)
        mockMvc.perform(get("/agences/nom").param("nom", uniqueName))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value(uniqueName));

        // Cas 2 : Introuvable (404 Not Found)
        mockMvc.perform(get("/agences/nom").param("nom", missingName))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.statut").value(404))
                .andExpect(jsonPath("$.message", containsString(missingName)));

        // Cas 3 : Choix multiples (300 Multiple Choices)
        mockMvc.perform(get("/agences/nom").param("nom", duplicateName))
                .andExpect(status().isMultipleChoices())
                .andExpect(jsonPath("$.statut").value(300))
                .andExpect(jsonPath("$.message", containsString(duplicateName)));
    }

    @Test
    void testFindAgencesByAdressePartielle() throws Exception {
        String token = "Corniche_" + System.nanoTime();
        createAgence("Agence Corniche A", "Route de la " + token + " Nord", 2);
        createAgence("Agence Corniche B", "Boulevard " + token + " Sud", 4);

        mockMvc.perform(get("/agences/adresse").param("adresse", token.toLowerCase()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void testFindVehiculesByTarifMinSortedDesc() throws Exception {
        createVehicule("TARIF-1-" + System.nanoTime(), "Renault", "Clio", 900.0, null);
        createVehicule("TARIF-2-" + System.nanoTime(), "BMW", "X5", 1500.0, null);
        createVehicule("TARIF-3-" + System.nanoTime(), "Audi", "A4", 1200.0, null);

        List<Vehicule> result = vehiculeService.findByTarifJournalierGreaterThanEqual(900.0);
        assertThat(result).hasSizeGreaterThanOrEqualTo(3);
        for (int i = 0; i < result.size() - 1; i++) {
            assertThat(result.get(i).getTarifJournalier())
                    .isGreaterThanOrEqualTo(result.get(i + 1).getTarifJournalier());
        }

        mockMvc.perform(get("/vehicules/tarif-min").param("tarif", "900"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()", greaterThanOrEqualTo(3)));
    }

    @Test
    void testFindVehiculeByImmatriculationJpql() throws Exception {
        String immat = "JPQL-" + System.nanoTime();
        createVehicule(immat, "Peugeot", "308", 140.0, null);

        mockMvc.perform(get("/vehicules/immatriculation").param("immatriculation", immat))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.immatriculation").value(immat));

        mockMvc.perform(get("/vehicules/immatriculation").param("immatriculation", "INCONNU-" + System.nanoTime()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.statut").value(404));
    }

    @Test
    void testFindVehiculesByAgenceEffectifMin() throws Exception {
        Agence petite = createAgence("Petite_" + System.nanoTime(), "Adresse P", 2);
        Agence grande = createAgence("Grande_" + System.nanoTime(), "Adresse G", 50);

        Vehicule vPetite = createVehicule("EFF-P-" + System.nanoTime(), "Fiat", "500", 80.0, petite);
        Vehicule vGrande = createVehicule("EFF-G-" + System.nanoTime(), "Mercedes", "C200", 300.0, grande);

        List<Vehicule> result = vehiculeService.findByAgenceEffectifMin(50);
        assertThat(result).extracting(Vehicule::getIdVehicule)
                .contains(vGrande.getIdVehicule())
                .doesNotContain(vPetite.getIdVehicule());

        mockMvc.perform(get("/vehicules/agence-effectif-min").param("effectif", "50"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].immatriculation", hasItem(vGrande.getImmatriculation())));
    }

    @Test
    void testFindAllMarquesAndTarifSuperieurMoyenne() throws Exception {
        String marqueUnique = "MarqueTest_" + System.nanoTime();
        createVehicule("MRQ-1-" + System.nanoTime(), marqueUnique, "M1", 50.0, null);
        createVehicule("MRQ-2-" + System.nanoTime(), marqueUnique, "M2", 5000.0, null);

        mockMvc.perform(get("/vehicules/marques"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasItem(marqueUnique)));

        List<Vehicule> aboveAvg = vehiculeService.findVehiculesTarifSuperieurMoyenne();
        assertThat(aboveAvg).isNotEmpty();
        assertThat(aboveAvg.get(0).getTarifJournalier()).isGreaterThanOrEqualTo(5000.0);
        for (int i = 0; i < aboveAvg.size() - 1; i++) {
            assertThat(aboveAvg.get(i).getTarifJournalier())
                    .isGreaterThanOrEqualTo(aboveAvg.get(i + 1).getTarifJournalier());
        }

        mockMvc.perform(get("/vehicules/tarif-superieur-moyenne"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()", greaterThanOrEqualTo(1)));
    }

    @Test
    void testFindAgencesWithVehiculeCount() throws Exception {
        Agence agence = createAgence("AgenceCount_" + System.nanoTime(), "Adresse Count", 10);
        createVehicule("CNT-1-" + System.nanoTime(), "Kia", "Picanto", 90.0, agence);
        createVehicule("CNT-2-" + System.nanoTime(), "Kia", "Sportage", 180.0, agence);

        List<AgenceVehiculeCountDTO> counts = agenceService.findAgencesWithVehiculeCount();
        AgenceVehiculeCountDTO found = counts.stream()
                .filter(dto -> dto.idAgence().equals(agence.getIdAgence()))
                .findFirst()
                .orElseThrow();
        assertThat(found.nom()).isEqualTo(agence.getNom());
        assertThat(found.nombreVehicules()).isEqualTo(2L);

        mockMvc.perform(get("/agences/vehicules-count"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].nom", hasItem(agence.getNom())));
    }

    @Test
    void testAjouterVehiculeParDefaut() throws Exception {
        String todayPrefix = "DEF-" + DateTimeFormatter.ofPattern("yyyyMMdd")
                .format(LocalDate.now(Clock.systemUTC()));

        mockMvc.perform(post("/vehicules/defaut"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idVehicule").isNumber())
                .andExpect(jsonPath("$.immatriculation", containsString(todayPrefix)));
    }

    @Test
    void testFindContratsAnneeEnCours() throws Exception {
        LocalDate now = LocalDate.now(Clock.systemUTC());
        Contrat currentYear = new Contrat();
        currentYear.setDateSignature(now);
        currentYear.setMontantTotal(new BigDecimal("450.00"));
        currentYear.setValide(true);
        currentYear = contratRepository.save(currentYear);

        Contrat previousYear = new Contrat();
        previousYear.setDateSignature(now.minusYears(1));
        previousYear.setMontantTotal(new BigDecimal("300.00"));
        previousYear.setValide(true);
        previousYear = contratRepository.save(previousYear);

        List<Contrat> contrats = contratService.findContratsAnneeEnCours();
        assertThat(contrats).extracting(Contrat::getIdContrat)
                .contains(currentYear.getIdContrat())
                .doesNotContain(previousYear.getIdContrat());

        mockMvc.perform(get("/contrats/annee-en-cours"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].idContrat", hasItem(currentYear.getIdContrat().intValue())));
    }
}
