package gestio.enquestes.domini.models;

/**
 * Enum amb els tipus de pregunta segons les pautes.
 */
public enum TipusPregunta {
    NUMERICA,                    // → Distància normalitzada
    QUALITATIVA_ORDENADA,        // → Diferència d'ordinals
    QUALITATIVA_NO_ORDENADA,     // → 0 si igual, 1 si diferent
    QUALITATIVA_MULTIPLE,        // → Jaccard
    TEXT_LLIURE                  // → Levenshtein
}
