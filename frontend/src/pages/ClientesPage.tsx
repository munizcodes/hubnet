import { useEffect, useState, type FormEvent } from 'react';
import { apiRequest, ApiError } from '../api/client';
import type { Cliente, Plano, SituacaoConexao } from '../types/operacao';

const LABEL_CONEXAO: Record<SituacaoConexao, string> = {
  ATIVA: 'Ativa',
  OFFLINE: 'Sem sinal',
  SUSPENSA: 'Suspensa',
};

const CLASSE_CONEXAO: Record<SituacaoConexao, string> = {
  ATIVA: 'badge-success',
  OFFLINE: 'badge-danger',
  SUSPENSA: 'badge-warning',
};

export function ClientesPage() {
  const [clientes, setClientes] = useState<Cliente[]>([]);
  const [planos, setPlanos] = useState<Plano[]>([]);
  const [carregando, setCarregando] = useState(true);
  const [erro, setErro] = useState('');
  const [sucesso, setSucesso] = useState('');
  const [errosCampo, setErrosCampo] = useState<Record<string, string>>({});

  const [busca, setBusca] = useState('');
  const [filtroSituacao, setFiltroSituacao] = useState('');

  const [editandoId, setEditandoId] = useState<number | null>(null);
  const [nome, setNome] = useState('');
  const [documento, setDocumento] = useState('');
  const [telefone, setTelefone] = useState('');
  const [endereco, setEndereco] = useState('');
  const [bairro, setBairro] = useState('');
  const [planoId, setPlanoId] = useState<number>(1);
  const [situacaoConexao, setSituacaoConexao] = useState<SituacaoConexao>('ATIVA');
  const [salvando, setSalvando] = useState(false);

  const carregar = async (termoBusca = busca, situacao = filtroSituacao) => {
    setCarregando(true);
    setErro('');
    try {
      const params = new URLSearchParams();
      if (termoBusca.trim()) params.set('busca', termoBusca.trim());
      if (situacao) params.set('situacao', situacao);
      const query = params.toString() ? `?${params.toString()}` : '';

      const [listaClientes, listaPlanos] = await Promise.all([
        apiRequest<Cliente[]>(`/clientes${query}`),
        apiRequest<Plano[]>('/planos'),
      ]);
      setClientes(listaClientes);
      setPlanos(listaPlanos);
      if (listaPlanos.length > 0 && !editandoId) {
        setPlanoId((atual) => (listaPlanos.some((p) => p.id === atual) ? atual : listaPlanos[0].id));
      }
    } catch (err) {
      setErro(err instanceof ApiError ? err.mensagem : 'Erro ao carregar clientes.');
    } finally {
      setCarregando(false);
    }
  };

  useEffect(() => {
    carregar();
  }, []);

  const limparFormulario = () => {
    setEditandoId(null);
    setNome('');
    setDocumento('');
    setTelefone('');
    setEndereco('');
    setBairro('');
    setPlanoId(planos[0]?.id ?? 1);
    setSituacaoConexao('ATIVA');
    setErrosCampo({});
  };

  const iniciarEdicao = (cliente: Cliente) => {
    setEditandoId(cliente.id);
    setNome(cliente.nome);
    setDocumento(cliente.documento);
    setTelefone(cliente.telefone);
    setEndereco(cliente.endereco);
    setBairro(cliente.bairro);
    setPlanoId(cliente.planoId);
    setSituacaoConexao(cliente.situacaoConexao);
    setErrosCampo({});
    setSucesso('');
    setErro('');
  };

  const handleSubmit = async (event: FormEvent) => {
    event.preventDefault();
    setErro('');
    setSucesso('');
    setErrosCampo({});
    setSalvando(true);

    try {
      const payload = {
        nome,
        documento,
        telefone,
        endereco,
        bairro,
        planoId: Number(planoId),
        situacaoConexao,
      };

      if (editandoId) {
        await apiRequest<Cliente>(`/clientes/${editandoId}`, {
          method: 'PUT',
          body: JSON.stringify(payload),
        });
        setSucesso('Cliente atualizado com sucesso.');
      } else {
        await apiRequest<Cliente>('/clientes', {
          method: 'POST',
          body: JSON.stringify(payload),
        });
        setSucesso('Cliente cadastrado com sucesso.');
      }
      limparFormulario();
      await carregar();
    } catch (err) {
      if (err instanceof ApiError) {
        setErro(err.mensagem);
        setErrosCampo(err.erros);
      } else {
        setErro('Erro ao salvar cliente.');
      }
    } finally {
      setSalvando(false);
    }
  };

  return (
    <div className="page-stack">
      <div className="page-header">
        <div>
          <h1>Clientes</h1>
          <p className="muted">Cadastre e acompanhe o plano, bairro e situação da conexão de cada assinante.</p>
        </div>
      </div>

      {erro && <div className="alert alert-danger" role="alert">{erro}</div>}
      {sucesso && <div className="alert alert-success" role="status">{sucesso}</div>}

      <section className="card">
        <h2>{editandoId ? 'Editar cliente' : 'Novo cliente'}</h2>
        <form onSubmit={handleSubmit} className="form-grid" noValidate>
          <div className="field">
            <label htmlFor="c-nome">Nome completo</label>
            <input id="c-nome" value={nome} onChange={(e) => setNome(e.target.value)} placeholder="Nome fictício" required />
            {errosCampo.nome && <span className="field-error">{errosCampo.nome}</span>}
          </div>

          <div className="field">
            <label htmlFor="c-doc">Documento / Código</label>
            <input id="c-doc" value={documento} onChange={(e) => setDocumento(e.target.value)} placeholder="CLI-1001" required />
            {errosCampo.documento && <span className="field-error">{errosCampo.documento}</span>}
          </div>

          <div className="field">
            <label htmlFor="c-tel">Telefone</label>
            <input id="c-tel" value={telefone} onChange={(e) => setTelefone(e.target.value)} placeholder="(11) 90000-0000" required />
            {errosCampo.telefone && <span className="field-error">{errosCampo.telefone}</span>}
          </div>

          <div className="field">
            <label htmlFor="c-end">Endereço</label>
            <input id="c-end" value={endereco} onChange={(e) => setEndereco(e.target.value)} placeholder="Rua exemplo, 100" required />
            {errosCampo.endereco && <span className="field-error">{errosCampo.endereco}</span>}
          </div>

          <div className="field">
            <label htmlFor="c-bairro">Bairro</label>
            <input id="c-bairro" value={bairro} onChange={(e) => setBairro(e.target.value)} placeholder="Centro" required />
            {errosCampo.bairro && <span className="field-error">{errosCampo.bairro}</span>}
          </div>

          <div className="field">
            <label htmlFor="c-plano">Plano</label>
            <select id="c-plano" value={planoId} onChange={(e) => setPlanoId(Number(e.target.value))}>
              {planos.map((plano) => (
                <option key={plano.id} value={plano.id}>
                  {plano.nome} ({plano.velocidadeMbps} Mbps)
                </option>
              ))}
            </select>
          </div>

          <div className="field">
            <label htmlFor="c-situacao">Situação da conexão</label>
            <select
              id="c-situacao"
              value={situacaoConexao}
              onChange={(e) => setSituacaoConexao(e.target.value as SituacaoConexao)}
            >
              <option value="ATIVA">Ativa</option>
              <option value="OFFLINE">Sem sinal</option>
              <option value="SUSPENSA">Suspensa</option>
            </select>
          </div>

          <div className="form-actions">
            <button type="submit" className="btn btn-primary" disabled={salvando}>
              {salvando ? 'Salvando...' : editandoId ? 'Salvar alterações' : 'Cadastrar cliente'}
            </button>
            {editandoId && (
              <button type="button" className="btn btn-secondary" onClick={limparFormulario}>
                Cancelar edição
              </button>
            )}
          </div>
        </form>
      </section>

      <section className="card">
        <div className="page-header">
          <h2>Base de clientes ({clientes.length})</h2>
          <div className="topbar-right">
            <input
              aria-label="Buscar cliente"
              className="filter-input"
              placeholder="Buscar por nome, código ou rua..."
              value={busca}
              onChange={(e) => setBusca(e.target.value)}
            />
            <select
              aria-label="Filtrar por situação"
              className="filter-input"
              value={filtroSituacao}
              onChange={(e) => {
                setFiltroSituacao(e.target.value);
                carregar(busca, e.target.value);
              }}
            >
              <option value="">Todas as conexões</option>
              <option value="ATIVA">Ativa</option>
              <option value="OFFLINE">Sem sinal</option>
              <option value="SUSPENSA">Suspensa</option>
            </select>
            <button type="button" className="btn btn-secondary btn-sm" onClick={() => carregar(busca, filtroSituacao)}>
              Filtrar
            </button>
          </div>
        </div>

        {carregando ? (
          <p className="muted">Carregando clientes...</p>
        ) : clientes.length === 0 ? (
          <p className="muted">Nenhum cliente encontrado com os filtros informados.</p>
        ) : (
          <div className="table-wrap">
            <table className="table">
              <thead>
                <tr>
                  <th>Cliente</th>
                  <th>Bairro / Endereço</th>
                  <th>Plano</th>
                  <th>Conexão</th>
                  <th>Ação</th>
                </tr>
              </thead>
              <tbody>
                {clientes.map((c) => (
                  <tr key={c.id}>
                    <td>
                      <strong>{c.nome}</strong>
                      <div className="muted">{c.documento} • {c.telefone}</div>
                    </td>
                    <td>
                      <strong>{c.bairro}</strong>
                      <div className="muted">{c.endereco}</div>
                    </td>
                    <td>{c.planoNome}</td>
                    <td>
                      <span className={`badge ${CLASSE_CONEXAO[c.situacaoConexao]}`}>
                        {LABEL_CONEXAO[c.situacaoConexao]}
                      </span>
                    </td>
                    <td>
                      <button type="button" className="btn btn-secondary btn-sm" onClick={() => iniciarEdicao(c)}>
                        Editar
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
