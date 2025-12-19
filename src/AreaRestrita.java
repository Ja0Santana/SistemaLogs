import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AreaRestrita {
    private final String nomeArea;
    private final NivelAcesso nivelMinimoAcesso;
    private final List<LogAcesso> listLogs;

    public AreaRestrita(String nomeArea, NivelAcesso nivelMinimoAcesso) {
        this.nomeArea = nomeArea;
        this.nivelMinimoAcesso = nivelMinimoAcesso;
        this.listLogs = new ArrayList<>();
    }

    public LogAcesso registrarTentativa (Pessoa p, String senhaInformada, LocalDateTime dataHora) {
        if (!p.autenticar(senhaInformada)) {
            return gerarLog(p.getId(), this.nomeArea, Resultado.NEGADO, Motivo.SENHA_INVALIDA, dataHora);
        }
        if (!p.getNivelAcesso().temAcessoA(this.nivelMinimoAcesso)) {
            return gerarLog(p.getId(), this.nomeArea, Resultado.NEGADO, Motivo.NIVEL_ACESSO_INSUFICIENTE, dataHora);
        }
        return gerarLog(p.getId(), this.nomeArea, Resultado.PERMITIDO,Motivo.SEM_MOTIVO, dataHora);
    }

    public String getNomeArea() {
        return nomeArea;
    }

    public NivelAcesso getNivelMinimoAcesso() {
        return nivelMinimoAcesso;
    }

    public List<LogAcesso> getLogs() {
        return Collections.unmodifiableList(listLogs);
    }

    private LogAcesso gerarLog(String p, String nomeArea, Resultado resultado, Motivo motivo, LocalDateTime dataHora) {
        LogAcesso log = new LogAcesso(p, nomeArea, resultado, motivo, dataHora);
        this.listLogs.add(log);
        return log;
    }
}
