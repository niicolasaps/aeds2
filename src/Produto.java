import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public abstract class Produto {
    private static final double MARGEM_PADRAO = 0.2;
    private static final double DESCONTO_PADRAO = 1.0;


    protected String descricao;
    protected double precoCusto;
    protected double margemLucro;

   
    private void init(String desc, double precoCusto, double margemLucro){

        if(desc.length()<3 ||precoCusto<=0||margemLucro<=0)
            throw new IllegalArgumentException("Valores inválidos para o produto");
        descricao = desc;
        this.precoCusto = precoCusto;
        this.margemLucro = margemLucro;
    }

    
    protected Produto(String desc, double precoCusto, double margemLucro){
        init(desc, precoCusto, margemLucro);
    }

   
    protected Produto(String desc, double precoCusto){
        init(desc, precoCusto, MARGEM_PADRAO);
    }

    
    public abstract double valorDeVenda();  

    
    @Override
    public String toString(){
        NumberFormat moeda = NumberFormat.getCurrencyInstance();
        return String.format("%s: %s", descricao, moeda.format(valorDeVenda()));
    }

    
    protected double getDesconto(){
        return DESCONTO_PADRAO;
    }

    @Override
    public boolean equals(Object obj){
        Produto outro = (Produto)obj;
        return this.descricao.toLowerCase().equals(outro.descricao.toLowerCase());
    }

    static Produto criarDoTexto(String linha){
        Produto novoProduto = null;
        String[] detalhes = linha.split(";");
        String descr = detalhes[1];
        double precoCusto = Double.parseDouble(detalhes[2].replace(",", ","));
        double margem = Double.parseDouble(detalhes[3].replace(",", ","));
        if(detalhes[0].equals("1")){
            novoProduto = new ProdutoNaoPerecivel(descr, precoCusto, margem);
        }
        else{
            LocalDate dataValidade = 
            LocalDate.parse(detalhes[4], DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            novoProduto = new ProdutoPerecivel(descr, precoCusto, margem, dataValidade);
        }
        return novoProduto;
    }

    public abstract String gerarDadosTexto();
}