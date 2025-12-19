# Sistema de Controle de Acesso

## 📝 Sobre o Projeto
Este projeto implementa um sistema de controle de acessos robusto, capaz de gerenciar pessoas e áreas restritas, além de registrar todas as tentativas de acesso. O sistema processa dados de entrada a partir de arquivos e gera relatórios detalhados sobre as atividades.

## ⚙️ Funcionalidades Principais

* **Carregamento de Dados:** Importa informações de pessoas e áreas restritas a partir de arquivos, com tratamento de erros para formatos inválidos.
* **Processamento de Tentativas:** Lê e processa tentativas de acesso, validando credenciais e permissões específicas para cada área.
* **Salvamento de Relatórios:** Exporta o relatório gerado para um arquivo de saída especificado.
* **Geração de Relatórios Abrangentes:** Produz uma análise completa que inclui:
    * Todos os logs de acesso.
    * Resumo de logs permitidos e negados.
    * Contagem de tentativas por pessoa e por área.
    * Contagem de negativas por motivo.
    * Porcentagem de sucesso por pessoa.
    * Registro da primeira tentativa negada em área crítica.
    * Lista de erros ocorridos durante a importação de dados.

## 🛠 Tecnologias Utilizadas
* Java
