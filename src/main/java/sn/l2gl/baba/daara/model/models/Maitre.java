package sn.l2gl.baba.daara.model.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * MODELE — Maitre (serigne) qui encadre des classes.
 * La cle primaire est un matricule saisi par l'utilisateur (ex : M001).
 */
@Entity
@Table(name = "maitres")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Maitre {

    // Cle primaire : matricule unique saisi par l'utilisateur
    @Id
    @Column(length = 200, unique = true)
    private String matricule;

    // Prenom et nom du maitre
    @Column(nullable = false)
    private String nomComplet;

    // Numero de contact
    private String telephone;

    // Affichage pratique dans les listes deroulantes (JComboBox)
    @Override
    public String toString() {
        return matricule + " - " + nomComplet;
    }
}
