# Manual do usuário — Estoque Gráfica

O menu à esquerda leva a todas as telas. Campos com * são obrigatórios.

## Registrar material que chegou
1. Clique em **Nova entrada**.
2. Em **Material**, escolha na lista ou digite um nome novo. Para um material novo, informe o **Tipo**.
3. Informe quantos pacotes chegaram e quantas unidades há em cada um.
4. Confira data e hora (já vêm preenchidas) e escreva o recebedor e o emissor.
5. Clique em **Confirmar entrada**. Para desistir, **Cancelar e limpar**.

## Abrir um pacote
1. Clique em **Em estoque** e depois na linha do material.
2. Selecione o pacote na lista.
3. Marque **Pacote aberto**. A mudança é salva na hora.
Se marcou por engano, desmarque (só é possível se nada foi retirado).

## Registrar uma retirada
1. Clique em **Nova saída** e escolha o material. O saldo aparece no topo.
2. Para levar pacotes inteiros, marque **Retirar pacote(s) fechado(s)** e informe quantos.
3. Para levar folhas ou unidades soltas, marque **Retirar unidades de pacote aberto** e informe quantas.
   O pacote precisa ter sido aberto antes.
4. Preencha retirante, emissor, finalidade e observações.
5. Clique em **Confirmar saída**.

## Consultar
- **Histórico de entradas** e **Histórico de saídas**: pesquise por nome, tipo ou período; clique numa
  linha para ver todos os detalhes.
- **Painel**: totais, e relatório de consumo (informe as datas e clique em **Gerar relatório**).

## Corrigir ou remover um material
**Em estoque** → clique no material → **Editar cadastro do material**. Um material sem estoque não
aparece na lista: marque **Incluir sem estoque** e filtre.

## Cópia de segurança
No **Painel**, clique em **Cópia de segurança** e salve o arquivo em um pendrive ou outro computador.
Faça isso pelo menos uma vez por semana.

## Problemas comuns
| Mensagem | O que fazer |
|---|---|
| Não foi possível conectar ao PostgreSQL | Ligue o serviço do PostgreSQL ou reinicie o computador |
| Usuário ou senha incorretos | Chamar quem instalou, para ajustar `database.properties` |
| Estoque insuficiente | Conferir o saldo; abrir outro pacote, se for o caso |
