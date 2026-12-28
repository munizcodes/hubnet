import { useState, type ReactNode } from 'react';
import { NavLink, useNavigate } from 'react-router-dom';
import { useAuth } from '../contexts/AuthContext';
import { useTheme } from '../contexts/ThemeContext';
import type { PerfilUsuario } from '../types/auth';

const NOMES_PERFIL: Record<PerfilUsuario, string> = {
  ADMIN: 'Administrador',
  ATENDENTE: 'Atendente',
  TECNICO: 'Técnico',
};

interface NavItem {
  to: string;
  label: string;
  perfis: PerfilUsuario[];
}

const ITENS_MENU: NavItem[] = [
  { to: '/', label: 'Painel', perfis: ['ADMIN', 'ATENDENTE'] },
  { to: '/clientes', label: 'Clientes', perfis: ['ADMIN', 'ATENDENTE'] },
  { to: '/chamados', label: 'Chamados', perfis: ['ADMIN', 'ATENDENTE'] },
  { to: '/agenda', label: 'Agenda', perfis: ['ADMIN', 'ATENDENTE'] },
  { to: '/tecnico/visitas', label: 'Minhas visitas', perfis: ['TECNICO'] },
  { to: '/monitoramento', label: 'Monitoramento', perfis: ['ADMIN'] },
  { to: '/usuarios', label: 'Usuários', perfis: ['ADMIN'] },
];

export function Layout({ children }: { children: ReactNode }) {
  const { usuario, sair } = useAuth();
  const { tema, alternarTema } = useTheme();
  const navigate = useNavigate();
  const [menuAberto, setMenuAberto] = useState(false);

  const handleSair = () => {
    sair();
    navigate('/login');
  };

  const itensVisiveis = usuario
    ? ITENS_MENU.filter((item) => item.perfis.includes(usuario.perfil))
    : [];

  return (
    <div className="app-shell">
      <header className="topbar">
        <div className="topbar-inner">
          <div className="topbar-left">
            <button
              type="button"
              className="menu-toggle"
              aria-label="Abrir menu"
              onClick={() => setMenuAberto((v) => !v)}
            >
              Menu
            </button>
            <span className="brand">Hubnet</span>
            <nav className={`nav-links ${menuAberto ? 'open' : ''}`}>
              {itensVisiveis.map((item) => (
                <NavLink
                  key={item.to}
                  to={item.to}
                  end={item.to === '/'}
                  className={({ isActive }) => (isActive ? 'nav-link active' : 'nav-link')}
                  onClick={() => setMenuAberto(false)}
                >
                  {item.label}
                </NavLink>
              ))}
            </nav>
          </div>

          <div className="topbar-right">
            <button
              type="button"
              className="btn btn-secondary btn-sm"
              onClick={alternarTema}
            >
              {tema === 'claro' ? 'Tema escuro' : 'Tema claro'}
            </button>
            {usuario && (
              <div className="user-pill">
                <span className="user-name">{usuario.nome}</span>
                <span className="badge badge-neutral">{NOMES_PERFIL[usuario.perfil]}</span>
              </div>
            )}
            <button type="button" className="btn btn-ghost btn-sm" onClick={handleSair}>
              Sair
            </button>
          </div>
        </div>
      </header>

      <main className="main-content">{children}</main>

      <footer className="footer">
        <span>Hubnet — Muniz Codes</span>
      </footer>
    </div>
  );
}
