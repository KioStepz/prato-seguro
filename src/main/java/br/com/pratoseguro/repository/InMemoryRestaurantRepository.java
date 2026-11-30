package br.com.pratoseguro.repository;

import static br.com.pratoseguro.domain.Allergen.CASTANHAS;
import static br.com.pratoseguro.domain.Allergen.CRUSTACEOS;
import static br.com.pratoseguro.domain.Allergen.GLUTEN;
import static br.com.pratoseguro.domain.Allergen.LACTOSE;
import static br.com.pratoseguro.domain.Allergen.MOLUSCOS;
import static br.com.pratoseguro.domain.Allergen.OVO;
import static br.com.pratoseguro.domain.Allergen.PEIXES;
import static br.com.pratoseguro.domain.Allergen.SOJA;

import br.com.pratoseguro.domain.Allergen;
import br.com.pratoseguro.domain.Dish;
import br.com.pratoseguro.domain.Restaurant;
import java.time.Clock;
import java.time.LocalDate;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Repository;

/** Dados fictícios do protótipo. Em produção viriam do cadastro feito pelos restaurantes. */
@Repository
public class InMemoryRestaurantRepository implements RestaurantRepository {

    private final List<Restaurant> restaurants;

    public InMemoryRestaurantRepository(Clock clock) {
        LocalDate hoje = LocalDate.now(clock);
        LocalDate recente = hoje.minusDays(20);
        LocalDate antiga = hoje.minusDays(300);
        this.restaurants = List.of(
                new Restaurant("1", "Cantina Sem Trigo", "Vila Mariana", "São Paulo", List.of(
                        dish("Nhoque de mandioquinha", none(), none(), recente),
                        dish("Lasanha sem glúten", set(LACTOSE, OVO), none(), recente),
                        dish("Risoto de cogumelos", set(LACTOSE), none(), recente))),
                new Restaurant("2", "Mar Aberto Frutos do Mar", "Pinheiros", "São Paulo", List.of(
                        dish("Moqueca de camarão", set(CRUSTACEOS), none(), recente),
                        dish("Lula à dorê", set(MOLUSCOS, GLUTEN, OVO), none(), recente),
                        dish("Arroz com legumes", none(), set(CRUSTACEOS), recente))),
                new Restaurant("3", "Raiz Vegana", "Centro", "São Paulo", List.of(
                        dish("Bowl de grão-de-bico", none(), none(), recente),
                        dish("Yakisoba de legumes", set(GLUTEN, SOJA), none(), recente),
                        dish("Brownie de castanhas", set(CASTANHAS), set(GLUTEN), recente))),
                new Restaurant("4", "Padaria Trigo de Ouro", "Mooca", "São Paulo", List.of(
                        dish("Pão francês", set(GLUTEN), none(), recente),
                        dish("Tapioca de queijo", set(LACTOSE), set(GLUTEN), recente))),
                new Restaurant("5", "Sabor do Nordeste", "Bela Vista", "São Paulo", List.of(
                        dish("Baião de dois", set(LACTOSE), none(), antiga),
                        dish("Escondidinho de carne seca", set(LACTOSE), none(), recente),
                        dish("Peixe ao coco", set(PEIXES), none(), recente))),
                new Restaurant("6", "Bistrô da Esquina", "Liberdade", "São Paulo", List.of(
                        undeclared("Prato do dia"),
                        dish("Salada verde", none(), set(LACTOSE), recente))));
    }

    @Override
    public List<Restaurant> findAll() {
        return restaurants;
    }

    private static Dish dish(String name, Set<Allergen> contains, Set<Allergen> mayContain, LocalDate verified) {
        return new Dish(name, contains, mayContain, true, verified);
    }

    private static Dish undeclared(String name) {
        return new Dish(name, none(), none(), false, null);
    }

    private static Set<Allergen> set(Allergen first, Allergen... rest) {
        return EnumSet.of(first, rest);
    }

    private static Set<Allergen> none() {
        return EnumSet.noneOf(Allergen.class);
    }
}
