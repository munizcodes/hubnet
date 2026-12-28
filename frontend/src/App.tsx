import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import { Layout } from './components/Layout';
import { AuthProvider, useAuth } from './contexts/AuthContext';
import { ThemeProvider } from './contexts/ThemeContext';
import { AgendaPage } from './pages/AgendaPage';
import { ChamadoDetalhePage } from './pages/ChamadoDetalhePage';
import { ChamadosPage } from './pages/ChamadosPage';
import { ClientesPage } from './pages/ClientesPage';
import { LoginPage } from './pages/LoginPage';
import { MonitoramentoPage } from './pages/MonitoramentoPage';
import { PainelPage } from './pages/PainelPage';
import { TecnicoVisitasPage } from './pages/TecnicoVisitasPage';
import { UsuariosPage } from './pages/UsuariosPage';
import type { PerfilUsuario } from './types/auth';

function RotaProtegida({
  children,
  perfisPermitidos,
}: {
  children: React.ReactNode;
  perfisPermitidos?: PerfilUsuario[];
}) {
  const { usuario, carregando } = useAuth();

  if (carregando) {
    return (
      <div className="loading-screen">
        <p>Carregando...</p>
      </div>
    );
  }

  if (!usuario) {
    return <Navigate to="/login" replace />;
  }

  if (perfisPermitidos && !perfisPermitidos.includes(usuario.perfil)) {
    return <Navigate to="/" replace />;
  }

  return <Layout>{children}</Layout>;
}

function RotasApp() {
  const { usuario, carregando } = useAuth();

  if (carregando) {
    return (
      <div className="loading-screen">
        <p>Carregando...</p>
      </div>
    );
  }

  const rotaInicial = usuario?.perfil === 'TECNICO' ? '/tecnico/visitas' : '/';

  return (
    <Routes>
      <Route path="/login" element={usuario ? <Navigate to={rotaInicial} replace /> : <LoginPage />} />
      <Route
        path="/"
        element={
          usuario?.perfil === 'TECNICO' ? (
            <Navigate to="/tecnico/visitas" replace />
          ) : (
            <RotaProtegida perfisPermitidos={['ADMIN', 'ATENDENTE']}>
              <PainelPage />
            </RotaProtegida>
          )
        }
      />
      <Route
        path="/clientes"
        element={
          <RotaProtegida perfisPermitidos={['ADMIN', 'ATENDENTE']}>
            <ClientesPage />
          </RotaProtegida>
        }
      />
      <Route
        path="/chamados"
        element={
          <RotaProtegida perfisPermitidos={['ADMIN', 'ATENDENTE']}>
            <ChamadosPage />
          </RotaProtegida>
        }
      />
      <Route
        path="/chamados/:id"
        element={
          <RotaProtegida perfisPermitidos={['ADMIN', 'ATENDENTE']}>
            <ChamadoDetalhePage />
          </RotaProtegida>
        }
      />
      <Route
        path="/agenda"
        element={
          <RotaProtegida perfisPermitidos={['ADMIN', 'ATENDENTE']}>
            <AgendaPage />
          </RotaProtegida>
        }
      />
      <Route
        path="/tecnico/visitas"
        element={
          <RotaProtegida perfisPermitidos={['TECNICO']}>
            <TecnicoVisitasPage />
          </RotaProtegida>
        }
      />
      <Route
        path="/monitoramento"
        element={
          <RotaProtegida perfisPermitidos={['ADMIN']}>
            <MonitoramentoPage />
          </RotaProtegida>
        }
      />
      <Route
        path="/usuarios"
        element={
          <RotaProtegida perfisPermitidos={['ADMIN']}>
            <UsuariosPage />
          </RotaProtegida>
        }
      />
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}

export function App() {
  return (
    <ThemeProvider>
      <AuthProvider>
        <BrowserRouter>
          <RotasApp />
        </BrowserRouter>
      </AuthProvider>
    </ThemeProvider>
  );
}
