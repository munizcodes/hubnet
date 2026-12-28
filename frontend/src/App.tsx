import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import { Layout } from './components/Layout';
import { AuthProvider, useAuth } from './contexts/AuthContext';
import { ThemeProvider } from './contexts/ThemeContext';
import { ChamadoDetalhePage } from './pages/ChamadoDetalhePage';
import { ChamadosPage } from './pages/ChamadosPage';
import { ClientesPage } from './pages/ClientesPage';
import { HomePage } from './pages/HomePage';
import { LoginPage } from './pages/LoginPage';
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

  return (
    <Routes>
      <Route path="/login" element={usuario ? <Navigate to="/" replace /> : <LoginPage />} />
      <Route
        path="/"
        element={
          <RotaProtegida>
            <HomePage />
          </RotaProtegida>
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
