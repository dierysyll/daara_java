package sn.l2gl.baba.daara.model.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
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
 * MODELE — Progression d'un talibe dans la memorisation du Coran.
 * Contrairement aux autres entites, la cle est AUTO-GENEREE (entier).
 */
@Entity
@Table(name = "progressions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Progression {

    // Cle primaire technique auto-generee
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Plusieurs progressions -> un talibe. EAGER : le talibe est charge avec la progression.
    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "talibe_matricule")
    private Talibe talibe;

    // Sourate concernee (ex : Al-Baqara)
    @Column(nullable = false)
    private String sourate;

    // Nombre de versets memorises (>= 0)
    private int nombreVersets;

    private LocalDate dateEvaluation;

    // Appreciation du maitre (ex : Maitrise complete)
    private String appreciation;
}
