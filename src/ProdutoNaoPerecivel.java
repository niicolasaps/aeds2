public class ProdutoNaoPerecivel extends Produto {
    

    public ProdutoNaoPerecivel(String descricao, double precoCusto, double margemLucro){
        super(descricao, precoCusto, margemLucro);
    }


    public ProdutoNaoPerecivel(String descricao, double precoCusto){
        super(descricao, precoCusto);
    }

    public double valorDeVenda(){
        return precoCusto * (1+margemLucro);
    }


    @Override
    public String gerarDadosTexto() {
    	
		String precoCustoFormatado = String.format("%.2f", precoCusto).replaceAll(",", ".");
		String margemLucroFormatada = String.format("%.2f", margemLucro).replaceAll(",", ".");
		
		return String.format("1;%s;%s;%s", descricao, precoCustoFormatado, margemLucroFormatada);
    }      
}
