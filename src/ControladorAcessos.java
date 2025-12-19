import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.*;
import java.util.*;
import java.util.stream.*;

public class ControladorAcessos {
    private Map<String, AreaRestrita> mapAreas;
    private Map<String, Pessoa> mapPessoas;
    private Map<Boolean, List<LogAcesso>> mapResultados;
    private List<LogAcesso> listLogs;
    private List<String> listTentativasBrutas;
    private List<String> listErrosImportacao;
    private List<String> linhasDoRelatorio;

    public ControladorAcessos() {
        mapAreas = new HashMap<>();
        mapPessoas = new HashMap<>();
        listLogs = new ArrayList<>();
        listTentativasBrutas = new ArrayList<>();
        listErrosImportacao = new ArrayList<>();
        linhasDoRelatorio = new ArrayList<>();
    }

    void carregarPessoas(Path pathPessoas) {
        try (Stream<String> pessoas = Files.lines(pathPessoas)) {
            this.mapPessoas = pessoas.map(linhaPessoa -> {
                        try {
                            String[] partes = linhaPessoa.split(";");
                            if (partes.length != 5) {
                                throw new IllegalArgumentException("Formato de linha inválido: número incorreto de campos.");
                            }
                            String id = partes[0];
                            String nome = partes[1];
                            String email = partes[2];
                            String senha = partes[3];
                            String nivel = partes[4];
                            return switch (NivelAcesso.valueOf(nivel)) {
                                case VISITANTE -> new Visitante(id, nome, email, senha);
                                case FUNCIONARIO -> new Funcionario(id, nome, email, senha);
                                case GERENTE -> new Gerente(id, nome, email, senha);
                                case ADMINISTRADOR -> new Administrador(id, nome, email, senha);
                            };
                        } catch (EmailInvalidoException e) {
                            this.listErrosImportacao.add("Erro de email na linha: '" + linhaPessoa + "' - " + e.getMessage());
                            return null;
                        } catch (IllegalArgumentException e) {
                            this.listErrosImportacao.add("Erro de formato ou nível de acesso na linha: '" + linhaPessoa + "' - " + e.getMessage());
                            return null;
                        } catch (SenhaInvalidaException e) {
                            this.listErrosImportacao.add("Erro de senha na linha: '" + linhaPessoa + "' - " + e.getMessage());
                            return null;
                        } catch (Exception e) {
                            this.listErrosImportacao.add("Erro inesperado ao processar linha: '" + linhaPessoa + "' - " + e.getMessage());
                            return null;
                        }
                    }).filter(Objects::nonNull)
                    .collect(Collectors.toMap(Pessoa::getId, p -> p));
        } catch (IOException e) {
            this.listErrosImportacao.add("Erro de leitura do arquivo de pessoas: " + e.getMessage());
        }
    }

    void carregarAreas (Path pathAreas) {
        try(Stream<String> areas = Files.lines(pathAreas)) {
            this.mapAreas = areas.map(linhaArea -> {
                        try {
                            String[] partes = linhaArea.split(";");
                            if (partes.length != 2) {
                                throw new IllegalArgumentException("Formato de linha inválido: número incorreto de campos.");
                            }
                            String nomeArea = partes[0];
                            String nivelMinimoAcesso = partes[1];
                            return new AreaRestrita(nomeArea, NivelAcesso.valueOf(nivelMinimoAcesso));
                        } catch (IllegalArgumentException e) {
                            this.listErrosImportacao.add("Erro de formato ou nível de acesso na linha de área: '" + linhaArea + "' - " + e.getMessage());
                            return null;
                        } catch (Exception e) {
                            this.listErrosImportacao.add("Erro inesperado ao processar linha de área: '" + linhaArea + "' - " + e.getMessage());
                            return null;
                        }
                    })
                    .filter(Objects::nonNull)
                    .collect(Collectors.toMap(AreaRestrita::getNomeArea, a -> a));
        }catch (IOException e) {
            listErrosImportacao.add("Erro de leitura do arquivo de areas: " + e.getMessage());
        }
    }

    void carregarTentativas (Path pathTentativas) {
        try(Stream<String> tentativas = Files.lines(pathTentativas)) {
            this.listTentativasBrutas = tentativas.filter(t -> !t.isBlank() && !t.trim().startsWith("//"))
                    .collect(Collectors.toList());
        }catch (IOException e) {
            listErrosImportacao.add("Erro de leitura do arquivo de tentativas: " + e.getMessage());
        }
    }

    void processarTentativas() {
        this.listLogs = this.listTentativasBrutas.stream().peek(linha -> System.out.println("Processando linha de tentativa " + linha))
                .map(this::processarLinhaTentativa)
                .collect(Collectors.toList());

        mapResultados = this.listLogs.stream()
                .collect(Collectors.partitioningBy(log -> log.getResultado() == Resultado.PERMITIDO));

        System.out.println("\n--- Relatório de Logs Particionados ---");
        System.out.println("Logs Permitidos: " + mapResultados.getOrDefault(true, new ArrayList<>()).size());
        System.out.println("Logs Negados: " + mapResultados.getOrDefault(false, new ArrayList<>()).size());
    }

    public Map<String, AreaRestrita> getAreas() {
        return mapAreas;
    }
    public Map<String, Pessoa> getPessoas() {
        return mapPessoas;
    }
    public List<LogAcesso> getLogs() {
        return listLogs;
    }

    private LogAcesso processarLinhaTentativa(String linha) {
        String[] partes = linha.split(";");
        LocalDateTime dataHora;

        if (partes.length != 4) {
            return new LogAcesso("DESCONHECIDO", "DESCONHECIDO", Resultado.NEGADO, Motivo.FORMATO_LOG_INVALIDO, LocalDateTime.now());
        }

        String idPessoa = partes[0];
        String nomeArea = partes[1];
        String senhaInformada = partes[2];

        try {
            dataHora = LocalDateTime.parse(partes[3]);
        } catch (DateTimeException e) {
            return new LogAcesso(idPessoa, nomeArea, Resultado.NEGADO, Motivo.DATA_OU_HORA_INVALIDA, LocalDateTime.now());
        }

        Pessoa pessoa = mapPessoas.get(idPessoa);
        AreaRestrita area = mapAreas.get(nomeArea);

        if (pessoa == null) {
            return new LogAcesso(idPessoa, nomeArea, Resultado.NEGADO, Motivo.PESSOA_INEXISTENTE, dataHora);
        }
        if (area == null) {
            return new LogAcesso(idPessoa, nomeArea, Resultado.NEGADO, Motivo.AREA_INEXISTENTE, dataHora);
        }
        return area.registrarTentativa(pessoa, senhaInformada, dataHora);
    }

    public List<LogAcesso> retornarLogs(){
        return this.listLogs;
    }

    public Map<String, Long> contarTentativasPorPessoa() {
        return this.listLogs.stream().collect(Collectors.groupingBy(LogAcesso::getIdPessoa, Collectors.counting()));
    }

    public Map<String, Long> contarTentativasPorArea() {
        return this.listLogs.stream().collect(Collectors.groupingBy(LogAcesso::getNomeArea, Collectors.counting()));
    }

    public Map<Motivo, Long> contarNegativasPorMotivo() {
        return this.listLogs.stream().filter(l -> l.getResultado() == Resultado.NEGADO).collect(Collectors.groupingBy(LogAcesso::getMotivo, Collectors.counting()));
    }

    public Map<String, Double> porcentagemSucessoPorPessoa() {
        return this.listLogs.stream().collect(Collectors.groupingBy(LogAcesso::getIdPessoa, Collectors.collectingAndThen(Collectors.toList(), listaDelogs -> {
            long total = listaDelogs.size();
            if (total == 0) return 0.0;
            long sucessos = listaDelogs.stream().filter(log -> log.getResultado() == Resultado.PERMITIDO).count();
            double porcentagem = ((double) sucessos / total) * 100.0;
            return new BigDecimal(porcentagem).setScale(2, RoundingMode.HALF_UP).doubleValue();
        })));
    }

    public Optional<LogAcesso> primeiraTentativaNegadaEmAreaCritica() {
        return this.listLogs.stream().filter(l -> l.getResultado() == Resultado.NEGADO)
                .filter(p-> {
                    AreaRestrita area = mapAreas.get(p.getNomeArea());
                    if (area == null) {
                        return false;
                    }
                    NivelAcesso nivel = area.getNivelMinimoAcesso();
                    return nivel == NivelAcesso.GERENTE || nivel == NivelAcesso.ADMINISTRADOR;
                }).findFirst();
    }

    public void salvarRelatorio(Path pathSaida) throws IOException {
        int permitidos = Integer.parseInt(String.valueOf(mapResultados.getOrDefault(true, new ArrayList<>()).size()));
        int negados = Integer.parseInt(String.valueOf(mapResultados.getOrDefault(false, new ArrayList<>()).size()));
        System.out.println("Salvando no arquivo...");
        linhasDoRelatorio.add("--- Todos os logs ---");
        linhasDoRelatorio.add(listLogs.stream().map(LogAcesso::toString).collect(Collectors.joining("\n")));
        linhasDoRelatorio.add("\n--- Relatório de Logs Particionados ---");
        linhasDoRelatorio.add("--- Total de tentativas: " + (permitidos + negados));
        linhasDoRelatorio.add("--- Logs Permitidos: " + permitidos);
        linhasDoRelatorio.add("--- Logs Negados: " + negados);
        linhasDoRelatorio.add("\n--- Tentativas por pessoa: ---");
        linhasDoRelatorio.add(contarTentativasPorPessoa().toString());
        linhasDoRelatorio.add("\n---Tentativas por area: ---");
        linhasDoRelatorio.add(contarTentativasPorArea().toString());
        linhasDoRelatorio.add("\n--- Tentativas negadas por motivo: ---");
        linhasDoRelatorio.add(contarNegativasPorMotivo().toString());
        linhasDoRelatorio.add("\n--- Porcentagem de sucesso por pessoa: ---");
        linhasDoRelatorio.add(porcentagemSucessoPorPessoa().toString());
        linhasDoRelatorio.add("\n--- Primeira negada em área crítica: ---");
        primeiraTentativaNegadaEmAreaCritica().ifPresentOrElse(log ->
                        linhasDoRelatorio.add(String.valueOf(log)),
                () -> linhasDoRelatorio.add("Nenhuma tentativa crítica encontrada.")
        );
        linhasDoRelatorio.add("\n--- Erros de importação:---");
        Files.write(pathSaida, linhasDoRelatorio, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        Files.write(pathSaida, listErrosImportacao, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        System.out.println("Arquivo salvo!");
    }
}
