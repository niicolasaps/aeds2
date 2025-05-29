import java.nio.charset.Charset;
import java.util.Arrays;
import java.util.Collections;
import java.util.Scanner;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;

public class App {

    static String nomeArquivoDados;

    static Scanner teclado;

    static Produto[] produtosCadastrados;

    static int quantosProdutos = 0;
    static IOrdenador<Produto> ordenador;

    static Pilha<Pedido> pilhaPedidos = new Pilha<>();
    static Fila<Pedido> filaPedidos = new Fila<>();

    static void limparTela() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }

    static void pausa() {
        System.out.println("Digite enter para continuar...");
        teclado.nextLine();
    }

    static void cabecalho() {
        System.out.println("AEDs II COMÉRCIO DE COISINHAS");
        System.out.println("=============================");
    }

    static <T extends Number> T lerOpcao(String mensagem, Class<T> classe) {

        T valor;

        System.out.println(mensagem);
        try {
            valor = classe.getConstructor(String.class).newInstance(teclado.nextLine());
        } catch (InstantiationException | IllegalAccessException | IllegalArgumentException
                | InvocationTargetException | NoSuchMethodException | SecurityException e) {
            return null;
        }
        return valor;
    }

    static int menu() {
        cabecalho();
        System.out.println("1 - Listar todos os produtos");
        System.out.println("2 - Procurar por um produto, por código");
        System.out.println("3 - Procurar por um produto, por nome");
        System.out.println("4 - Iniciar novo pedido");
        System.out.println("5 - Fechar pedido");
        System.out.println("6 - Listar produtos dos pedidos mais recentes");
        System.out.println("7 - Exibir valor médio dos N primeiros pedidos");
        System.out.println("8 - Exibir primeiros pedidos com valor acima de um valor");
        System.out.println("9 - Exibir primeiros pedidos contendo um produto específico");
        System.out.println("10 - Ordenar produtos carregados");
        System.out.println("11 - Embaralhar produtos carregados");
         System.out.println("12 - Busca sequencial por produtos");
        System.out.println("13 - Busca binária por produtos");

        System.out.println("0 - Sair");
        System.out.print("Digite sua opção: ");
        return Integer.parseInt(teclado.nextLine());
    }

    static Produto[] lerProdutos(String nomeArquivoDados) {

        Scanner arquivo = null;
        int numProdutos;
        String linha;
        Produto produto;
        Produto[] produtosCadastrados;

        try {
            arquivo = new Scanner(new File(nomeArquivoDados), Charset.forName("UTF-8"));

            numProdutos = Integer.parseInt(arquivo.nextLine());
            produtosCadastrados = new Produto[numProdutos];

            for (int i = 0; i < numProdutos; i++) {
                linha = arquivo.nextLine();
                produto = Produto.criarDoTexto(linha);
                produtosCadastrados[i] = produto;
            }
            quantosProdutos = numProdutos;

        } catch (IOException excecaoArquivo) {
            produtosCadastrados = null;
        } finally {
            arquivo.close();
        }

        return produtosCadastrados;
    }

    static Produto localizarProduto() {

        Produto produto = null;
        Boolean localizado = false;

        cabecalho();
        System.out.println("Localizando um produto...");
        int idProduto = lerOpcao("Digite o identificador do produto desejado: ", Integer.class);
        for (int i = 0; (i < quantosProdutos && !localizado); i++) {
            if (produtosCadastrados[i].hashCode() == idProduto) {
                produto = produtosCadastrados[i];
                localizado = true;
            }
        }

        return produto;
    }

    static Produto localizarProdutoDescricao() {

        Produto produtoProcurado, produto = null;
        Boolean localizado = false;
        String descricao;
        int comparacao;

        cabecalho();
        System.out.println("Localizando um produto...");
        System.out.println("Digite o nome ou a descrição do produto desejado:");
        descricao = teclado.nextLine();
        produtoProcurado = new ProdutoNaoPerecivel(descricao, 0.1);
        for (int i = 0; (i < quantosProdutos && !localizado); i++) {

            comparacao = produtosCadastrados[i].compareTo(produtoProcurado);
            if (comparacao == 0) {
                produto = produtosCadastrados[i];
                localizado = true;
            }
        }

        return produto;
    }

    private static void mostrarProduto(Produto produto) {

        cabecalho();
        String mensagem = "Dados inválidos para o produto!";

        if (produto != null) {
            mensagem = String.format("Dados do produto:\n%s", produto);
        }

        System.out.println(mensagem);
    }

    static void listarTodosOsProdutos() {

        cabecalho();
        System.out.println("\nPRODUTOS CADASTRADOS:");
        for (int i = 0; i < quantosProdutos; i++) {
            System.out.println(String.format("%02d - %s", (i + 1), produtosCadastrados[i].toString()));
        }
    }

    public static Pedido iniciarPedido() {

        Pedido pedido = new Pedido();
        Produto produto;
        int numProdutos;

        listarTodosOsProdutos();
        System.out.println("Incluindo produtos no pedido...");
        numProdutos = lerOpcao("Quantos produtos serão incluídos no pedido?", Integer.class);
        for (int i = 0; i < numProdutos; i++) {
            produto = localizarProdutoDescricao();
            if (produto == null) {
                System.out.println("Produto não encontrado");
                i--;
            } else {
                pedido.incluirProduto(produto);
            }
        }

        return pedido;
    }

    public static void finalizarPedido(Pedido novoPedido) {
        if (novoPedido != null) {
            pilhaPedidos.empilhar(novoPedido);
            filaPedidos.enfileirar(novoPedido);

        } else {
            System.out.println("Não foi possível finalizar: pedido nulo.");
        }
    }

    public static void listarProdutosPedidosRecentes() {
        int quantidade = lerOpcao("Quantos pedidos mais recentes devem ser considerados?", Integer.class);
        Pilha<Pedido> pedidosRecuperados = pilhaPedidos.subPilha(quantidade);
        Produto[] produtosUnicos = new Produto[quantosProdutos];
        int totalProdutos = 0;

        while (!pedidosRecuperados.vazia()) {
            Pedido pedidoAtual = pedidosRecuperados.desempilhar();
            Produto[] itens = pedidoAtual.getProdutos();

            for (Produto item : itens) {
                if (item == null)
                    break;

                boolean jaExiste = false;
                for (int j = 0; j < totalProdutos; j++) {
                    if (item.equals(produtosUnicos[j])) {
                        jaExiste = true;
                        break;
                    }
                }

                if (!jaExiste) {
                    produtosUnicos[totalProdutos++] = item;
                }
            }
        }

        for (int i = 0; i < totalProdutos; i++) {
            System.out.println(produtosUnicos[i]);
        }
    }

    public static void calcularValorMedio() {
        int n = lerOpcao("Quantos primeiros pedidos considerar?", Integer.class);
        double soma = 0;
        int contador = 0;

        Fila<Pedido> auxiliar = new Fila<>();

        while (!filaPedidos.vazia() && contador < n) {
            Pedido p = filaPedidos.desenfileirar();
            soma += p.valorFinal();
            contador++;
            auxiliar.enfileirar(p);
        }

        
        while (!auxiliar.vazia()) {
            filaPedidos.enfileirar(auxiliar.desenfileirar());
        }

        double media = soma / contador;
        System.out.printf("Valor médio dos %d primeiros pedidos: R$ %.2f%n", contador, media);
        
    }

    public static void filtrarPorValorTotal() {
        double valor = lerOpcao("Informe o valor limite:", Double.class);
        int qtd = lerOpcao("Quantos primeiros pedidos considerar?", Integer.class);

        Fila<Pedido> acima = new Fila<>();
        Fila<Pedido> auxiliar = new Fila<>();
        int contador = 0;

        while (!filaPedidos.vazia() && contador < qtd) {
            Pedido p = filaPedidos.desenfileirar();
            if (p.valorFinal() > valor) {
                acima.enfileirar(p);
            }
            auxiliar.enfileirar(p);
            contador++;
        }

        
        while (!auxiliar.vazia()) {
            filaPedidos.enfileirar(auxiliar.desenfileirar());
        }

        System.out.println("Pedidos com valor acima de R$ " + String.format("%.2f", valor) + ":");
        System.out.println(acima);

    }

    public static void filtrarPorProduto() {
        System.out.print("Informe o nome do produto: ");
        String nomeProd = teclado.nextLine();
        int qntd = lerOpcao("Quantos primeiros pedidos considerar?", Integer.class);

        Fila<Pedido> contendo = new Fila<>();
        Fila<Pedido> auxiliar = new Fila<>();
        int contador = 0;

        while (!filaPedidos.vazia() && contador < qntd) {
            Pedido p = filaPedidos.desenfileirar();

            boolean contemProduto = false;
            for (Produto prod : p.getProdutos()) {
                if (prod != null && prod.getDescricao().equalsIgnoreCase(nomeProd)) {
                    contemProduto = true;
                    break;
                }
            }

            if (contemProduto) {
                contendo.enfileirar(p);
            }

            auxiliar.enfileirar(p);
            contador++;
        }

        
        while (!auxiliar.vazia()) {
            filaPedidos.enfileirar(auxiliar.desenfileirar());
        }

        System.out.println("Pedidos contendo o produto \"" + nomeProd + "\":");
        System.out.println(contendo);
        
    }

    static void ordenarProdutos(){
        cabecalho();
        
        Mergesort<Produto> mergesort = new Mergesort<>();
        produtosCadastrados = mergesort.ordenar(produtosCadastrados, Produto::compareTo);

        ordenador = null;
    }

    static void embaralharProdutos(){
        Collections.shuffle(Arrays.asList(produtosCadastrados));
    }

    static void fazerBuscaSequencial(){
        IBuscador<Produto> buscador = new BuscaSequencial<>(produtosCadastrados);
        Produto prod = localizarProduto(buscador);
        resultadoBusca(prod, buscador);
    }

    static void fazerBuscaBinaria(){
        IBuscador<Produto> buscador = new BuscaBinaria<>(produtosCadastrados, Produto::compareTo);
        Produto prod = localizarProduto(buscador);
        resultadoBusca(prod, buscador);
    }

    static Produto localizarProduto(IBuscador<Produto> buscador) {
        cabecalho();
        System.out.println("Localizando um produto");
        System.out.print("Digite a descrição do produto: ");
        String desc = teclado.nextLine();
        Produto busca = new ProdutoNaoPerecivel(desc, 0.1);

        Produto encontrado = buscador.buscar(busca);
        
        return encontrado;
    }

    private static void resultadoBusca(Produto produto, IBuscador<Produto> buscador) {
        cabecalho();
        StringBuilder  mensagem = new StringBuilder("Produto não encontrado.\n");
        
        if(produto!=null){
            mensagem = new StringBuilder(String.format("%s\n", produto));            
        }

        mensagem.append(String.format("\nTotal de comparações: %d\n", buscador.getComparacoes()));
        mensagem.append(String.format("Tempo gasto: %,.0f nanossegundos\n", buscador.getTempo()));
        
        
        
        System.out.println(mensagem.toString());
    }

    public static void main(String[] args) {
        teclado = new Scanner(System.in, Charset.forName("UTF-8"));
        nomeArquivoDados = "produtos.txt";
        produtosCadastrados = lerProdutos(nomeArquivoDados);
        Pedido pedido = null;


        int opcao = -1;

        do {
            opcao = menu();
            switch (opcao) {
                case 1 -> listarTodosOsProdutos();
                case 2 -> mostrarProduto(localizarProduto());
                case 3 -> mostrarProduto(localizarProdutoDescricao());
                case 4 -> pedido = iniciarPedido();
                case 5 -> finalizarPedido(pedido);
                case 6 -> listarProdutosPedidosRecentes();
                case 7 -> calcularValorMedio();
                case 8 -> filtrarPorValorTotal();
                case 9 -> filtrarPorProduto();
                case 10 -> ordenarProdutos();
                case 11 -> embaralharProdutos();
                case 12 -> fazerBuscaSequencial();
                case 13 -> fazerBuscaBinaria();
            }
            pausa();
        } while (opcao != 0);

        teclado.close();
    }
}