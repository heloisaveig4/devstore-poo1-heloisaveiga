package br.com.devstore.service;

import br.com.devstore.exception.CodigoInvalidoException;
import br.com.devstore.exception.EstoqueEsgotadoException;
import br.com.devstore.model.Produto;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Coordena o estoque da DevStore: cadastro, busca, remoção, vendas,
 * ordenação e ligação com o galpão.
 *
 * Evolução: nos Módulos 1 e 2 o estoque era um vetor de tamanho fixo
 * com um contador de posições usadas. No Módulo 6 passou a ser um
 * ArrayList<Produto>, que cresce sozinho e dispensa o deslocamento manual
 * de elementos na remoção.
 *
 * O restante do sistema nunca mexe na lista diretamente; tudo passa
 * pelos métodos desta classe.
 */
public class GerenciadorEstoque {

    private final ArrayList<Produto> produtos = new ArrayList<>();
    private final GalpaoEstoque galpao;

    public GerenciadorEstoque(int corredores, int prateleiras) {
        this.galpao = new GalpaoEstoque(corredores, prateleiras);
    }

    // ---------------- Cadastro, busca e remoção ----------------

    /**
     * Confere se um código pode ser usado num novo cadastro. É público para o
     * menu poder avisar o usuário logo após ele digitar o código, antes de
     * pedir os demais dados.
     *
     * @throws CodigoInvalidoException se o código for zero/negativo ou já estiver em uso
     */
    public void validarCodigoParaCadastro(int codigo) throws CodigoInvalidoException {
        if (codigo <= 0) {
            throw new CodigoInvalidoException(codigo,
                    "O código deve ser um número positivo (informado: " + codigo + ").");
        }
        if (procurar(codigo) != null) {
            throw new CodigoInvalidoException(codigo,
                    "Já existe um produto cadastrado com o código " + codigo + ".");
        }
    }

    /**
     * @throws CodigoInvalidoException se o código for inválido ou já estiver em uso
     */
    public void cadastrarProduto(Produto produto) throws CodigoInvalidoException {
        if (produto == null) {
            throw new IllegalArgumentException("Produto nulo.");
        }
        validarCodigoParaCadastro(produto.getCodigo());
        produtos.add(produto);
    }

    /** Busca linear interna: devolve o produto ou null, sem lançar exceção. */
    private Produto procurar(int codigo) {
        for (Produto candidato : produtos) {
            if (candidato.getCodigo() == codigo) {
                return candidato;
            }
        }
        return null;
    }

    /**
     * Busca por código. Em vez de retornar null (risco de NullPointerException
     * para quem chama), sinaliza a ausência com uma exceção de mensagem clara.
     *
     * @throws CodigoInvalidoException se não houver produto com esse código
     */
    public Produto buscarProdutoPorCodigo(int codigo) throws CodigoInvalidoException {
        Produto encontrado = procurar(codigo);
        if (encontrado == null) {
            throw new CodigoInvalidoException(codigo,
                    "Nenhum produto encontrado com o código " + codigo + ".");
        }
        return encontrado;
    }

    /**
     * Remove pelo código e libera a posição ocupada no galpão, para a matriz
     * não ficar apontando para um produto que já não existe.
     */
    public Produto removerProdutoPorCodigo(int codigo) throws CodigoInvalidoException {
        Produto alvo = buscarProdutoPorCodigo(codigo);
        // remove(Object) elimina o objeto; remove(int) eliminaria pelo ÍNDICE.
        produtos.remove(alvo);
        galpao.liberarProduto(codigo);
        return alvo;
    }

    public int getQuantidadeProdutos() {
        return produtos.size();
    }

    /**
     * Visão somente leitura da lista: dá para percorrer, mas add/remove
     * lançam UnsupportedOperationException. O encapsulamento vale também
     * para coleções.
     */
    public List<Produto> getProdutos() {
        return Collections.unmodifiableList(produtos);
    }

    /** Cópia do estoque em vetor, usada na ordenação e no relatório polimórfico. */
    public Produto[] getProdutosComoVetor() {
        return produtos.toArray(new Produto[0]);
    }

    // ---------------- Vendas e totais ----------------

    /**
     * Efetua a venda e devolve o valor total (preço final x quantidade).
     */
    public double venderProduto(int codigo, int quantidade)
            throws CodigoInvalidoException, EstoqueEsgotadoException {
        Produto produto = buscarProdutoPorCodigo(codigo);
        produto.vender(quantidade);
        return produto.calcularPrecoFinal() * quantidade;
    }

    public double calcularValorTotalEstoque() {
        double soma = 0;
        for (Produto produto : produtos) {
            soma += produto.calcularPrecoFinal() * produto.getQuantidade();
        }
        return soma;
    }

    // ---------------- Ordenação ----------------

    /*
     * Os algoritmos trabalham sobre vetor. Então: copia-se a lista para um
     * vetor, ordena-se o vetor e a lista é refeita na nova ordem.
     */
    public void ordenarPorPreco() {
        Produto[] vetor = getProdutosComoVetor();
        OrdenadorEstoque.ordenarEstoquePorPreco(vetor);
        reconstruirLista(vetor);
    }

    public void ordenarPorNome() {
        Produto[] vetor = getProdutosComoVetor();
        OrdenadorEstoque.ordenarEstoquePorNome(vetor);
        reconstruirLista(vetor);
    }

    private void reconstruirLista(Produto[] ordenados) {
        produtos.clear();
        Collections.addAll(produtos, ordenados);
    }

    // ---------------- Galpão ----------------

    /** Corredor e prateleira em base 0. */
    public boolean alocarNoGalpao(int codigo, int corredor, int prateleira)
            throws CodigoInvalidoException {
        Produto produto = buscarProdutoPorCodigo(codigo);
        return galpao.alocarProduto(produto, corredor, prateleira);
    }

    /** @return {corredor, prateleira} em base 0, ou null se o produto não estiver alocado */
    public int[] localizarNoGalpao(int codigo) {
        return galpao.localizarProduto(codigo);
    }

    public GalpaoEstoque getGalpao() {
        return galpao;
    }
}
