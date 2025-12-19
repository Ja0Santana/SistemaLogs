import java.time.LocalDateTime;

public class LogAcesso {
    private final String idPessoa;
    private final String nomeArea;
    private final Resultado resultado;
    private final Motivo motivo;
    private final LocalDateTime dataHora;

    public LogAcesso(String idPessoa,String nomeArea, Resultado resultado, Motivo motivo, LocalDateTime dataHora) {
        this.idPessoa = idPessoa;
        this.nomeArea = nomeArea;
        this.resultado = resultado;
        this.motivo = motivo;
        this.dataHora = dataHora;
    }

    public Resultado getResultado() {
        return resultado;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public String getIdPessoa() {
        return idPessoa;
    }

    public String getNomeArea() {
        return nomeArea;
    }

    public Motivo getMotivo() {
        return motivo;
    }

    @Override
    public String toString() {
        return "LogAcesso {" +
                "idPessoa='" + getIdPessoa() + '\'' +
                ", Nome da Area='" + getNomeArea() + '\'' +
                ", Data e Hora=" + getDataHora() +
                ", Resultado='" + getResultado() + '\'' +
                ", Motivo='" + getMotivo() + '\'' +
                '}';
    }
}
