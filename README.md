# Hubnet

Sistema web de gestão operacional desenvolvido para um provedor de internet pequeno. Reúne cadastro de clientes, chamados técnicos, agenda de visitas, atendimento em campo pelo técnico, monitoramento de quedas por bairro, painel de indicadores e exportação de relatórios em CSV.

## Tecnologias

- Back-end: Java 21, Spring Boot, Spring Security com JWT, Spring Data JPA e Flyway
- Banco de dados: PostgreSQL
- Front-end: React, TypeScript e Vite
- Monitoramento: Python com Flask
- Ambiente local: Docker Compose
- Testes: JUnit (Java), pytest (Python) e Vitest (React)

## Perfis de acesso

- Administrador: acesso completo ao sistema, incluindo gestão de usuários e monitoramento de quedas.
- Atendente: cadastro de clientes, abertura e acompanhamento de chamados, agenda de visitas, painel e relatório CSV.
- Técnico: visualização apenas das próprias visitas em uma tela adaptada para celular, com registro de início, solução e conclusão.

## Funcionalidades

- Login com JWT e validação de permissões por perfil no back-end e no front-end.
- Cadastro e edição de clientes com endereço, bairro, plano contratado e situação da conexão.
- Chamados com prioridade, prazo de atendimento, situação, histórico automático, comentários e destaque visual para atrasados.
- Agenda de visitas com bloqueio de conflito de horário para o mesmo técnico.
- Tela do técnico para iniciar, anotar a solução e concluir atendimentos em campo.
- Serviço separado em Python (Flask) que simula o sinal das conexões e detecta quedas gerais: quando 3 ou mais clientes do mesmo bairro caem em até 10 minutos, cria um alerta de queda geral e um único chamado para o bairro, sem duplicar.
- Painel com chamados abertos, atrasados, tempo médio de solução, bairros com mais quedas, gráficos e filtro por período.
- Exportação de relatório de chamados em CSV.
- Tema claro e escuro, layout responsivo e rodapé "Muniz Codes".

## Telas

Os dados das imagens são fictícios.

### Painel

![Painel com indicadores e gráficos](docs/prints/painel.png)

### Chamados

![Lista de chamados com atrasados em destaque](docs/prints/chamados.png)

### Clientes

![Cadastro e lista de clientes](docs/prints/clientes.png)

### Agenda de visitas

![Agenda de visitas dos técnicos](docs/prints/agenda.png)

### Monitoramento

![Alerta de queda geral em um bairro](docs/prints/monitoramento.png)

### Tema escuro

![Painel no tema escuro](docs/prints/painel-escuro.png)

### Login

![Tela de login](docs/prints/login.png)

### Tela do técnico no celular

<img src="docs/prints/tecnico-celular.png" alt="Visitas do técnico no celular" width="300">

## Etapas do projeto

- [x] Etapa 1: estrutura, Docker Compose, banco e login
- [x] Etapa 2: clientes e chamados
- [x] Etapa 3: agenda e tela do técnico
- [x] Etapa 4: monitoramento em Python e alertas de queda
- [x] Etapa 5: painel e relatório
- [x] Etapa 6: testes finais, dados de exemplo e README com prints e passo a passo para rodar

## Estrutura de pastas

```text
hubnet/
├── docker-compose.yml
├── .env.example
├── docs/          # Prints das telas
├── backend/       # API Spring Boot, migrações Flyway e testes JUnit
├── frontend/      # Aplicação React + TypeScript + Vite e testes Vitest
└── monitor/       # Serviço de monitoramento em Python + Flask e testes pytest
```

## Como rodar com Docker Compose

1. Crie o arquivo `.env` a partir do modelo:

```bash
cp .env.example .env
```

2. Abra o `.env` e preencha as senhas e chaves (ex.: `POSTGRES_PASSWORD`, `JWT_SECRET` com no mínimo 32 caracteres e `MONITOR_API_KEY`).

3. Suba todos os serviços:

```bash
docker compose up --build
```

4. Acesse no navegador:

- Aplicação web: `http://localhost:5173`
- API back-end: `http://localhost:8080/api/saude`
- Serviço de monitoramento: `http://localhost:5000/saude`

## Contas fictícias iniciais

Ao iniciar com o banco vazio, o sistema cria dados fictícios de clientes, chamados, visitas e três contas de acesso:

| Perfil | E-mail | Senha |
| --- | --- | --- |
| Administrador | `admin@hubnet.local` | `Admin@123` |
| Atendente | `atendente@hubnet.local` | `Atendente@123` |
| Técnico | `tecnico@hubnet.local` | `Tecnico@123` |

## Como executar os testes

Back-end (JUnit):

```bash
cd backend
./mvnw test
```

No Windows PowerShell:

```powershell
cd backend
.\mvnw.cmd test
```

Front-end (Vitest):

```bash
cd frontend
npm install
npm test
```

Monitoramento (pytest):

```bash
cd monitor
python -m venv .venv
source .venv/bin/activate
pip install -r requirements.txt
pytest
```
