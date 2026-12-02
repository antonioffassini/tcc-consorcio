package br.usp.poli.consorcio.dominio.valor;

/**
 * Objeto de valor: o "tipo" do consorciado no modelo do TCC (CONTEXT.md §5).
 *
 * <ul>
 *   <li><b>urgência</b> (θ): quanto ele valoriza receber o bem cedo;</li>
 *   <li><b>liquidez</b> (λ): quanto ele consegue antecipar em dinheiro, em fração do crédito.</li>
 * </ul>
 *
 * Estes dois termos não existem na lei; são do modelo (MODELO-DOMINIO.md §2.2).
 */
public final class Perfil {

    private final double urgencia;
    private final double liquidez;

    public Perfil(double urgencia, double liquidez) {
        if (!(urgencia >= 0)) {
            throw new IllegalArgumentException("Urgência não pode ser negativa: " + urgencia);
        }
        if (!(liquidez >= 0)) {
            throw new IllegalArgumentException("Liquidez não pode ser negativa: " + liquidez);
        }
        this.urgencia = urgencia;
        this.liquidez = liquidez;
    }

    public double getUrgencia() {
        return urgencia;
    }

    public double getLiquidez() {
        return liquidez;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Perfil)) return false;
        Perfil p = (Perfil) o;
        return Double.compare(urgencia, p.urgencia) == 0 && Double.compare(liquidez, p.liquidez) == 0;
    }

    @Override
    public int hashCode() {
        return 31 * Double.hashCode(urgencia) + Double.hashCode(liquidez);
    }

    @Override
    public String toString() {
        return String.format("Perfil(urgência=%.3f, liquidez=%.3f)", urgencia, liquidez);
    }
}
