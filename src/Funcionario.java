public class Funcionario extends Pessoa {

    public Funcionario(String id, String nome, String email, String senha) {
        super(id, nome, email, senha);
    }

    @Override
    public NivelAcesso getNivelAcesso() {
        return NivelAcesso.FUNCIONARIO;
    }

    @Override
    public String toString() {
        return super.toString();
    }
}
