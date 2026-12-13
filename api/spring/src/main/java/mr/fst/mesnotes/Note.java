package mr.fst.mesnotes;

import jakarta.persistence.*;

@Entity
public class Note {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long etudiantId;

    private double valeur;

    @Column(length = 500)
    private String commentaire;

    @ManyToOne(optional = false)
    private Matiere matiere;

    protected Note() {}

    public Note(Long etudiantId, Matiere matiere,
                double valeur, String commentaire) {
        this.etudiantId = etudiantId;
        this.matiere = matiere;
        this.valeur = valeur;
        this.commentaire = commentaire;
    }

    public Long getId() {
        return id;
    }

    public Long getEtudiantId() {
        return etudiantId;
    }

    public double getValeur() {
        return valeur;
    }

    public String getCommentaire() {
        return commentaire;
    }

    public Matiere getMatiere() {
        return matiere;
    }

    public void setValeur(double valeur) {
        this.valeur = valeur;
    }

}

