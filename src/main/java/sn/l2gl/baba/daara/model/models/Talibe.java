package sn.l2gl.baba.daara.model.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/**
 * MODELE — Talibe (eleve) rattache a une classe.
 * Relation : un talibe appartient a UNE classe (ManyToOne obligatoire).
 */
@Entity
@Table(name = "talibes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Talibe {

    // Cle primaire : matricule unique saisi par l'utilisateur (ex : T0001)
    @Id
    @Column(length = 200, unique = true)
    private String matricule;

    @Column(nullable = false)
    private String prenom;

    @Column(nullable = false)
    private String nom;

    private LocalDate dateNaissance;

    private String nomTuteur;

    private String telephoneTuteur;

    // Plusieurs talibes -> une classe. EAGER : la classe est chargee avec le talibe.
    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "classe_code")
    private Classe classe;

    // Affichage pratique dans les listes deroulantes (JComboBox)
    @Override
    public String toString() {
        return matricule + " - " + prenom + " " + nom;
    }
}
