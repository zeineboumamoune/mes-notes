package mr.fst.mesnotes;

import jakarta.validation.constraints.*;

public record NouvelleNote(

    @NotNull
    Long etudiantId,

    @NotNull
    Long matiereId,

    @NotNull
    @DecimalMin("0.0")
    @DecimalMax("20.0")
    @Digits(integer = 2, fraction = 2)
    Double valeur,

    @Size(max = 500)
    String commentaire

) {}

