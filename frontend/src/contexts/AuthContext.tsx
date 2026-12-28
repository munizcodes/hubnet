import { createContext, useContext, useEffect, useState, type ReactNode } from 'react';
import { apiRequest, limparToken, obterToken, salvarToken } from '../api/client';
import type { LoginResponse, Usuario } from '../types/auth';

interface AuthContextValue {
  usuario: Usuario | null;
  carregando: boolean;
  entrar: (email: string, senha: string) => Promise<Usuario>;
  sair: () => void;
}

const AuthContext = createContext<AuthContextValue | undefined>(undefined);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [usuario, setUsuario] = useState<Usuario | null>(null);
  const [carregando, setCarregando] = useState(true);

  useEffect(() => {
    const token = obterToken();
    if (!token) {
      setCarregando(false);
      return;
    }

    apiRequest<Usuario>('/auth/me')
      .then((dados) => setUsuario(dados))
      .catch(() => {
        limparToken();
        setUsuario(null);
      })
      .finally(() => setCarregando(false));
  }, []);

  const entrar = async (email: string, senha: string): Promise<Usuario> => {
    const resposta = await apiRequest<LoginResponse>('/auth/login', {
      method: 'POST',
      body: JSON.stringify({ email, senha }),
    });
    salvarToken(resposta.token);
    setUsuario(resposta.usuario);
    return resposta.usuario;
  };

  const sair = () => {
    limparToken();
    setUsuario(null);
  };

  return (
    <AuthContext.Provider value={{ usuario, carregando, entrar, sair }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth(): AuthContextValue {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth precisa ser usado dentro de AuthProvider.');
  }
  return context;
}
