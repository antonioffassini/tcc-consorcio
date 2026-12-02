package br.usp.poli.consorcio.dominio.valor;

/**
 * Objeto de valor: um lance, em fração do crédito, dividido nas duas partes que a norma
 * admite.
 *
 * <ul>
 *   <li><b>livre</b>: dinheiro do próprio consorciado. Antecipa parcelas (Res. BCB 285,
 *       art. 12, par. único): não é pagar a mais, é pagar antes.</li>
 *   <li><b>embutido</b>: parte do próprio crédito usada para quitar parcelas; é descontada
 *       da carta entregue (Res. BCB 285, art. 13).</li>
 * </ul>
 *
 * No rascunho de 15/11 o embutido estava fora; o motor do TCC passou a modelá-lo em 19/11
 * (teto de 30%), e por isso ele entra aqui.
 */
public final class Lance {

    public static final Lance NENHUM = new Lance(Valor.ZERO, Valor.ZERO);

    private final Valor livre;
    private final Valor embutido;

    public Lance(Valor livre, Valor embutido) {
        if (livre.emFracao() < 0 || embutido.emFracao() < 0) {
            throw new IllegalArgumentException("Lance não pode ser negativo");
        }
        this.livre = livre;
        this.embutido = embutido;
    }

    public static Lance de(double livre, double embutido) {
        return new Lance(Valor.de(livre), Valor.de(embutido));
    }

    public Valor getLivre() {
        return livre;
    }

    public Valor getEmbutido() {
        return embutido;
    }

    /** Percentual total ofertado: é por ele que os lances são ordenados. */
    public double total() {
        return livre.emFracao() + embutido.emFracao();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Lance)) return false;
        Lance l = (Lance) o;
        return livre.equals(l.livre) && embutido.equals(l.embutido);
    }

    @Override
    public int hashCode() {
        return 31 * livre.hashCode() + embutido.hashCode();
    }

    @Override
    public String toString() {
        return String.format("Lance(livre=%.2f%%, embutido=%.2f%%)", livre.emFracao() * 100, embutido.emFracao() * 100);
    }
}
