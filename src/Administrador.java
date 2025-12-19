public class Administrador extends Pessoa {

    public Administrador(String id, String nome, String email, String senha) {
        super(id, nome, email, senha);
    }

    @Override
    public NivelAcesso getNivelAcesso() {
        return NivelAcesso.ADMINISTRADOR;
    }

    @Override
    public String toString() {
        return super.toString();
    }
}
