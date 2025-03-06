import java.io.*;
import java.nio.charset.Charset;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

public class Comercio {
    static final int MAX_NOVOS_PRODUTOS = 10;
    static final int MAX_PEDIDOS = 10; 

    static String nomeArquivoDados = "dadosProdutos.csv";
    static String nomeArquivoPedidos = "pedidos.csv";

    static Scanner teclado;
    static Produto[] produtosCadastrados;
    static Pedido[] pedidosCadastrados;
    
    static int quantosProdutos;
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
            quantosProdutos = 0;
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

    public static Pedido iniciarPedido() {
        if (quantPedidos >= MAX_PEDIDOS) {
            System.out.println("Não é possível iniciar mais pedidos.");
            return null;
        }
    
        Pedido novoPedido = new Pedido();
        while (true) {
            listarTodosOsProdutos();
            System.out.print("Digite o número do produto para adicionar ao pedido (ou -1 para finalizar): ");
            int escolha = Integer.parseInt(teclado.nextLine());
    
            if (escolha == -1) break;
            if (escolha < 0 || escolha >= quantosProdutos) {
                System.out.println("Escolha inválida.");
                continue;
            }
    
            novoPedido.incluirProduto(produtosCadastrados[escolha]);
        }
    
        System.out.println("Pedido iniciado com sucesso!");
        return novoPedido;
    }
    

    public static void finalizarPedido(Pedido pedido) {
        if (pedido == null) {
            System.out.println("Nenhum pedido iniciado.");
            return;
        }
        if (quantPedidos >= MAX_PEDIDOS) {
            System.out.println("Capacidade máxima de pedidos atingida.");
            return;
        }

        pedidosCadastrados[quantPedidos++] = pedido;
        System.out.println("Pedido finalizado com sucesso!");
    }

    public static void salvarPedidos(String nomeArquivo) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(nomeArquivo, false))) {
            for (int i = 0; i < quantPedidos; i++) {
                writer.write(pedidosCadastrados[i].resumo() + "\n");
            }
            System.out.println("Pedidos salvos com sucesso em " + nomeArquivo);
        } catch (IOException e) {
            System.out.println("Erro ao salvar pedidos: " + e.getMessage());
        }
    }

    public static void salvarProdutos(String nomeArquivo) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(nomeArquivo, false))) {
            writer.write(quantosProdutos + "\n");
            for (int i = 0; i < quantosProdutos; i++) {
                if (produtosCadastrados[i] != null) {
                    writer.write(produtosCadastrados[i].gerarDadosTexto() + "\n");
                }
            }
            System.out.println("Produtos salvos em " + nomeArquivo);
        } catch (IOException e) {
            System.out.println("Erro ao salvar produtos: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        teclado = new Scanner(System.in, Charset.forName("ISO-8859-2"));
        produtosCadastrados = lerProdutos(nomeArquivoDados);
        pedidosCadastrados = new Pedido[MAX_PEDIDOS];
        quantPedidos = 0;

        int opcao;
        do {
            opcao = menu();
            switch (opcao) {
                case 1 -> listarTodosOsProdutos();
                case 2 -> localizarProdutos();
                case 3 -> cadastrarProduto();
                case 4 -> iniciarPedido();
                case 5 -> finalizarPedido(iniciarPedido());
            }
            pausa();
        } while (opcao != 0);

        salvarProdutos(nomeArquivoDados);
        salvarPedidos(nomeArquivoPedidos);
        teclado.close();
    }
}
