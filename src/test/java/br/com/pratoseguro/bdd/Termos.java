package br.com.pratoseguro.bdd;

import br.com.pratoseguro.domain.Allergen;
import br.com.pratoseguro.domain.Restriction;
import br.com.pratoseguro.domain.Verdict;
import java.util.Map;

/** Traduz a linguagem do usuário usada nos cenários para os termos do domínio. */
final class Termos {

    private Termos() {
    }

    static final Map<String, Restriction> RESTRICOES = Map.of(
            "doença celíaca", Restriction.CELIACO,
            "intolerância à lactose", Restriction.INTOLERANCIA_LACTOSE,
            "alergia a frutos do mar", Restriction.ALERGIA_FRUTOS_DO_MAR,
            "alergia a peixe", Restriction.ALERGIA_PEIXE,
            "alergia a amendoim", Restriction.ALERGIA_AMENDOIM);

    static final Map<String, Allergen> ALERGENOS = Map.of(
            "glúten", Allergen.GLUTEN,
            "lactose", Allergen.LACTOSE,
            "crustáceos", Allergen.CRUSTACEOS,
            "moluscos", Allergen.MOLUSCOS,
            "peixe", Allergen.PEIXES,
            "amendoim", Allergen.AMENDOIM,
            "ovo", Allergen.OVO);

    static final Map<String, Verdict> VEREDITOS = Map.of(
            "seguro", Verdict.SEGURO,
            "atenção", Verdict.ATENCAO,
            "inseguro", Verdict.INSEGURO,
            "sem informação", Verdict.DESCONHECIDO);

    static <T> T traduz(Map<String, T> dicionario, String termo) {
        T valor = dicionario.get(termo.trim().toLowerCase());
        if (valor == null) {
            throw new IllegalArgumentException("Termo desconhecido no cenário: " + termo);
        }
        return valor;
    }
}
