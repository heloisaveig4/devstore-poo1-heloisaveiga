package br.com.devstore.model;

import br.com.devstore.exception.EstoqueEsgotadoException;
import br.com.devstore.interfaces.Vendavel;

/**
 * Classe base de todos os itens do catálogo.
 *
 * É abstrata porque não existe "produto genérico": cada item concreto é
 * um Eletronico ou um Vestuario, então "new Produto(...)" não compila.
 *
 * Ela implementa Vendavel sem definir os métodos do contrato; essa
 * obrigação passa às subclasses concretas, que o compilador força a
 * implementá-los.
 */
public abstract class Produto implements Vendavel {

    // Encapsulamento: nenhum atributo é visível de fora da classe.
    private int codigo;
    private String nome;
    private double precoBase;
    private int quantidade;

    /*
     * O construtor chama os setters para que as validações também valham
     * na criação do objeto. Pelo mesmo motivo os setters são final: se uma
     * subclasse os sobrescrevesse, o código dela rodaria antes de a própria
     * subclasse estar pronta.
     */
    protected Produto(int codigo, String nome, double precoBase, int quantidade) {
        setCodigo(codigo);
        setNome(nome);
        setPrecoBase(precoBase);
        setQuantidade(quantidade);
    }

    /** Rótulo do tipo ("ELETRONICO", "VESTUARIO"), usado em listagens e no arquivo. */
    public abstract String getTipo();

    /**
     * Cada subclasse fornece seu próprio cálculo. Ao chamar este método por
     * uma referência do tipo Produto, a JVM escolhe a versão certa conforme
     * o objeto real (ligação dinâmica).
     */
    @Override
    public abstract double calcularPrecoFinal();

    /**
     * Dá baixa de unidades no estoque.
     *
     * @throws EstoqueEsgotadoException se o pedido superar o saldo
     */
    public void vender(int unidades) throws EstoqueEsgotadoException {
        if (unidades <= 0) {
            throw new IllegalArgumentException("A quantidade vendida deve ser maior que zero.");
        }
        if (unidades > quantidade) {
            throw new EstoqueEsgotadoException(nome, quantidade, unidades);
        }
        quantidade -= unidades;
    }

    /** Parte da nota fiscal comum a todos os tipos, reaproveitada pelas subclasses. */
    protected String montarCabecalhoNota() {
        return "========== NOTA FISCAL - DEVSTORE ==========\n"
                + String.format("Código.....: %d%n", codigo)
                + String.format("Produto....: %s (%s)%n", nome, getTipo())
                + String.format("Preço base.: R$ %.2f%n", precoBase);
    }

    public int getCodigo() {
        return codigo;
    }

    public final void setCodigo(int codigo) {
        if (codigo <= 0) {
            throw new IllegalArgumentException("O código deve ser um número positivo.");
        }
        this.codigo = codigo;
    }

    public String getNome() {
        return nome;
    }

    public final void setNome(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("O nome do produto não pode ser vazio.");
        }
        this.nome = nome.trim();
    }

    public double getPrecoBase() {
        return precoBase;
    }

    public final void setPrecoBase(double precoBase) {
        // NaN falha em qualquer comparação, então precisa de teste próprio.
        boolean invalido = Double.isNaN(precoBase) || Double.isInfinite(precoBase) || precoBase <= 0;
        if (invalido) {
            throw new IllegalArgumentException("O preço base deve ser maior que zero.");
        }
        this.precoBase = precoBase;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public final void setQuantidade(int quantidade) {
        if (quantidade < 0) {
            throw new IllegalArgumentException("A quantidade não pode ser negativa.");
        }
        this.quantidade = quantidade;
    }

    @Override
    public String toString() {
        return String.format("#%-5d %-11s %-28s Base: R$ %9.2f | Final: R$ %9.2f | Qtd: %d",
                codigo, getTipo(), nome, precoBase, calcularPrecoFinal(), quantidade);
    }
}
