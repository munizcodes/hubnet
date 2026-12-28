# Hubnet

Sistema web de gestão operacional para um provedor de internet pequeno. Permite controlar clientes, chamados técnicos, agenda de visitas, atendimento em campo pelo técnico, monitoramento de quedas por bairro, painel de indicadores e exportação de relatórios em CSV.

## Tecnologias

- Back-end: Java 21, Spring Boot, Spring Security com JWT, Spring Data JPA e Flyway
- Banco de dados: PostgreSQL
- Front-end: React, TypeScript e Vite
- Monitoramento: Python com Flask
- Infraestrutura local: Docker Compose
- Testes: JUnit (Java), pytest (Python) e Vitest (React)

## Perfis de acesso

- Administrador: acesso total ao sistema, incluindo gestão de usuários e monitoramento.
- Atendente: cadastro de clientes, abertura e acompanhamento de chamados e agendamento de visitas.
- Técnico: visualização apenas das próprias visitas e registro do atendimento realizado.

## Etapas do projeto

- [x] Etapa 1: estrutura, Docker Compose, banco e login
- [x] Etapa 2: clientes e chamados
- [x] Etapa 3: agenda e tela do técnico
- [ ] Etapa 4: monitoramento em Python e alertas de queda
- [ ] Etapa 5: painel e relatório
- [ ] Etapa 6: testes finais, dados de exemplo e README com prints e passo a passo para rodar

## Como rodar com Docker Compose

1. Copie o arquivo de exemplo de variáveis de ambiente:

```bash
cp .env.example .env
```

2. Ajuste as senhas e chaves no arquivo `.env`.

3. Suba os containers:

```bash
docker compose up --build
```

4. Acesse no navegador:

- Aplicação web: `http://localhost:5173`
- API back-end: `http://localhost:8080`
