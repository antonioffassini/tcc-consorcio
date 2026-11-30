# Seminário de TAPOO: Arquitetura Hexagonal

**Disciplina:** Tópicos Avançados de POO · **Grupo:** Pedro F. Fassini e Antônio F. Fassini · **Inscrição na planilha:** até **10/11** (primeiro a escolher leva; reserva: Engenharia de Software para Ciência de Dados) · **Apresentação:** entre 17/11 e 26/11, 35 a 45 minutos, os dois falando

## O que vamos fazer

Uma apresentação sobre a arquitetura hexagonal (*ports and adapters*), cobrindo o conteúdo pedido pelo enunciado, com um diferencial: o caso real é o nosso próprio motor de consórcio, que tem um domínio único servido por três adaptadores (jogo web, CLI de pesquisa e testes).

## Roteiro (40 min)

| Bloco | Min | Quem | Conteúdo |
|---|---|---|---|
| 1. Problema | 5 | Pedro | Acoplamento domínio × framework × banco; por que a regra de negócio "vaza" para o controller |
| 2. Definição | 7 | Pedro | Origem (Cockburn), portas de entrada e de saída, adaptadores primários e secundários, regra de dependência |
| 3. Relação com POO | 6 | Antônio | Inversão de dependência (o D do SOLID), interfaces como portas, polimorfismo nos adaptadores |
| 4. Família de arquiteturas | 5 | Antônio | Camadas × hexagonal × onion × clean architecture; DDD como complemento |
| 5. Caso real | 9 | Ambos | O motor de consórcio: domínio, portas, adaptador web, adaptador CLI (o TCC usa o mesmo domínio), testes sem framework |
| 6. Ferramentas | 3 | Antônio | Spring, injeção de dependência, ArchUnit para testar a regra de dependência |
| 7. Limites | 3 | Pedro | Custo de indireção, excesso de interfaces em sistema pequeno, quando não usar |
| 8. Tendências e fechamento | 2 | Pedro | Modular monolith, microsserviços, perguntas |

## Como vamos fazer

- **Slides:** design sóbrio; todo conceito acompanhado de código do nosso projeto, não de exemplo genérico.
- **Referências candidatas** (conferir cada uma na fonte primária antes de usar; nenhuma entra de memória):
  - Alistair Cockburn, texto original sobre arquitetura hexagonal;
  - Robert C. Martin, *Clean Architecture*;
  - Eric Evans, *Domain-Driven Design*;
  - Vaughn Vernon, *Implementing Domain-Driven Design*;
  - documentação do ArchUnit e do Spring.
- **Ensaio:** pelo menos uma vez com cronômetro, e revisão cruzada dos slides entre os dois.
- **Se houver tema próximo no mesmo dia** (DDD ou Arquitetura de Software): trocar slides com 48 h de antecedência, como recomenda o enunciado.

## O que este projeto recebe dos outros

- **Do POO:** o caso real e o código de exemplo. A ordem importa: o domínio Java tem de estar de pé até ~16/11.
- **Para o POO:** a pesquisa do seminário vira metade do relatório de padrões e de boas práticas.
