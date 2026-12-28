import { Link } from 'react-router-dom';
import { useAuth } from '../contexts/AuthContext';
import type { PerfilUsuario } from '../types/auth';

const DESCRICAO_PERFIL: Record<PerfilUsuario, string> = {
  ADMIN: 'Você tem acesso completo para gerenciar usuários, clientes, chamados, agenda e monitoramento.',
  ATENDENTE: 'Você pode cadastrar clientes, abrir chamados técnicos e agendar visitas para os técnicos.',
  TECNICO: 'Você visualiza suas visitas agendadas e registra o início, a solução e a conclusão de cada atendimento.',
};

export function HomePage() {
  const { usuario } = useAuth();
  if (!usuario) return null;

  return (
    <div className="page-stack">
      <div className="page-header">
        <div>
          <h1>Olá, {usuario.nome}</h1>
          <p className="muted">{DESCRICAO_PERFIL[usuario.perfil]}</p>
        </div>
      </div>

      <section className="grid-cards">
        <article className="card">
          <h2>Perfil ativo</h2>
          <p className="metric-value">{usuario.perfil}</p>
          <p className="muted">{usuario.email}</p>
        </article>

        {usuario.perfil === 'ADMIN' && (
          <article className="card">
            <h2>Gestão de usuários</h2>
            <p className="muted">Cadastre novos atendentes, técnicos ou administradores e controle acessos.</p>
            <div className="card-actions">
              <Link to="/usuarios" className="btn btn-primary btn-sm">
                Abrir usuários
              </Link>
            </div>
          </article>
        )}
      </section>
    </div>
  );
}
