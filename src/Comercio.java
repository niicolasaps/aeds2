import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.Charset;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

public class Comercio {

    static final int MAX_NOVOS_PRODUTOS = 10;

    static String nomeArquivoDados;

    static Scanner teclado;

    static Produto[] produtosCadastrados;

    static int quantosProdutos;

    static final int MAX_PEDIDOS = 10;

    static Pedido[] pedidosCadastrados;

    static int quantPedidos;

    static void pausa() {
        System.out.println("Digite enter para continuar...");
        teclado.nextLine();
    }

    static void cabecalho() {
        System.out.println("AEDII COMÉRCIO DE COISINHAS");
        System.out.println("===========================");
    }

    static int menu() {
        cabecalho();
        System.out.println("1 - Listar todos os produtos");
        System.out.println("2 - Procurar e listar um produto");
        System.out.println("3 - Cadastrar novo produto");
        System.out.println("4 - Iniciar um novo pedido");
        System.out.println("5 - Finalizar um pedido");
        System.out.println("0 - Sair");
        System.out.print("Digite sua opção: ");
        return Integer.parseInt(teclado.nextLine());
    }

    static Produto[] lerProdutos(String nomeArquivoDados) {
        try {
            Scanner arquivo = new Scanner(new File(nomeArquivoDados));
            int quantidade = Integer.parseInt(arquivo.nextLine());
            produtosCadastrados = new Produto[quantidade + MAX_NOVOS_PRODUTOS];

            for (int i = 0; i < quantidade; i++) {
                String linha = arquivo.nextLine();
                produtosCadastrados[i] = Produto.criarDoTexto(linha);
            }
            quantosProdutos = quantidade;
            arquivo.close();
            return produtosCadastrados;
        } catch (IOException exception) {
            return null;
        }
    }

    static void listarTodosOsProdutos() {
        cabecalho();
        if (quantosProdutos == 0) {
            System.out.println("Nenhum produto cadastrado.");
        } else {
            for (int i = 0; i < quantosProdutos; i++) {
                System.out.println(produtosCadastrados[i]);
            }
        }
    }

    static void localizarProdutos() {
        cabecalho();
        System.out.println("Digite o nome do produto a localizar:");
        String desc = teclado.nextLine();
        Produto busca = new ProdutoNaoPerecivel(desc, 1);
        Produto resultado = null;
        for (int i = 0; i < quantosProdutos; i++) {
            if (produtosCadastrados[i].equals(busca)) {
                resultado = produtosCadastrados[i];
            }
        }
        if (resultado != null) {
            System.out.println(resultado);
        } else {
            System.out.println("Produto não encontrado");
        }
    }

    static void cadastrarProduto() {
        if (quantosProdutos >= produtosCadastrados.length) {
            System.out.println("Não é possível cadastrar mais produtos.");
            return;
        }

        cabecalho();
        System.out.println("Cadastro de novo produto");
        System.out.println("1 - Produto Não Perecível");
        System.out.println("2 - Produto Perecível");
        System.out.print("Escolha o tipo: ");
        int tipo = Integer.parseInt(teclado.nextLine());

        System.out.print("Descrição: ");
        String descricao = teclado.nextLine();

        System.out.print("Preço de custo: ");
        double precoCusto = Double.parseDouble(teclado.nextLine());

        System.out.print("Margem de lucro (padrão 0.2 se não informado): ");
        String margemInput = teclado.nextLine();
        double margemLucro = margemInput.isEmpty() ? 0.2 : Double.parseDouble(margemInput);

        Produto novoProduto;
        if (tipo == 1) {
            novoProduto = new ProdutoNaoPerecivel(descricao, precoCusto, margemLucro);
        } else {
            System.out.print("Data de validade (dd/MM/yyyy): ");
            LocalDate validade = LocalDate.parse(teclado.nextLine(), DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            novoProduto = new ProdutoPerecivel(descricao, precoCusto, margemLucro, validade);
        }

        produtosCadastrados[quantosProdutos++] = novoProduto;
        System.out.println("Produto cadastrado com sucesso!");
        salvarProdutos(nomeArquivoDados);
    }

    public static void salvarProdutos(String nomeArquivo) {
        try {
            FileWriter arquivoSaida = new FileWriter(nomeArquivo, Charset.forName("UTF-8"));
            arquivoSaida.append(quantosProdutos + "\n");
            for (int i = 0; i < produtosCadastrados.length; i++) {
                if (produtosCadastrados[i] != null)
                    arquivoSaida.append(produtosCadastrados[i].gerarDadosTexto() + "\n");
            }
            arquivoSaida.close();
            System.out.println("Arquivo " + nomeArquivo + " salvo.");
        } catch (IOException e) {
            System.out.println("Problemas no arquivo " + nomeArquivo + ". Tente novamente");
        }
    }

    public static Pedido iniciarPedido() {
        cabecalho();
        Pedido novoPedido = new Pedido();
        System.out.println("Iniciando um novo pedido...");

        boolean adicionandoProdutos = true;
        while (adicionandoProdutos) {
            System.out.println("Escolha o produto a adicionar ao pedido:");
            listarTodosOsProdutos();
            System.out.print("Digite o número do produto ou 0 para finalizar o pedido: ");
            int opcaoProduto = Integer.parseInt(teclado.nextLine());

            if (opcaoProduto == 0) {
                adicionandoProdutos = false;
            } else if (opcaoProduto > 0 && opcaoProduto <= quantosProdutos) {
                Produto produtoSelecionado = produtosCadastrados[opcaoProduto - 1];
                novoPedido.incluirProduto(produtoSelecionado);
            } else {
                System.out.println("Opção inválida. Tente novamente.");
            }
        }

        return novoPedido;
    }

    public static void finalizarPedido(Pedido pedido) {
        if (pedido != null && pedido.getQuantProdutos() > 0) {
            if (quantPedidos < MAX_PEDIDOS) {
                pedidosCadastrados[quantPedidos++] = pedido;
                System.out.println("Pedido finalizado com sucesso!");
            } else {
                System.out.println("Limite de pedidos alcançado. Não é possível finalizar mais pedidos.");
            }
        } else {
            System.out.println("Pedido vazio. Não é possível finalizar.");
        }
    }

    public static void salvarPedidos(String nomeArquivo) {
        try {
            FileWriter arquivoSaida = new FileWriter(nomeArquivo, Charset.forName("UTF-8"));
            for (int i = 0; i < quantPedidos; i++) {
                arquivoSaida.append(pedidosCadastrados[i].resumo() + "\n");
            }
            arquivoSaida.close();
            System.out.println("Pedidos salvos com sucesso no arquivo " + nomeArquivo);
        } catch (IOException e) {
            System.out.println("Erro ao salvar pedidos no arquivo " + nomeArquivo);
        }
    }

    public static void main(String[] args) {

        teclado = new Scanner(System.in, Charset.forName("UTF-8"));
        nomeArquivoDados = "dadosProdutos.csv";
        String nomeArquivoPedidos = "dadosPedidos.csv";
        produtosCadastrados = lerProdutos(nomeArquivoDados);
        pedidosCadastrados = new Pedido[MAX_PEDIDOS];
        Pedido pedido = null;

        int opcao = -1;

        do {
            opcao = menu();
            switch (opcao) {
                case 1 -> listarTodosOsProdutos();
                case 2 -> localizarProdutos();
                case 3 -> cadastrarProduto();
                case 4 -> pedido = iniciarPedido();
                case 5 -> {
                    finalizarPedido(pedido);
                    salvarPedidos(nomeArquivoPedidos);
                }
            }
            pausa();
        } while (opcao != 0);

        salvarProdutos(nomeArquivoDados);
        salvarPedidos(nomeArquivoPedidos);
        teclado.close();
    }
}
