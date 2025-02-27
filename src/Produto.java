import java.text.NumberFormat;
import java.time.Clock;
import java.time.LocalDate;

public abstract class Produto {
    private static final double MARGEM_PADRAO = 0.2;
    private static final double DESCONTO_PADRAO = 1.0;

    private static Clock clock = Clock.systemDefaultZone();

    private String descricao;
    private double precoCusto;
    private double margemLucro;

   
    private void init(String desc, double precoCusto, double margemLucro){

        if(desc.length()<3 ||precoCusto<=0||margemLucro<=0)
            throw new IllegalArgumentException("Valores inválidos para o produto");
        descricao = desc;
        this.precoCusto = precoCusto;
        this.margemLucro = margemLucro;
    }

    
    public Produto(String desc, double precoCusto, double margemLucro){
        init(desc, precoCusto, margemLucro);
    }

   
    public Produto(String desc, double precoCusto){
        init(desc, precoCusto, MARGEM_PADRAO);
    }

    
    public double valorDeVenda(){
        return this.precoCusto * (1+this.margemLucro) * this.getDesconto();
    }        

    
    @Override
    public String toString(){
        NumberFormat moeda = NumberFormat.getCurrencyInstance();
        return String.format("NOME: %s: %s", this.descricao, moeda.format(this.valorDeVenda()));
    }

    
    protected double getDesconto(){
        return DESCONTO_PADRAO;
    }

    
    protected static void setClock(Clock novoClock) {
        clock = novoClock != null ? novoClock : Clock.systemDefaultZone();
    }

    
    protected static LocalDate getDataAtual() {
        return LocalDate.now(clock);
    }

    
    protected static void resetClock() {
        clock = Clock.systemDefaultZone();
    }
}