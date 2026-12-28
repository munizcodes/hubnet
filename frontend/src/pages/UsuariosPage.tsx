import { useEffect, useState, type FormEvent } from 'react';
import { apiRequest, ApiError } from '../api/client';
import { useAuth } from '../contexts/AuthContext';
import type { PerfilUsuario, Usuario } from '../types/auth';

const NOMES_PERFIL: Record<PerfilUsuario, string> = {
  ADMIN: 'Administrador',
  ATENDENTE: 'Atendente',
  TECNICO: 'Técnico',
};

export function UsuariosPage() {
  const { usuario: usuarioLogado } = useAuth();
  const [usuarios, setUsuarios] = useState<Usuario[]>([]);
  const [carregando, setCarregando] = useState(true);
  const [erro, setErro] = useState('');
  const [sucesso, setSucesso] = useState('');

  const [nome, setNome] = useState('');
  const [email, setEmail] = useState('');
  const [senha, setSenha] = useState('');
  const [perfil, setPerfil] = useState<PerfilUsuario>('ATENDENTE');
  const [errosCampo, setErrosCampo] = useState<Record<string, string>>({});
  const [salvando, setSalvando] = useState(false);

  const carregarUsuarios = async () => {
    setCarregando(true);
    setErro('');
    try {
      const lista = await apiRequest<Usuario[]>('/usuarios');
      setUsuarios(lista);
    } catch (err) {
      setErro(err instanceof ApiError ? err.mensagem : 'Erro ao carregar usuários.');
    } finally {
      setCarregando(false);
    }
  };

  useEffect(() => {
    carregarUsuarios();
  }, []);

  const handleCriar = async (event: FormEvent) => {
    event.preventDefault();
    setErro('');
    setSucesso('');
    setErrosCampo({});
    setSalvando(true);

    try {
      await apiRequest<Usuario>('/usuarios', {
        method: 'POST',
        body: JSON.stringify({ nome, email, senha, perfil }),
      });
      setNome('');
      setEmail('');
      setSenha('');
      setPerfil('ATENDENTE');
      setSucesso('Usuário cadastrado com sucesso.');
      await carregarUsuarios();
    } catch (err) {
      if (err instanceof ApiError) {
        setErro(err.mensagem);
        setErrosCampo(err.erros);
      } else {
        setErro('Erro ao cadastrar usuário.');
      }
    } finally {
      setSalvando(false);
    }
  };

  const handleAlternarStatus = async (item: Usuario) => {
    setErro('');
    setSucesso('');
    try {
      await apiRequest<Usuario>(`/usuarios/${item.id}/status`, {
        method: 'PATCH',
        body: JSON.stringify({ ativo: !item.ativo }),
      });
      setSucesso(`Usuário ${item.ativo ? 'desativado' : 'ativado'} com sucesso.`);
      await carregarUsuarios();
    } catch (err) {
      setErro(err instanceof ApiError ? err.mensagem : 'Erro ao atualizar status.');
    }
  };

  return (
    <div className="page-stack">
      <div className="page-header">
        <div>
          <h1>Usuários</h1>
          <p className="muted">Gerencie os acessos e perfis da equipe do provedor.</p>
        </div>
      </div>

      {erro && (
        <div className="alert alert-danger" role="alert">
          {erro}
        </div>
      )}
      {sucesso && (
        <div className="alert alert-success" role="status">
          {sucesso}
        </div>
      )}

      <section className="card">
        <h2>Novo usuário</h2>
        <form onSubmit={handleCriar} className="form-grid" noValidate>
          <div className="field">
            <label htmlFor="u-nome">Nome</label>
            <input
              id="u-nome"
              value={nome}
              onChange={(e) => setNome(e.target.value)}
              placeholder="Nome completo fictício"
              required
            />
            {errosCampo.nome && <span className="field-error">{errosCampo.nome}</span>}
          </div>

          <div className="field">
            <label htmlFor="u-email">E-mail</label>
            <input
              id="u-email"
              type="email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              placeholder="usuario@hubnet.local"
              required
            />
            {errosCampo.email && <span className="field-error">{errosCampo.email}</span>}
          </div>

          <div className="field">
            <label htmlFor="u-senha">Senha</label>
            <input
              id="u-senha"
              type="password"
              value={senha}
              onChange={(e) => setSenha(e.target.value)}
              placeholder="Mínimo 6 caracteres"
              required
            />
            {errosCampo.senha && <span className="field-error">{errosCampo.senha}</span>}
          </div>

          <div className="field">
            <label htmlFor="u-perfil">Perfil</label>
            <select
              id="u-perfil"
              value={perfil}
              onChange={(e) => setPerfil(e.target.value as PerfilUsuario)}
            >
              <option value="ADMIN">Administrador</option>
              <option value="ATENDENTE">Atendente</option>
              <option value="TECNICO">Técnico</option>
            </select>
          </div>

          <div className="form-actions">
            <button type="submit" className="btn btn-primary" disabled={salvando}>
              {salvando ? 'Salvando...' : 'Cadastrar usuário'}
            </button>
          </div>
        </form>
      </section>

      <section className="card">
        <h2>Equipe cadastrada</h2>
        {carregando ? (
          <p className="muted">Carregando usuários...</p>
        ) : (
          <div className="table-wrap">
            <table className="table">
              <thead>
                <tr>
                  <th>Nome</th>
                  <th>E-mail</th>
                  <th>Perfil</th>
                  <th>Situação</th>
                  <th>Ação</th>
                </tr>
              </thead>
              <tbody>
                {usuarios.map((item) => (
                  <tr key={item.id}>
                    <td>{item.nome}</td>
                    <td>{item.email}</td>
                    <td>
                      <span className="badge badge-neutral">{NOMES_PERFIL[item.perfil]}</span>
                    </td>
                    <td>
                      <span className={`badge ${item.ativo ? 'badge-success' : 'badge-danger'}`}>
                        {item.ativo ? 'Ativo' : 'Inativo'}
                      </span>
                    </td>
                    <td>
                      <button
                        type="button"
                        className="btn btn-secondary btn-sm"
                        disabled={item.id === usuarioLogado?.id}
                        onClick={() => handleAlternarStatus(item)}
                      >
                        {item.ativo ? 'Desativar' : 'Ativar'}
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>
    </div>
  );
}
