import { useEffect, useState, type FormEvent } from 'react';
import { Link } from 'react-router-dom';
import { apiRequest, ApiError, baixarArquivoCsv } from '../api/client';
import type { ChamadoResumo, Cliente, PrioridadeChamado, SituacaoChamado } from '../types/operacao';

const LABEL_SITUACAO: Record<SituacaoChamado, string> = {
  ABERTO: 'Aberto',
  EM_ANDAMENTO: 'Em andamento',
  RESOLVIDO: 'Resolvido',
  CANCELADO: 'Cancelado',
};

const LABEL_PRIORIDADE: Record<PrioridadeChamado, string> = {
  BAIXA: 'Baixa',
  MEDIA: 'Média',
  ALTA: 'Alta',
  CRITICA: 'Crítica',
};

export function formatarDataHora(iso: string): string {
  return new Date(iso).toLocaleString('pt-BR', {
    day: '2-digit',
    month: '2-digit',
    year: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
  });
}

export function ChamadosPage() {
  const [chamados, setChamados] = useState<ChamadoResumo[]>([]);
  const [clientes, setClientes] = useState<Cliente[]>([]);
  const [carregando, setCarregando] = useState(true);
  const [erro, setErro] = useState('');
  const [sucesso, setSucesso] = useState('');
  const [errosCampo, setErrosCampo] = useState<Record<string, string>>({});

  const [filtroSituacao, setFiltroSituacao] = useState('');
  const [somenteAtrasados, setSomenteAtrasados] = useState(false);

  const [titulo, setTitulo] = useState('');
  const [descricao, setDescricao] = useState('');
  const [clienteId, setClienteId] = useState('');
  const [prioridade, setPrioridade] = useState<PrioridadeChamado>('MEDIA');
  const [prazoEm, setPrazoEm] = useState('');
  const [salvando, setSalvando] = useState(false);

  const carregar = async (situacao = filtroSituacao, atrasados = somenteAtrasados) => {
    setCarregando(true);
    setErro('');
    try {
      const params = new URLSearchParams();
      if (situacao) params.set('situacao', situacao);
      if (atrasados) params.set('somenteAtrasados', 'true');
      const query = params.toString() ? `?${params.toString()}` : '';

      const [listaChamados, listaClientes] = await Promise.all([
        apiRequest<ChamadoResumo[]>(`/chamados${query}`),
        apiRequest<Cliente[]>('/clientes'),
      ]);
      setChamados(listaChamados);
      setClientes(listaClientes);
    } catch (err) {
      setErro(err instanceof ApiError ? err.mensagem : 'Erro ao carregar chamados.');
    } finally {
      setCarregando(false);
    }
  };

  useEffect(() => {
    carregar();
  }, []);

  const handleCriar = async (event: FormEvent) => {
    event.preventDefault();
    setErro('');
    setSucesso('');
    setErrosCampo({});
    setSalvando(true);

    try {
      await apiRequest<ChamadoResumo>('/chamados', {
        method: 'POST',
        body: JSON.stringify({
          titulo,
          descricao,
          clienteId: clienteId ? Number(clienteId) : null,
          prioridade,
          prazoEm: prazoEm ? `${prazoEm}:00` : null,
        }),
      });
      setTitulo('');
      setDescricao('');
      setClienteId('');
      setPrioridade('MEDIA');
      setPrazoEm('');
      setSucesso('Chamado aberto com sucesso.');
      await carregar();
    } catch (err) {
      if (err instanceof ApiError) {
        setErro(err.mensagem);
        setErrosCampo(err.erros);
      } else {
        setErro('Erro ao abrir chamado.');
      }
    } finally {
      setSalvando(false);
    }
  };

  return (
    <div className="page-stack">
      <div className="page-header">
        <div>
          <h1>Chamados</h1>
          <p className="muted">Acompanhe prazos, prioridades e histórico de atendimento. Chamados atrasados ficam em destaque.</p>
        </div>
        <button
          type="button"
          className="btn btn-secondary btn-sm"
          onClick={() => {
            const params = new URLSearchParams();
            if (filtroSituacao) params.set('situacao', filtroSituacao);
            const query = params.toString() ? `?${params.toString()}` : '';
            baixarArquivoCsv(`/relatorios/chamados.csv${query}`, 'relatorio-chamados-hubnet.csv');
          }}
        >
          Exportar CSV
        </button>
      </div>

      {erro && <div className="alert alert-danger" role="alert">{erro}</div>}
      {sucesso && <div className="alert alert-success" role="status">{sucesso}</div>}

      <section className="card">
        <h2>Abrir chamado</h2>
        <form onSubmit={handleCriar} className="form-grid" noValidate>
          <div className="field">
            <label htmlFor="ch-cliente">Cliente</label>
            <select id="ch-cliente" value={clienteId} onChange={(e) => setClienteId(e.target.value)} required>
              <option value="">Selecione um cliente</option>
              {clientes.map((c) => (
                <option key={c.id} value={c.id}>
                  {c.nome} — {c.bairro}
                </option>
              ))}
            </select>
          </div>

          <div className="field">
            <label htmlFor="ch-titulo">Título</label>
            <input
              id="ch-titulo"
              value={titulo}
              onChange={(e) => setTitulo(e.target.value)}
              placeholder="Ex.: Sem sinal óptico"
              required
            />
            {errosCampo.titulo && <span className="field-error">{errosCampo.titulo}</span>}
          </div>

          <div className="field">
            <label htmlFor="ch-prioridade">Prioridade</label>
            <select
              id="ch-prioridade"
              value={prioridade}
              onChange={(e) => setPrioridade(e.target.value as PrioridadeChamado)}
            >
              <option value="BAIXA">Baixa (prazo 48h)</option>
              <option value="MEDIA">Média (prazo 24h)</option>
              <option value="ALTA">Alta (prazo 6h)</option>
              <option value="CRITICA">Crítica (prazo 2h)</option>
            </select>
          </div>

          <div className="field">
            <label htmlFor="ch-prazo">Prazo personalizado (opcional)</label>
            <input
              id="ch-prazo"
              type="datetime-local"
              value={prazoEm}
              onChange={(e) => setPrazoEm(e.target.value)}
            />
          </div>

          <div className="field" style={{ gridColumn: '1 / -1' }}>
            <label htmlFor="ch-desc">Descrição</label>
            <textarea
              id="ch-desc"
              rows={2}
              value={descricao}
              onChange={(e) => setDescricao(e.target.value)}
              placeholder="Descreva o problema relatado pelo cliente..."
              required
            />
            {errosCampo.descricao && <span className="field-error">{errosCampo.descricao}</span>}
          </div>

          <div className="form-actions">
            <button type="submit" className="btn btn-primary" disabled={salvando}>
              {salvando ? 'Abrindo...' : 'Abrir chamado'}
            </button>
          </div>
        </form>
      </section>

      <section className="card">
        <div className="page-header">
          <h2>Lista de chamados ({chamados.length})</h2>
          <div className="topbar-right">
            <select
              aria-label="Filtrar por situação"
              className="filter-input"
              value={filtroSituacao}
              onChange={(e) => {
                setFiltroSituacao(e.target.value);
                carregar(e.target.value, somenteAtrasados);
              }}
            >
              <option value="">Todas as situações</option>
              <option value="ABERTO">Aberto</option>
              <option value="EM_ANDAMENTO">Em andamento</option>
              <option value="RESOLVIDO">Resolvido</option>
              <option value="CANCELADO">Cancelado</option>
            </select>
            <label className="checkbox-inline">
              <input
                type="checkbox"
                checked={somenteAtrasados}
                onChange={(e) => {
                  setSomenteAtrasados(e.target.checked);
                  carregar(filtroSituacao, e.target.checked);
                }}
              />
              Somente atrasados
            </label>
          </div>
        </div>

        {carregando ? (
          <p className="muted">Carregando chamados...</p>
        ) : chamados.length === 0 ? (
          <p className="muted">Nenhum chamado encontrado.</p>
        ) : (
          <div className="table-wrap">
            <table className="table">
              <thead>
                <tr>
                  <th>#</th>
                  <th>Chamado</th>
                  <th>Cliente / Bairro</th>
                  <th>Prioridade</th>
                  <th>Prazo</th>
                  <th>Situação</th>
                  <th>Ação</th>
                </tr>
              </thead>
              <tbody>
                {chamados.map((ch) => (
                  <tr key={ch.id} className={ch.atrasado ? 'row-atrasado' : undefined}>
                    <td>#{ch.id}</td>
                    <td>
                      <strong>{ch.titulo}</strong>
                      {ch.tipo === 'QUEDA_GERAL' && (
                        <div><span className="badge badge-danger">Queda geral</span></div>
                      )}
                    </td>
                    <td>
                      <div>{ch.clienteNome}</div>
                      <div className="muted">{ch.bairro}</div>
                    </td>
                    <td>
                      <span className={`badge ${ch.prioridade === 'CRITICA' || ch.prioridade === 'ALTA' ? 'badge-danger' : 'badge-neutral'}`}>
                        {LABEL_PRIORIDADE[ch.prioridade]}
                      </span>
                    </td>
                    <td>
                      <div>{formatarDataHora(ch.prazoEm)}</div>
                      {ch.atrasado && <span className="badge badge-danger">Atrasado</span>}
                    </td>
                    <td>
                      <span className={`badge ${ch.situacao === 'RESOLVIDO' ? 'badge-success' : 'badge-primary'}`}>
                        {LABEL_SITUACAO[ch.situacao]}
                      </span>
                    </td>
                    <td>
                      <Link to={`/chamados/${ch.id}`} className="btn btn-secondary btn-sm">
                        Ver detalhes
                      </Link>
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
