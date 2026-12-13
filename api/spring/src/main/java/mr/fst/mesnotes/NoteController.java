package mr.fst.mesnotes;

import java.util.List;
import java.net.URI;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class NoteController {

    private final NoteService service;

    public NoteController(NoteService service) {
        this.service = service;
    }

    @GetMapping("/notes")
    public List<NoteVue> lister(
            @RequestParam("etudiant") Long etudiantId) {
        return service.lister(etudiantId);
    }

    @GetMapping("/notes/{id}")
    public NoteVue trouver(@PathVariable("id") Long id) {
        return service.trouver(id);
    }

    @GetMapping("/etudiants/{id}/moyenne")
    public NoteService.Moyenne moyenne(
            @PathVariable("id") Long id) {
        return service.moyenne(id);
    }

    @PostMapping("/notes")
    public ResponseEntity<NoteVue> publier(
            @Valid @RequestBody NouvelleNote demande) {

        NoteVue note = service.publier(demande);

        return ResponseEntity
            .created(URI.create("/api/notes/" + note.id()))
            .body(note);
    }

    @PatchMapping("/notes/{id}")
    public NoteVue corriger(
            @PathVariable("id") Long id,
            @Valid @RequestBody Correction correction) {

        return service.corriger(id, correction);
    }

    @DeleteMapping("/notes/{id}")
    public ResponseEntity<Void> supprimer(
            @PathVariable("id") Long id) {

        service.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
