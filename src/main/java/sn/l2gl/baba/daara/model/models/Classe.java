package sn.l2gl.baba.daara.model.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * MODELE — Classe (halqa) regroupant des talibes.
 * Relation : une classe est encadree par UN maitre (ManyToOne obligatoire).
 */
@Entity
@Table(name = "classes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Classe {

    // Cle primaire : code unique saisi par l'utilisateur (ex : CL-DEB)
    @Id
    @Column(length = 200, unique = true)
    private String code;

    // Nom de la classe / halqa
    @Column(nullable = false)
    private String libelle;

    // Niveau : DEBUTANT, INTERMEDIAIRE ou AVANCE (stocke en texte lisible)
    @Enumerated(EnumType.STRING)
    private Niveau niveau;

    // Plusieurs classes -> un maitre. EAGER : le maitre est charge avec la classe.
    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "maitre_matricule")
    private Maitre maitre;

    // Affichage pratique dans les listes deroulantes (JComboBox)
    @Override
    public String toString() {
        return code + " - " + libelle;
    }
}
