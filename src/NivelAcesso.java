public enum NivelAcesso {
    VISITANTE, //0
    FUNCIONARIO, //1
    GERENTE,  //2
    ADMINISTRADOR;  //3

    boolean temAcessoA (NivelAcesso minimo){
        return this.ordinal() >= minimo.ordinal();
    }
}
