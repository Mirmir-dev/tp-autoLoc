package tn.esprit.autoloc.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Set;

@Entity
@Table(name = "agence")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Agence {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idAgence;
    private String nom;
    private String ville;
    private String adresse;
    private String telephone;

    private Integer effectif = 0;

    @OneToMany(cascade = CascadeType.ALL, mappedBy = "agence")
    @JsonIgnore
    private Set<Employe> employe;

    @OneToMany(cascade = CascadeType.ALL, mappedBy = "agence")
    @JsonIgnore
    private Set<Vehicule> vehicule;

    public void addEmploye(Employe e){
        employe.add(e);
        e.setAgence(this);
    }
    public void removeEmploye(Employe e){
        employe.remove(e);
        e.setAgence(null);
    }

}
