import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.util.Locale;

public class ProdutoPerecivelTeste {

    static final int DIAS_PRODUTO_VENCIMENTO = 8;
    static final double EPSILON = 0.000001;

    static ProdutoPerecivel produtoValido;
    static LocalDate dataAtual;

    @BeforeEach
    public void prepare() {

        dataAtual = LocalDate.of(2024, 3, 20);

        Locale.setDefault(new Locale("pt", "BR"));

        produtoValido = new ProdutoPerecivel(
                "Produto teste valido",
                100,
                0.1,
                dataAtual.plusDays(DIAS_PRODUTO_VENCIMENTO));
    }

    @Test
    public void calculaPrecoCorretamente() {
        assertEquals(110.0, produtoValido.valorDeVenda(), EPSILON);
    }

    @Test
    public void naoCriaProdutoComDataDeValidadeAnterior() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new ProdutoPerecivel(
                        "Produto vencido",
                        5,
                        0.5,
                        dataAtual.minusDays(1)));
    }

    @Test
    public void calculaCorretamenteDescontoProximoDataValidade() {
        LocalDate dataSimulada = dataAtual.plusDays(DIAS_PRODUTO_VENCIMENTO - 1);
        ProdutoPerecivel produto = new ProdutoPerecivel(
                "Produto teste desconto",
                100,
                0.1,
                dataSimulada.plusDays(1));

        assertEquals(82.50, produto.valorDeVenda(), EPSILON);
    }

    @Test
    public void naoVendeProdutoForaDaDataDeValidade() {
        LocalDate dataExpirada = dataAtual.plusDays(DIAS_PRODUTO_VENCIMENTO + 1);
        ProdutoPerecivel produtoExpirado = new ProdutoPerecivel(
                "Produto expirado",
                100,
                0.1,
                dataAtual.plusDays(DIAS_PRODUTO_VENCIMENTO));

        assertThrows(IllegalStateException.class, produtoExpirado::valorDeVenda);
    }
}
