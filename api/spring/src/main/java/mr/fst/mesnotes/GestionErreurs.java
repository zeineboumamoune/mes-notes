package mr.fst.mesnotes;

import java.util.Map;
import java.util.LinkedHashMap;
import java.util.NoSuchElementException;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.http.converter.HttpMessageNotReadableException;

@RestControllerAdvice
public class GestionErreurs {

    public record Erreur(
        String erreur,
        String message,
        Map<String, String> champs
    ) {}

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Erreur> validation(
            MethodArgumentNotValidException e) {

        Map<String, String> champs = new LinkedHashMap<>();

        e.getBindingResult().getFieldErrors().forEach(
            f -> champs.put(f.getField(), f.getDefaultMessage())
        );

        return ResponseEntity.badRequest().body(
            new Erreur("validation", "Donnees invalides", champs)
        );
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Erreur> mauvaisType(
            MethodArgumentTypeMismatchException e) {

        return ResponseEntity.badRequest().body(
            new Erreur("parametre_invalide",
                "Type de parametre incorrect",
                Map.of(e.getName(), "Type invalide"))
        );
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<Erreur> parametreAbsent(
            MissingServletRequestParameterException e) {

        return ResponseEntity.badRequest().body(
            new Erreur("parametre_absent",
                "Parametre obligatoire",
                Map.of(e.getParameterName(), "Champ obligatoire"))
        );
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Erreur> jsonInvalide(
            HttpMessageNotReadableException e) {

        return ResponseEntity.badRequest().body(
            new Erreur("json_invalide",
                "JSON mal forme", Map.of())
        );
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<Erreur> introuvable(
            NoSuchElementException e) {

        return ResponseEntity.status(404).body(
            new Erreur("introuvable",
                "Ressource introuvable", Map.of())
        );
    }

    @ExceptionHandler(DonneeInvalide.class)
    public ResponseEntity<Erreur> donneeInvalide(
            DonneeInvalide e) {

        return ResponseEntity.badRequest().body(
            new Erreur("donnee_invalide",
                e.getMessage(), Map.of())
        );
    }
}
