---
title: "Deploy do jogo no Render"
---

O jogo é um único processo Java que serve a página e a API na porta informada pela variável `PORT`. O `Dockerfile` compila, roda os testes e gera a imagem; o Render (plano gratuito) constrói essa imagem direto do GitHub.

# Passo a passo (cerca de 15 minutos, quase todo de espera do build)

1. **Subir o código para o GitHub.** No GitHub Desktop, faça o commit de `projetos/poo-jogo/` (prefixo `[POO]`) e o push para `antonioffassini/tcc-consorcio`.
2. **Criar o serviço.** Em https://dashboard.render.com, entre (pode ser com a conta do GitHub) e clique em **New → Web Service**.
3. **Conectar o repositório.** Escolha **Git Provider → GitHub** e autorize o Render a ler `antonioffassini/tcc-consorcio`. O repositório é privado: quem autoriza precisa ser o dono (Antônio) ou alguém com acesso de administrador.
4. **Configurar:**

   | Campo | Valor |
   |---|---|
   | Name | `consorcio-espera-ou-lance` (vira a URL) |
   | Branch | `main` (ou a branch em uso) |
   | **Root Directory** | `projetos/poo-jogo` |
   | Runtime / Language | **Docker** (o Render acha o `Dockerfile` sozinho) |
   | Instance Type | **Free** |

   Não é preciso variável de ambiente: o Render define `PORT` e o programa lê.
5. **Create Web Service.** O primeiro build leva de 5 a 10 minutos (baixa o Maven, as dependências e roda os 45 testes). No fim, o log mostra `Jogo no ar: http://localhost:10000` e o Render publica a URL `https://consorcio-espera-ou-lance.onrender.com`.
6. **Conferir** que a página abre, que dá para começar uma partida e que o modo regulador responde. Copie a URL para a seção 6 de `docs/documentacao.md`.

# Cuidados

- **O serviço gratuito dorme** depois de 15 minutos sem acesso. Antes de mostrar ao professor, abra a URL e espere carregar (cerca de um minuto).
- **As partidas ficam na memória.** Se o serviço dormir ou reiniciar, partidas em andamento se perdem; uma nova começa normalmente.
- **Se o build falhar nos testes**, o log do Render mostra qual teste quebrou; corrija o código, não o teste.

# Alternativa: Railway

Se o Render der problema: https://railway.app → **New Project → Deploy from GitHub repo** → escolha o repositório, em **Settings → Root Directory** coloque `projetos/poo-jogo`; o Railway também usa o `Dockerfile`. Em **Settings → Networking → Generate Domain** sai a URL pública.
