public class Visitante extends Pessoa {

    public Visitante(String id, String nome, String email, String senha) {
        super(id, nome, email, senha);
    }

    @Override
    public NivelAcesso getNivelAcesso() {
        return NivelAcesso.VISITANTE;
    }

    @Override
    public String toString() {
        return super.toString();
    }
}
