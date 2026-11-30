package tanager.shared.web;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class SlugsTest {

    @Test
    void removeAcentos() {
        assertThat(Slugs.of("Memória Caiçara")).isEqualTo("memoria-caicara");
    }

    @Test
    void trocaEspacosEPontuacaoPorHifen() {
        assertThat(Slugs.of("Feira  de   Artes & Cultura!")).isEqualTo("feira-de-artes-cultura");
    }

    @Test
    void removeHifensNasExtremidades() {
        assertThat(Slugs.of("  --Samba--  ")).isEqualTo("samba");
    }

    @Test
    void devolveVazioParaEntradaEmBranco() {
        assertThat(Slugs.of(null)).isEmpty();
        assertThat(Slugs.of("   ")).isEmpty();
        assertThat(Slugs.of("!!!")).isEmpty();
    }

    @Test
    void limitaOTamanho() {
        String longo = "a".repeat(300);

        assertThat(Slugs.of(longo)).hasSize(120);
    }

    @Test
    void acrescentaSufixoQuandoInformado() {
        assertThat(Slugs.uniqueOf("Festa Junina", "abc123")).isEqualTo("festa-junina-abc123");
    }

    @Test
    void usaReservaQuandoNaoHaTexto() {
        assertThat(Slugs.uniqueOf("!!!", "x1")).isEqualTo("item-x1");
        assertThat(Slugs.uniqueOf("Festa", null)).isEqualTo("festa");
    }
}
