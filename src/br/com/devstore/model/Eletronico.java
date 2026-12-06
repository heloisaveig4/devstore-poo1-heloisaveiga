package br.com.devstore.model;

/**
 * Produto eletrônico.
 *
 * Preço final = preço base
 *             + 15% de imposto
 *             + 1% do preço base por mês de garantia acima de 12 meses.
 */
public class Eletronico extends Produto {

    public static final double TAXA_IMPOSTO = 0.15;
    public static final int GARANTIA_PADRAO_MESES = 12;
    public static final int GARANTIA_MAXIMA_MESES = 60;
    public static final double CUSTO_GARANTIA_EXTRA_POR_MES = 0.01;

    private int garantiaMeses;
    private String voltagem; // "110V", "220V" ou "BIVOLT"

    public Eletronico(int codigo, String nome, double precoBase, int quantidade,
                      int garantiaMeses, String voltagem) {
        super(codigo, nome, precoBase, quantidade);
        setGarantiaMeses(garantiaMeses);
        setVoltagem(voltagem);
    }

    @Override
    public String getTipo() {
        return "ELETRONICO";
    }

    /** Valor do imposto, separado para poder aparecer na nota fiscal. */
    public double getValorImposto() {
        return getPrecoBase() * TAXA_IMPOSTO;
    }

    /** Custo da garantia além do padrão; zero quando a garantia é de até 12 meses. */
    public double getCustoGarantiaEstendida() {
        int excedente = Math.max(0, garantiaMeses - GARANTIA_PADRAO_MESES);
        return getPrecoBase() * CUSTO_GARANTIA_EXTRA_POR_MES * excedente;
    }

    @Override
    public double calcularPrecoFinal() {
        return getPrecoBase() + getValorImposto() + getCustoGarantiaEstendida();
    }

    /** Método exclusivo de Eletronico (exemplo de uso após downcasting). */
    public boolean possuiGarantiaEstendida() {
        return garantiaMeses > GARANTIA_PADRAO_MESES;
    }

    @Override
    public String gerarNotaFiscal() {
        StringBuilder nota = new StringBuilder(montarCabecalhoNota());
        nota.append(String.format("Voltagem...: %s%n", voltagem));
        nota.append(String.format("Garantia...: %d meses%n", garantiaMeses));
        nota.append(String.format("Imposto 15%%: + R$ %.2f%n", getValorImposto()));
        nota.append(String.format("Garantia ext.: + R$ %.2f%n", getCustoGarantiaEstendida()));
        nota.append(String.format("PREÇO FINAL: R$ %.2f%n", calcularPrecoFinal()));
        nota.append("============================================");
        return nota.toString();
    }

    public int getGarantiaMeses() {
        return garantiaMeses;
    }

    public final void setGarantiaMeses(int garantiaMeses) {
        if (garantiaMeses < 0 || garantiaMeses > GARANTIA_MAXIMA_MESES) {
            throw new IllegalArgumentException(
                    "A garantia deve estar entre 0 e " + GARANTIA_MAXIMA_MESES + " meses.");
        }
        this.garantiaMeses = garantiaMeses;
    }

    public String getVoltagem() {
        return voltagem;
    }

    /**
     * Padroniza o texto digitado: "110", "110v" e "110V" viram "110V" e
     * "bivolt" vira "BIVOLT". Qualquer outro valor é recusado.
     */
    public final void setVoltagem(String voltagem) {
        if (voltagem == null) {
            throw new IllegalArgumentException("Informe a voltagem.");
        }
        String valor = voltagem.trim().toUpperCase();
        if (valor.equals("110") || valor.equals("220")) {
            valor += "V";
        }
        boolean aceita = valor.equals("110V") || valor.equals("220V") || valor.equals("BIVOLT");
        if (!aceita) {
            throw new IllegalArgumentException("Voltagem inválida. Use 110V, 220V ou BIVOLT.");
        }
        this.voltagem = valor;
    }
}
