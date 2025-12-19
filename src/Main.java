import java.nio.file.Path;

public class Main {
    public static void main(String[] args) {
        ControladorAcessos controlador = new ControladorAcessos();
        try {
            controlador.carregarPessoas(Path.of("pessoas.txt"));
            controlador.carregarAreas(Path.of("areas.txt"));
            controlador.carregarTentativas(Path.of("tentativas.txt"));
            controlador.processarTentativas();

            System.out.println("\n--- Tentativas por pessoa: ---");
            System.out.println(controlador.contarTentativasPorPessoa());

            System.out.println("\n--- Tentativas por área: ---");
            System.out.println(controlador.contarTentativasPorArea());

            System.out.println("\n--- Tentativas por motivo: ---");
            System.out.println(controlador.contarNegativasPorMotivo());

            System.out.println("\n--- Porcentagem de sucesso por pessoa: ---");
            System.out.println(controlador.porcentagemSucessoPorPessoa());

            System.out.println("\n--- Primeira negada em area crítica: ---");
            controlador.primeiraTentativaNegadaEmAreaCritica().ifPresentOrElse(
                    System.out::println,
                    () -> System.out.println("Nenhuma tentativa crítica encontrada.")
            );

            System.out.println("\n--- Todos os logs de acesso: ---");
            controlador.retornarLogs().forEach(System.out::println);

            controlador.salvarRelatorio(Path.of("relatorio_acessos.txt"));
        }catch (Exception e) {
            e.printStackTrace();
        }
    }
}