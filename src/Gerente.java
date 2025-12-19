public class Gerente extends Pessoa {

    public Gerente(String id, String nome, String email, String senha) {
        super(id, nome, email, senha);
    }

    @Override
    public NivelAcesso getNivelAcesso() {
        return NivelAcesso.GERENTE;
    }

    @Override
    public String toString() {
        return super.toString();
    }
}
