package br.com.pratoseguro.domain;

/** Alérgenos e componentes rastreados pelo app (base: rotulagem de alergênicos da ANVISA). */
public enum Allergen {
    GLUTEN("glúten"),
    LACTOSE("lactose"),
    CRUSTACEOS("crustáceos (camarão, lagosta, caranguejo)"),
    MOLUSCOS("moluscos (lula, polvo, mexilhão)"),
    PEIXES("peixe"),
    AMENDOIM("amendoim"),
    CASTANHAS("castanhas"),
    OVO("ovo"),
    SOJA("soja");

    private final String nomeExibicao;

    Allergen(String nomeExibicao) {
        this.nomeExibicao = nomeExibicao;
    }

    /** Nome mostrado ao usuário nas mensagens do app. */
    public String nomeExibicao() {
        return nomeExibicao;
    }
}
