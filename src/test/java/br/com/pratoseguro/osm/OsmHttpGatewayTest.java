package br.com.pratoseguro.osm;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;

/** Lógica do servidor espelho, sem acessar a internet. */
class OsmHttpGatewayTest {

    @Test
    void ficaComQuemResponderPrimeiro() throws Exception {
        CompletableFuture<String> lento = new CompletableFuture<>();
        CompletableFuture<String> rapido = new CompletableFuture<>();
        CompletableFuture<String> r = OsmHttpGateway.primeiroComSucesso(lento, rapido);
        rapido.complete("espelho");
        assertEquals("espelho", r.get(1, TimeUnit.SECONDS));
    }

    @Test
    void falhaDeUmNaoDerrubaOOutro() throws Exception {
        CompletableFuture<String> falha = CompletableFuture.failedFuture(new IllegalStateException("fora do ar"));
        CompletableFuture<String> ok = new CompletableFuture<>();
        CompletableFuture<String> r = OsmHttpGateway.primeiroComSucesso(falha, ok);
        ok.complete("principal");
        assertEquals("principal", r.get(1, TimeUnit.SECONDS));
    }

    @Test
    void soFalhaQuandoOsDoisFalham() {
        CompletableFuture<String> r = OsmHttpGateway.primeiroComSucesso(
                CompletableFuture.failedFuture(new IllegalStateException("a")),
                CompletableFuture.failedFuture(new IllegalStateException("b")));
        assertThrows(ExecutionException.class, () -> r.get(1, TimeUnit.SECONDS));
    }
}
