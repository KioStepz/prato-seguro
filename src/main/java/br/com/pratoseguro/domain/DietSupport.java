package br.com.pratoseguro.domain;

/** O que o restaurante declara sobre um alérgeno (marcações diet:* do OpenStreetMap). */
public enum DietSupport {
    /** Cardápio inteiro livre do alérgeno ("only"). */
    ONLY,
    /** Tem opções livres do alérgeno ("yes" ou "limited"); contaminação cruzada não informada. */
    YES,
    /** Declara que não tem opções livres do alérgeno ("no"). */
    NO,
    /** Sem informação. */
    UNKNOWN;

    public static DietSupport fromOsm(String value) {
        if (value == null) {
            return UNKNOWN;
        }
        return switch (value.trim().toLowerCase(java.util.Locale.ROOT)) {
            case "only" -> ONLY;
            case "yes", "limited" -> YES;
            case "no" -> NO;
            default -> UNKNOWN;
        };
    }
}
