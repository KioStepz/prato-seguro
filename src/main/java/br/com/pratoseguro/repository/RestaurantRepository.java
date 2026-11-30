package br.com.pratoseguro.repository;

import br.com.pratoseguro.domain.Restaurant;
import java.util.List;

public interface RestaurantRepository {
    List<Restaurant> findAll();
}
