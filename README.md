# Projeto Armazém

Sistema de gestão de armazém em **Java + JavaFX**, para a disciplina de **Programação 2**
(Engenharia de Computação, CESUPA — prof. Pedro Girotto).

Dois perfis de usuário: **Gerente do Armazém** (cadastra o armazém e gerencia o estoque)
e **Cliente** (escolhe um armazém, monta o pedido e finaliza a compra).

## Equipe

- Ricardo Miller 
- Maria Luiza Cardoso
- Matheus de Aviz

## Requisitos

- JDK 17 ou superior
- Maven 3.8 ou superior (o JavaFX é baixado automaticamente pelo Maven)

## Como executar

```bash
git clone <https://github.com/RiMi-001/Armazem>
cd armazem
mvn javafx:run
```

Os dados são gravados em `dados_armazem.bin`, na pasta de execução, e recarregados ao iniciar.
Para começar do zero, apague esse arquivo.

## Primeiros passos

1. Na tela de login, escolha **Gerente do Armazém**, preencha nome, e-mail e senha
   (mínimo de 6 caracteres), clique em **Cadastrar** e depois em **Entrar**.
2. Aba **Armazém**: informe nome, endereço e capacidade máxima (kg).
3. Aba **Produtos**: cadastre alimentos, bebidas e eletrônicos. Estoque baixo aparece em laranja
   e produtos vencidos em vermelho. Use os botões para editar, remover, reabastecer e salvar.
4. Saia, cadastre um **Cliente**, escolha o armazém, adicione produtos ao pedido
   (o total e o tempo de espera aparecem na tela) e clique em **Finalizar pedido**.

## Estrutura

- `src/main/java/br/cesupa/armazem/model/` — regras de negócio (sem dependência de JavaFX)
- `src/main/java/br/cesupa/armazem/ui/` — telas JavaFX e controladores
- `diagrama.puml` — diagrama UML de classes (visualize em <https://www.plantuml.com/plantuml>)
