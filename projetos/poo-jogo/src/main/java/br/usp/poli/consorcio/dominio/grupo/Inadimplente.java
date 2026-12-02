package br.usp.poli.consorcio.dominio.grupo;

/**
 * Cota não contemplada que deixou de pagar e ainda não foi excluída. Não paga, não
 * concorre ao sorteio nem dá lance (Res. BCB 285, art. 11, § 1º); vira excluída depois de
 * alguns vencimentos sem pagamento (art. 32, II).
 */
public class Inadimplente extends SituacaoCota {

    @Override
    public String nome() {
        return "Inadimplente";
    }

    @Override
    public boolean emAtraso() {
        return true;
    }

    @Override
    public boolean ocupaVaga() {
        return true;
    }

    @Override
    public boolean podeSerExcluida() {
        return true;
    }

    @Override
    public boolean restituiNoEncerramento() {
        return true;
    }
}
