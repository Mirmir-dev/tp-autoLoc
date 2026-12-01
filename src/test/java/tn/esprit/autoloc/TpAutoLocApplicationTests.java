package tn.esprit.autoloc;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.repository.CrudRepository;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.domain.enums.CategorieVehicule;
import tn.esprit.autoloc.domain.enums.StatutVehicule;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IClientRepository;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;
import tn.esprit.autoloc.service.IAgenceService;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@SpringBootTest
class TpAutoLocApplicationTests {

    @Autowired
    private IAgenceRepository basicAgenceRepository;

    @Autowired
    private IAgenceRepository fullAgenceRepository;

    @Autowired
    private IAgenceService agenceService;

    @Autowired
    private IClientRepository clientRepository;

    @Autowired
    private IVehiculeRepository vehiculeRepository;

    @Autowired
    private IReservationRepository reservationRepository;

    @Test
    void contextLoads() {
    }

    private Agence addAgence(CrudRepository<Agence, Long> repository) {
        int timestamp = (int) System.currentTimeMillis();

        Agence agence = new Agence();
        agence.setNom("Agence_" + timestamp);
        agence.setVille("Tunis");
        agence.setAdresse("Rue de la Liberte " + timestamp);
        agence.setTelephone("20" + String.valueOf(Math.abs(timestamp)).substring(0, Math.min(6, String.valueOf(Math.abs(timestamp)).length())));

        Vehicule vehicule = new Vehicule();
        vehicule.setImmatriculation("MAT-" + timestamp);
        vehicule.setMarque("Renault");
        vehicule.setModele("Clio");
        vehicule.setCategorie(CategorieVehicule.CITADINE);
        vehicule.setTarifJournalier(120.00);
        vehicule.setStatut(StatutVehicule.DISPONIBLE);
        vehicule.setAgence(agence);

        Set<Vehicule> vehicules = new HashSet<>();
        vehicules.add(vehicule);
        agence.setVehicule(vehicules);

        Agence saved = repository.save(agence);
        System.out.println("Agence ajoutee via " + repository.getClass().getSimpleName() + " : " + saved);
        return saved;
    }

    @Test
    void basicAddAgence() {
        System.out.println("=== basicAddAgence ===");
        Agence saved = addAgence(basicAgenceRepository);
        assertThat(saved).isNotNull();
        assertThat(saved.getIdAgence()).isNotNull();
    }

    @Test
    void fullAddAgence() {
        System.out.println("=== fullAddAgence ===");
        Agence saved = addAgence(fullAgenceRepository);
        assertThat(saved).isNotNull();
        assertThat(saved.getIdAgence()).isNotNull();
    }

    private void loadAgence(CrudRepository<Agence, Long> repository) {
        System.out.println("=== loadAgence avec depot : " + repository.getClass().getSimpleName() + " (interface CrudRepository) ===");
        Iterable<Agence> agences = repository.findAll();
        for (Agence agence : agences) {
            System.out.println("Agence : [id=" + agence.getIdAgence() + ", nom=" + agence.getNom() + ", ville=" + agence.getVille() + ", adresse=" + agence.getAdresse() + ", tel=" + agence.getTelephone() + "]");
        }
    }

    @Test
    void basicLoadAgence() {
        System.out.println("=== basicLoadAgence ===");
        loadAgence(basicAgenceRepository);
    }

    @Test
    void fullLoadAgence() {
        System.out.println("=== fullLoadAgence ===");
        loadAgence(fullAgenceRepository);
    }

    @Test
    void loadSortedAgences() {
        System.out.println("=== loadSortedAgences (tri par id decroissant) ===");
        List<Agence> agences = fullAgenceRepository.findAll(Sort.by("idAgence").descending());
        for (Agence agence : agences) {
            System.out.println("Agence : [id=" + agence.getIdAgence() + ", nom=" + agence.getNom() + ", ville=" + agence.getVille() + ", adresse=" + agence.getAdresse() + ", tel=" + agence.getTelephone() + "]");
        }
    }

    @Test
    void loadPagedAgences() {
        System.out.println("=== loadPagedAgences (lot de 2, tri par id decroissant) ===");
        PageRequest pageRequest = PageRequest.of(0, 2, Sort.by("idAgence").descending());
        Page<Agence> page = fullAgenceRepository.findAll(pageRequest);

        System.out.println("Nombre total de pages : " + page.getTotalPages());
        System.out.println("Page en cours : " + page.getNumber());
        System.out.println("Nombre total d'elements : " + page.getTotalElements());

        for (Agence agence : page.getContent()) {
            System.out.println("Agence : [id=" + agence.getIdAgence() + ", nom=" + agence.getNom() + ", ville=" + agence.getVille() + ", adresse=" + agence.getAdresse() + ", tel=" + agence.getTelephone() + "]");
        }
    }

    @Test
    void createAgence() {
        System.out.println("=== createAgence via agenceService ===");
        int timestamp = (int) System.currentTimeMillis();

        Agence agence = new Agence();
        agence.setNom("Agence_Service_" + timestamp);
        agence.setVille("Tunis");
        agence.setAdresse("Avenue Habib Bourguiba " + timestamp);
        agence.setTelephone("71" + String.valueOf(Math.abs(timestamp)).substring(0, Math.min(6, String.valueOf(Math.abs(timestamp)).length())));

        Agence created = agenceService.create(agence);
        System.out.println("Agence creee via " + agenceService.getClass().getSimpleName()
                + " : [id=" + created.getIdAgence() + ", nom=" + created.getNom()
                + ", ville=" + created.getVille() + ", adresse=" + created.getAdresse()
                + ", tel=" + created.getTelephone() + "]");

        assertThat(created).isNotNull();
        assertThat(created.getIdAgence()).isNotNull();
    }

    @Test
    void TestClientRepository() {
        System.out.println("******* Client Repository *******");
        Client client1 = new Client();
        client1.setNom("Ben Ammar");
        client1.setPrenom("Mehdi");
        client1.setEmail("mehdi.benammar" + System.currentTimeMillis() + "@email.com");

        Client client2 = new Client();
        client2.setNom("Trabelsi");
        client2.setPrenom("Yasmine");
        client2.setEmail("yasmine.trabelsi" + System.currentTimeMillis() + "@email.com");

        Client savedClient1 = clientRepository.save(client1);
        Client savedClient2 = clientRepository.save(client2);

        Long id1 = savedClient1.getIdClient();

        System.out.println("=== Liste de tous les clients ===");
        clientRepository.findAll().forEach(System.out::println);

        System.out.println("=== Recherche du client 1 par ID (findById) ===");
        Client foundClient = clientRepository.findById(id1).orElse(null);
        System.out.println(foundClient);
        assertThat(foundClient).isNotNull();

        boolean existeDEja = clientRepository.existsById(id1);
        boolean existePas = clientRepository.existsById(999999L);

        System.out.println("=== Test existsById ===");
        System.out.println("L'ID " + id1 + " existe ? " + existeDEja);
        System.out.println("L'ID 999999 existe ? " + existePas);

        assertThat(existeDEja).isTrue();
        assertThat(existePas).isFalse();

        long nombreClients = clientRepository.count();
        System.out.println("=== Nombre total de clients (count) : " + nombreClients + " ===");
        assertThat(nombreClients).isGreaterThanOrEqualTo(2);

        clientRepository.deleteById(id1);
    }
}
