package br.com.pratoseguro.api;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class RestaurantControllerTest {

    @Autowired
    MockMvc mvc;

    @Test
    void buscaParaCeliacoNaoMostraPadaria() throws Exception {
        mvc.perform(get("/api/restaurantes").param("restricoes", "CELIACO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].nome", hasItem("Cantina Sem Trigo")))
                .andExpect(jsonPath("$[*].nome", not(hasItem("Padaria Trigo de Ouro"))));
    }

    @Test
    void buscaSemRestricaoRetorna400() throws Exception {
        mvc.perform(get("/api/restaurantes")).andExpect(status().isBadRequest());
    }

    @Test
    void listaRestricoes() throws Exception {
        mvc.perform(get("/api/restricoes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasItem("CELIACO")));
    }
}
