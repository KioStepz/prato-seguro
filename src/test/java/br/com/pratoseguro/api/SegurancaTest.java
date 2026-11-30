package br.com.pratoseguro.api;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oauth2Login;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.pratoseguro.osm.OsmGateway;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

/** Login com Google: o que é público, o que exige login e como a API responde sem login. */
@SpringBootTest
@AutoConfigureMockMvc
class SegurancaTest {

    @Autowired
    MockMvc mvc;

    @MockBean
    OsmGateway osm;

    @Test
    void apiSemLoginResponde401() throws Exception {
        mvc.perform(get("/api/restaurantes").param("restricoes", "CELIACO").param("lat", "-23.5").param("lon", "-46.6"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void telaPrincipalSemLoginVaiParaOLogin() throws Exception {
        mvc.perform(get("/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login.html"));
    }

    @Test
    void telaDeLoginEhPublica() throws Exception {
        mvc.perform(get("/login.html")).andExpect(status().isOk());
    }

    @Test
    void healthCheckEhPublico() throws Exception {
        mvc.perform(get("/actuator/health")).andExpect(status().isOk());
    }

    @Test
    void usuarioLogadoVeNomeEEmail() throws Exception {
        mvc.perform(get("/api/eu").with(oauth2Login().attributes(a -> {
                    a.put("name", "Caio Passos");
                    a.put("email", "caio@example.com");
                    a.put("picture", "https://example.com/foto.png");
                })))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Caio Passos"))
                .andExpect(jsonPath("$.email").value("caio@example.com"))
                .andExpect(jsonPath("$.foto").value("https://example.com/foto.png"));
    }

    @Test
    void sairVoltaParaOLogin() throws Exception {
        mvc.perform(get("/logout").with(oauth2Login()))
                .andExpect(redirectedUrl("/login.html?saiu"));
    }
}
