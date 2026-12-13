package mr.fst.mesnotes;

import jakarta.validation.constraints.*;

public record Correction(
    @NotNull
    @DecimalMin("0.0")
    @DecimalMax("20.0")
    @Digits(integer = 2, fraction = 2)
    Double valeur
) {}
