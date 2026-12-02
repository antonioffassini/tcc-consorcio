package br.usp.poli.consorcio.dominio.evento;

import br.usp.poli.consorcio.dominio.valor.NumeroCota;

/**
 * A vaga de uma cota excluída foi ocupada por um novo consorciado, que entra com saldo
 * devedor cheio e parcela maior (paga o mesmo crédito em menos meses). Modelo do TCC com
 * recolocação ρ (ESTADO.md §5, item 20).
 */
public final class VagaRecolocada implements EventoDominio {

    private final NumeroCota novaCota;
    private final int assembleia;

    public VagaRecolocada(NumeroCota novaCota, int assembleia) {
        this.novaCota = novaCota;
        this.assembleia = assembleia;
    }

    public NumeroCota getNovaCota() {
        return novaCota;
    }

    @Override
    public int getAssembleia() {
        return assembleia;
    }

    @Override
    public String descricao() {
        return String.format("Assembleia %d: vaga de cota excluída ocupada por novo consorciado (%s).", assembleia, novaCota);
    }
}
