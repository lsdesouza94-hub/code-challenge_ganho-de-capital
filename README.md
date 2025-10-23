# capital-gains


Solução em Kotlin para o desafio "Ganho de Capital".


## Decisões técnicas e arquiteturais


- Projeto simples com Gradle (Kotlin DSL) e Kotlin JVM.
- Dependência apenas do *Jackson Kotlin module* para desserializar/serializar JSON.
- Lógica encapsulada em `CapitalGainsService` para permitir testes unitários e reinicialização do estado por linha de entrada.
- O programa lê primeiro um arquivo `input.txt` na raiz do projeto, caso exista. Caso contrário, o programa lerá da `stdin`. 
Isto atende ao pedido de que a leitura venha de um arquivo `.txt` na árvore do projeto,
mas mantém compatibilidade com `stdin` (redirecionamento de input).
- Arredondamento para 2 casas decimais em todos os cálculos monetários.


## Como compilar

Pré-requisitos: JDK 17+ e Gradle (wrapper incluído).


No diretório raiz do projeto:


```bash
./gradlew build