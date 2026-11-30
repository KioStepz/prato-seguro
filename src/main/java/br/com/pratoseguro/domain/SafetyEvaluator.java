package br.com.pratoseguro.domain;

import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Módulo crítico: decide se um prato é seguro para o perfil do usuário.
 *
 * <p>Princípio de projeto: na dúvida, nunca SEGURO. Um falso "seguro" pode levar
 * um celíaco ou alérgico a uma reação grave.
 */
public class SafetyEvaluator {

    /** Prazo em dias em que a declaração de alérgenos do restaurante é considerada atual. */
    public static final int DIAS_VALIDADE_INFORMACAO = 180;

    private final Clock clock;

    public SafetyEvaluator(Clock clock) {
        this.clock = Objects.requireNonNull(clock);
    }

    public SafetyAssessment evaluate(Dish dish, UserProfile profile) {
        if (!dish.allergenInfoDeclared()) {
            return assessment(Verdict.DESCONHECIDO, "O restaurante não informou os alérgenos deste prato");
        }
        Set<Allergen> alergenosDoPerfil = profile.allergens();
        return checkIngredients(dish, alergenosDoPerfil)
                .or(() -> checkTraces(dish, profile, alergenosDoPerfil))
                .orElseGet(() -> checkFreshness(dish));
    }

    /** Achado 1 da 2ª revisão: as marcações do OpenStreetMap não têm data de verificação. */
    public static final String AVISO_SEM_DATA =
            "Informação do OpenStreetMap sem data de verificação: confirme no local antes de pedir";

    /**
     * Avalia um restaurante real pela declaração do restaurante como um todo (sem cardápio por prato).
     * Mesmo princípio: na dúvida, nunca SEGURO. Todo SEGURO leva {@link #AVISO_SEM_DATA}.
     *
     * <p>Decisão de projeto (achado 2 da 2ª revisão): aqui a gravidade da restrição NÃO muda o
     * veredito, diferente dos pratos. "Tem opções" é sempre ATENÇÃO, porque ATENÇÃO já significa
     * "existe opção, mas sem garantia contra contaminação cruzada", e o motivo diz isso ao usuário.
     */
    public SafetyAssessment evaluatePlace(DietDeclaration diet, UserProfile profile) {
        List<String> motivos = new ArrayList<>();
        int pior = 0;
        for (Allergen a : profile.allergens()) {
            String nome = a.nomeExibicao();
            switch (diet.supportFor(a)) {
                case ONLY -> motivos.add("Declara cardápio 100% sem " + nome);
                case VEGETARIAN_ONLY -> {
                    motivos.add("Restaurante vegetariano: não serve " + nome + ", mas ingredientes prontos podem conter derivados");
                    pior = Math.max(pior, 1);
                }
                case YES -> {
                    motivos.add("Tem opções sem " + nome + "; risco de contaminação cruzada não informado");
                    pior = Math.max(pior, 1);
                }
                case NO -> {
                    motivos.add("Informa que não tem opções sem " + nome);
                    pior = Math.max(pior, 3);
                }
                default -> {
                    motivos.add("Sem informação sobre " + nome);
                    pior = Math.max(pior, 2);
                }
            }
        }
        if (pior == 0) {
            motivos.add(AVISO_SEM_DATA);
        }
        Verdict[] porGravidade = {Verdict.SEGURO, Verdict.ATENCAO, Verdict.DESCONHECIDO, Verdict.INSEGURO};
        return new SafetyAssessment(porGravidade[pior], motivos);
    }

    private Optional<SafetyAssessment> checkIngredients(Dish dish, Set<Allergen> alergenosDoPerfil) {
        List<String> motivos = new ArrayList<>();
        for (Allergen a : dish.contains()) {
            if (alergenosDoPerfil.contains(a)) {
                motivos.add("Contém " + a.nomeExibicao());
            }
        }
        return motivos.isEmpty() ? Optional.empty() : Optional.of(new SafetyAssessment(Verdict.INSEGURO, motivos));
    }

    /**
     * Avalia TODOS os traços do perfil e fica com o pior veredito: um traço de restrição leve
     * não pode mascarar um traço de restrição severa no mesmo prato.
     */
    private Optional<SafetyAssessment> checkTraces(Dish dish, UserProfile profile, Set<Allergen> alergenosDoPerfil) {
        Verdict pior = null;
        List<String> motivos = new ArrayList<>();
        for (Allergen a : dish.mayContain()) {
            if (alergenosDoPerfil.contains(a)) {
                Verdict v = profile.severityFor(a).orElseThrow() == Severity.SEVERA ? Verdict.INSEGURO : Verdict.ATENCAO;
                motivos.add("Pode conter traços de " + a.nomeExibicao());
                if (pior == null || v.compareTo(pior) > 0) {
                    pior = v;
                }
            }
        }
        return pior == null ? Optional.empty() : Optional.of(new SafetyAssessment(pior, motivos));
    }

    /**
     * Verifica se a INFORMAÇÃO de alérgenos do prato ainda é confiável, pela data em que o
     * restaurante a verificou. Não tem relação com a validade ou o frescor dos ingredientes.
     */
    private SafetyAssessment checkFreshness(Dish dish) {
        LocalDate hoje = LocalDate.now(clock);
        if (dish.lastVerified() != null && dish.lastVerified().isAfter(hoje)) {
            return assessment(Verdict.ATENCAO, "Data de verificação da informação é inválida (no futuro)");
        }
        if (isOutdated(dish.lastVerified(), hoje)) {
            return assessment(Verdict.ATENCAO,
                    "Informação verificada há mais de " + DIAS_VALIDADE_INFORMACAO + " dias");
        }
        return new SafetyAssessment(Verdict.SEGURO, List.of());
    }

    /**
     * Indica se a informação de alérgenos está desatualizada: sem data de verificação ou
     * verificada há mais de {@link #DIAS_VALIDADE_INFORMACAO} dias. Não se refere aos ingredientes.
     */
    private boolean isOutdated(LocalDate lastVerified, LocalDate hoje) {
        return lastVerified == null
                || ChronoUnit.DAYS.between(lastVerified, hoje) > DIAS_VALIDADE_INFORMACAO;
    }

    private static SafetyAssessment assessment(Verdict verdict, String reason) {
        return new SafetyAssessment(verdict, List.of(reason));
    }
}
