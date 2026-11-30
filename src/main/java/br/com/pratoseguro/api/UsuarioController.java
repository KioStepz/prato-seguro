package br.com.pratoseguro.api;

import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** Dados do usuário logado, para a tela mostrar nome e foto. */
@RestController
public class UsuarioController {

    @GetMapping("/api/eu")
    public Map<String, String> eu(Authentication auth) {
        Map<String, String> dados = new LinkedHashMap<>();
        if (auth.getPrincipal() instanceof OAuth2User usuario) {
            dados.put("nome", texto(usuario.getAttribute("name")));
            dados.put("email", texto(usuario.getAttribute("email")));
            dados.put("foto", texto(usuario.getAttribute("picture")));
        } else {
            dados.put("nome", auth.getName());
            dados.put("email", "");
            dados.put("foto", "");
        }
        return dados;
    }

    private static String texto(Object valor) {
        return valor == null ? "" : valor.toString();
    }
}
