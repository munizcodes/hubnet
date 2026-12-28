import { useState, type FormEvent } from 'react';
import { useNavigate } from 'react-router-dom';
import { ApiError } from '../api/client';
import { useAuth } from '../contexts/AuthContext';
import { useTheme } from '../contexts/ThemeContext';

export function LoginPage() {
  const { entrar } = useAuth();
  const { tema, alternarTema } = useTheme();
  const navigate = useNavigate();

  const [email, setEmail] = useState('');
  const [senha, setSenha] = useState('');
  const [erroGeral, setErroGeral] = useState('');
  const [errosCampo, setErrosCampo] = useState<Record<string, string>>({});
  const [enviando, setEnviando] = useState(false);

  const handleSubmit = async (event: FormEvent) => {
    event.preventDefault();
    setErroGeral('');
    setErrosCampo({});
    setEnviando(true);

    try {
      await entrar(email, senha);
      navigate('/', { replace: true });
    } catch (err) {
      if (err instanceof ApiError) {
        setErroGeral(err.mensagem);
        setErrosCampo(err.erros);
      } else {
        setErroGeral('Não foi possível conectar ao servidor.');
      }
    } finally {
      setEnviando(false);
    }
  };

  return (
    <div className="login-page">
      <div className="login-topbar">
        <span className="brand">Hubnet</span>
        <button type="button" className="btn btn-secondary btn-sm" onClick={alternarTema}>
          {tema === 'claro' ? 'Tema escuro' : 'Tema claro'}
        </button>
      </div>

      <main className="login-main">
        <section className="card login-card">
          <h1>Entrar no Hubnet</h1>
          <p className="muted">Acesse o painel operacional com seu e-mail e senha.</p>

          {erroGeral && (
            <div className="alert alert-danger" role="alert">
              {erroGeral}
            </div>
          )}

          <form onSubmit={handleSubmit} className="form-stack" noValidate>
            <div className="field">
              <label htmlFor="email">E-mail</label>
              <input
                id="email"
                type="email"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                placeholder="nome@hubnet.local"
                autoComplete="username"
                required
              />
              {errosCampo.email && <span className="field-error">{errosCampo.email}</span>}
            </div>

            <div className="field">
              <label htmlFor="senha">Senha</label>
              <input
                id="senha"
                type="password"
                value={senha}
                onChange={(e) => setSenha(e.target.value)}
                placeholder="Digite sua senha"
                autoComplete="current-password"
                required
              />
              {errosCampo.senha && <span className="field-error">{errosCampo.senha}</span>}
            </div>

            <button type="submit" className="btn btn-primary" disabled={enviando}>
              {enviando ? 'Entrando...' : 'Entrar'}
            </button>
          </form>

          <details className="demo-box">
            <summary>Contas fictícias de demonstração</summary>
            <ul>
              <li>
                <strong>Admin:</strong> admin@hubnet.local / Admin@123
              </li>
              <li>
                <strong>Atendente:</strong> atendente@hubnet.local / Atendente@123
              </li>
              <li>
                <strong>Técnico:</strong> tecnico@hubnet.local / Tecnico@123
              </li>
            </ul>
          </details>
        </section>
      </main>

      <footer className="footer">
        <span>Hubnet — Muniz Codes</span>
      </footer>
    </div>
  );
}
