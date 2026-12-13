package mr.fst.mesnotes;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NoteService {

    private final NoteRepository notes;
    private final MatiereRepository matieres;

    public NoteService(NoteRepository notes,
                       MatiereRepository matieres) {
        this.notes = notes;
        this.matieres = matieres;
    }

    public List<NoteVue> lister(Long etudiantId) {
        return notes.findByEtudiantIdOrderById(etudiantId)
                    .stream()
                    .map(NoteVue::de)
                    .toList();
    }

    public NoteVue trouver(Long id) {
        return NoteVue.de(notes.findById(id).orElseThrow());
    }

    public record Moyenne(Double moyenne, boolean admis) {}

    public Moyenne moyenne(Long etudiantId) {
        Double m = notes.moyenne(etudiantId);

        if (m == null) {
            return new Moyenne(null, false);
        }

        m = Math.round(m * 100.0) / 100.0;
        return new Moyenne(m, m >= 10);
    }

    public NoteVue publier(NouvelleNote demande) {
        Matiere matiere = matieres.findById(demande.matiereId())
            .orElseThrow(() -> new DonneeInvalide("Matiere inconnue"));

        Note note = new Note(
            demande.etudiantId(),
            matiere,
            demande.valeur(),
            demande.commentaire()
        );

        return NoteVue.de(notes.save(note));
    }

    @Transactional
    public NoteVue corriger(Long id, Correction correction) {
        Note note = notes.findById(id).orElseThrow();
        note.setValeur(correction.valeur());
        return NoteVue.de(note);
    }

    public void supprimer(Long id) {
        Note note = notes.findById(id).orElseThrow();
        notes.delete(note);
    }
}
