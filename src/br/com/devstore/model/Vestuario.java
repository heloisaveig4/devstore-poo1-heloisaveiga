package br.com.devstore.model;

import br.com.devstore.interfaces.Promocional;

import java.util.Arrays;
import java.util.List;

/**
 * Peça de vestuário.
 *
 * Estende Produto e implementa Promocional: uma classe herda de uma só
 * superclasse, mas pode implementar várias interfaces. Como Produto já
 * implementa Vendavel, um Vestuario é, ao mesmo tempo, Produto, Vendavel
 * e Promocional.
 *
 * Preço final = preço base - desconto promocional (%).
 */
public class Vestuario extends Produto implements Promocional {

    private static final List<String> TAMANHOS_VALIDOS = Arrays.asList("PP", "P", "M", "G", "GG");

    private String tamanho;
    private String cor;
    private String material;
    private double descontoPromocional; // percentual, de 0 até DESCONTO_MAXIMO

    public Vestuario(int codigo, String nome, double precoBase, int quantidade,
                     String tamanho, String cor, String material, double descontoPromocional) {
        super(codigo, nome, precoBase, quantidade);
        setTamanho(tamanho);
        setCor(cor);
        setMaterial(material);
        setDescontoPromocional(descontoPromocional);
    }

    @Override
    public String getTipo() {
        return "VESTUARIO";
    }

    public double getValorDesconto() {
        return getPrecoBase() * (descontoPromocional / 100.0);
    }

    @Override
    public double calcularPrecoFinal() {
        return getPrecoBase() - getValorDesconto();
    }

    /**
     * O cupom é somado ao desconto que o item já tem, com teto em
     * DESCONTO_MAXIMO (70%) para a loja não vender no prejuízo.
     * Ex.: 10% + cupom de 15% = 25%; 60% + cupom de 20% = 70%.
     */
    @Override
    public void aplicarCupomDesconto(double percentual) {
        if (Double.isNaN(percentual) || percentual <= 0 || percentual > 100) {
            throw new IllegalArgumentException("O cupom deve ser maior que 0% e no máximo 100%.");
        }
        setDescontoPromocional(Math.min(descontoPromocional + percentual, DESCONTO_MAXIMO));
    }

    /** Método exclusivo de Vestuario (exemplo de uso após downcasting). */
    public boolean isEmPromocao() {
        return descontoPromocional > 0;
    }

    @Override
    public String gerarNotaFiscal() {
        StringBuilder nota = new StringBuilder(montarCabecalhoNota());
        nota.append(String.format("Tamanho....: %s%n", tamanho));
        nota.append(String.format("Cor........: %s%n", cor));
        nota.append(String.format("Material...: %s%n", material));
        nota.append(String.format("Desconto %.1f%%: - R$ %.2f%n", descontoPromocional, getValorDesconto()));
        nota.append(String.format("PREÇO FINAL: R$ %.2f%n", calcularPrecoFinal()));
        nota.append("============================================");
        return nota.toString();
    }

    public String getTamanho() {
        return tamanho;
    }

    public final void setTamanho(String tamanho) {
        if (tamanho == null) {
            throw new IllegalArgumentException("Informe o tamanho.");
        }
        String normalizado = tamanho.trim().toUpperCase();
        if (!TAMANHOS_VALIDOS.contains(normalizado)) {
            throw new IllegalArgumentException("Tamanho inválido. Use PP, P, M, G ou GG.");
        }
        this.tamanho = normalizado;
    }

    public String getCor() {
        return cor;
    }

    public final void setCor(String cor) {
        if (cor == null || cor.trim().isEmpty()) {
            throw new IllegalArgumentException("A cor não pode ser vazia.");
        }
        this.cor = cor.trim();
    }

    public String getMaterial() {
        return material;
    }

    public final void setMaterial(String material) {
        if (material == null || material.trim().isEmpty()) {
            throw new IllegalArgumentException("O material não pode ser vazio.");
        }
        this.material = material.trim();
    }

    public double getDescontoPromocional() {
        return descontoPromocional;
    }

    public final void setDescontoPromocional(double descontoPromocional) {
        boolean fora = Double.isNaN(descontoPromocional)
                || descontoPromocional < 0
                || descontoPromocional > DESCONTO_MAXIMO;
        if (fora) {
            throw new IllegalArgumentException(
                    "O desconto deve estar entre 0% e " + DESCONTO_MAXIMO + "%.");
        }
        this.descontoPromocional = descontoPromocional;
    }
}
