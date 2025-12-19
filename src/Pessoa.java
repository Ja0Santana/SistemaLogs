import java.util.regex.Matcher;
import java.util.regex.Pattern;

public abstract class Pessoa implements Autenticavel, VerNivelAcesso {
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[a-zA-Z0-9._-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$");
    private static final Pattern SENHA_PATTERN = Pattern.compile(".{6,}");

    private final String id;
    private final String nome;
    private final String email;
    private final String senha;

    public Pessoa(String id, String nome, String email, String senha) {
        if (id == null || id.isEmpty()) {
            throw new IDInvalidoException("ID não podem ser nulo!");
        }
        if (nome == null || nome.isEmpty()) {
            throw new NomeInvalidoException("Nome não pode ser nulo");
        }
        this.id = id;
        this.nome = nome;
        Matcher matcherEmail = EMAIL_PATTERN.matcher(email);
        if (!matcherEmail.matches()) {
            throw new EmailInvalidoException("Email inválido: " + email);
        }
        this.email = email;
        Matcher matcherSenha = SENHA_PATTERN.matcher(senha);
        if (!matcherSenha.matches()) {
            throw new SenhaInvalidaException("Senha inválida");
        }
        this.senha = senha;
    }

    public String getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getEmail() {
        return email;
    }

    public String getSenha() {
        return senha;
    }

    @Override
    public boolean autenticar(String senha) {
        return senha != null && senha.equals(getSenha());
    }

    @Override
    public String toString() {
        return this.getClass().getSimpleName() +
                "id='" + getId() + '\'' +
                ", nome='" + getNome() + '\'' +
                ", email='" + getEmail() + '\'' +
                ", senha='" + getSenha() + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof Pessoa && this.id.equals(((Pessoa) obj).getId());
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
