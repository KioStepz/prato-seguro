package br.com.pratoseguro.config;

import static org.springframework.security.web.util.matcher.AntPathRequestMatcher.antMatcher;

import java.util.LinkedHashMap;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.DelegatingAuthenticationEntryPoint;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.util.matcher.RequestMatcher;

/**
 * Login com conta Google (OAuth2/OpenID Connect). Tudo exige login, menos a tela de login e o
 * health check. A API responde 401 (em vez de redirecionar) para quem não está logado; as telas
 * redirecionam para /login.html.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(a -> a
                        .requestMatchers(antMatcher("/login.html"), antMatcher("/actuator/health"), antMatcher("/error"))
                        .permitAll()
                        .anyRequest().authenticated())
                .oauth2Login(o -> o
                        .loginPage("/login.html")
                        .defaultSuccessUrl("/", true)
                        .failureUrl("/login.html?erro"))
                .logout(l -> l
                        .logoutRequestMatcher(antMatcher(HttpMethod.GET, "/logout"))
                        .logoutSuccessUrl("/login.html?saiu"))
                .exceptionHandling(e -> e.authenticationEntryPoint(entradaSemLogin()));
        return http.build();
    }

    /** API sem login → 401; qualquer tela sem login → redireciona para /login.html. */
    static AuthenticationEntryPoint entradaSemLogin() {
        LinkedHashMap<RequestMatcher, AuthenticationEntryPoint> porCaminho = new LinkedHashMap<>();
        porCaminho.put(antMatcher("/api/**"), new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED));
        DelegatingAuthenticationEntryPoint entrada = new DelegatingAuthenticationEntryPoint(porCaminho);
        entrada.setDefaultEntryPoint(new LoginUrlAuthenticationEntryPoint("/login.html"));
        return entrada;
    }
}
