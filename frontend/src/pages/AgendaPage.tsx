import { useEffect, useState, type FormEvent } from 'react';
import { apiRequest, ApiError } from '../api/client';
import type { Usuario } from '../types/auth';
import type { ChamadoResumo, SituacaoVisita, Visita } from '../types/operacao';
import { formatarDataHora } from './ChamadosPage';

const LABEL_VISITA: Record<SituacaoVisita, string> = {
  AGENDADA: 'Agendada',
  EM_ATENDIMENTO: 'Em atendimento',
  CONCLUIDA: 'Concluída',
  CANCELADA: 'Cancelada',
};

export function AgendaPage() {
  const [visitas, setVisitas] = useState<Visita[]>([]);
  const [chamados, setChamados] = useState<ChamadoResumo[]>([]);
  const [tecnicos, setTecnicos] = useState<Usuario[]>([]);
  const [carregando, setCarregando] = useState(true);
  const [erro, setErro] = useState('');
  const [sucesso, setSucesso] = useState('');

  const [filtroData, setFiltroData] = useState('');
  const [filtroTecnicoId, setFiltroTecnicoId] = useState('');

  const [chamadoId, setChamadoId] = useState('');
  const [tecnicoId, setTecnicoId] = useState('');
  const [inicioPrevisto, setInicioPrevisto] = useState('');
  const [fimPrevisto, setFimPrevisto] = useState('');
  const [salvando, setSalvando] = useState(false);

  const carregar = async (data = filtroData, tecId = filtroTecnicoId) => {
    setCarregando(true);
    setErro('');
    try {
      const params = new URLSearchParams();
      if (data) params.set('data', data);
      if (tecId) params.set('tecnicoId', tecId);
      const query = params.toString() ? `?${params.toString()}` : '';

      const [listaVisitas, listaChamados, listaTecnicos] = await Promise.all([
        apiRequest<Visita[]>(`/visitas${query}`),
        apiRequest<ChamadoResumo[]>('/chamados'),
        apiRequest<Usuario[]>('/visitas/tecnicos'),
      ]);
      setVisitas(listaVisitas);
      setChamados(listaChamados.filter((c) => c.situacao !== 'RESOLVIDO' && c.situacao !== 'CANCELADO'));
      setTecnicos(listaTecnicos);
    } catch (err) {
      setErro(err instanceof ApiError ? err.mensagem : 'Erro ao carregar agenda de visitas.');
    } finally {
      setCarregando(false);
    }
  };

  useEffect(() => {
    carregar();
  }, []);

  const handleAgendar = async (event: FormEvent) => {
    event.preventDefault();
    setErro('');
    setSucesso('');
    setSalvando(true);

    try {
      await apiRequest<Visita>('/visitas', {
        method: 'POST',
        body: JSON.stringify({
          chamadoId: Number(chamadoId),
          tecnicoId: Number(tecnicoId),
          inicioPrevisto: inicioPrevisto ? `${inicioPrevisto}:00` : null,
          fimPrevisto: fimPrevisto ? `${fimPrevisto}:00` : null,
        }),
      });
      setChamadoId('');
      setInicioPrevisto('');
      setFimPrevisto('');
      setSucesso('Visita agendada com sucesso.');
      await carregar();
    } catch (err) {
      setErro(err instanceof ApiError ? err.mensagem : 'Erro ao agendar visita.');
    } finally {
      setSalvando(false);
    }
  };

  const handleCancelar = async (id: number) => {
    setErro('');
    setSucesso('');
    try {
      await apiRequest(`/visitas/${id}/cancelar`, { method: 'PATCH' });
      setSucesso('Visita cancelada.');
      await carregar();
    } catch (err) {
      setErro(err instanceof ApiError ? err.mensagem : 'Erro ao cancelar visita.');
    }
  };

  return (
    <div className="page-stack">
      <div className="page-header">
        <div>
          <h1>Agenda de visitas</h1>
          <p className="muted">Agende atendimentos em campo. O sistema impede conflito de horário para o mesmo técnico.</p>
        </div>
      </div>

      {erro && <div className="alert alert-danger" role="alert">{erro}</div>}
      {sucesso && <div className="alert alert-success" role="status">{sucesso}</div>}

      <section className="card">
        <h2>Agendar nova visita</h2>
        <form onSubmit={handleAgendar} className="form-grid">
          <div className="field">
            <label htmlFor="ag-chamado">Chamado em aberto</label>
            <select id="ag-chamado" value={chamadoId} onChange={(e) => setChamadoId(e.target.value)} required>
              <option value="">Selecione o chamado</option>
              {chamados.map((c) => (
                <option key={c.id} value={c.id}>
                  #{c.id} — {c.titulo} ({c.bairro})
                </option>
              ))}
            </select>
          </div>

          <div className="field">
            <label htmlFor="ag-tecnico">Técnico</label>
            <select id="ag-tecnico" value={tecnicoId} onChange={(e) => setTecnicoId(e.target.value)} required>
              <option value="">Selecione o técnico</option>
              {tecnicos.map((t) => (
                <option key={t.id} value={t.id}>
                  {t.nome}
                </option>
              ))}
            </select>
          </div>

          <div className="field">
            <label htmlFor="ag-inicio">Início previsto</label>
            <input
              id="ag-inicio"
              type="datetime-local"
              value={inicioPrevisto}
              onChange={(e) => setInicioPrevisto(e.target.value)}
              required
            />
          </div>

          <div className="field">
            <label htmlFor="ag-fim">Término previsto (opcional, padrão +1h)</label>
            <input
              id="ag-fim"
              type="datetime-local"
              value={fimPrevisto}
              onChange={(e) => setFimPrevisto(e.target.value)}
            />
          </div>

          <div className="form-actions">
            <button type="submit" className="btn btn-primary" disabled={salvando}>
              {salvando ? 'Agendando...' : 'Agendar visita'}
            </button>
          </div>
        </form>
      </section>

      <section className="card">
        <div className="page-header">
          <h2>Visitas agendadas ({visitas.length})</h2>
          <div className="topbar-right">
            <input
              aria-label="Filtrar por data"
              type="date"
              className="filter-input"
              value={filtroData}
              onChange={(e) => {
                setFiltroData(e.target.value);
                carregar(e.target.value, filtroTecnicoId);
              }}
            />
            <select
              aria-label="Filtrar por técnico"
              className="filter-input"
              value={filtroTecnicoId}
              onChange={(e) => {
                setFiltroTecnicoId(e.target.value);
                carregar(filtroData, e.target.value);
              }}
            >
              <option value="">Todos os técnicos</option>
              {tecnicos.map((t) => (
                <option key={t.id} value={t.id}>
                  {t.nome}
                </option>
              ))}
            </select>
          </div>
        </div>

        {carregando ? (
          <p className="muted">Carregando agenda...</p>
        ) : visitas.length === 0 ? (
          <p className="muted">Nenhuma visita encontrada.</p>
        ) : (
          <div className="table-wrap">
            <table className="table">
              <thead>
                <tr>
                  <th>Horário</th>
                  <th>Técnico</th>
                  <th>Chamado / Cliente</th>
                  <th>Situação</th>
                  <th>Ação</th>
                </tr>
              </thead>
              <tbody>
                {visitas.map((v) => (
                  <tr key={v.id}>
                    <td>
                      <strong>{formatarDataHora(v.inicioPrevisto)}</strong>
                      <div className="muted">até {formatarDataHora(v.fimPrevisto)}</div>
                    </td>
                    <td>{v.tecnicoNome}</td>
                    <td>
                      <strong>#{v.chamadoId} — {v.chamadoTitulo}</strong>
                      <div className="muted">{v.clienteNome} • {v.bairro}</div>
                    </td>
                    <td>
                      <span
                        className={`badge ${
                          v.situacao === 'CONCLUIDA'
                            ? 'badge-success'
                            : v.situacao === 'CANCELADA'
                              ? 'badge-danger'
                              : 'badge-primary'
                        }`}
                      >
                        {LABEL_VISITA[v.situacao]}
                      </span>
                    </td>
                    <td>
                      {v.situacao === 'AGENDADA' && (
                        <button
                          type="button"
                          className="btn btn-secondary btn-sm"
                          onClick={() => handleCancelar(v.id)}
                        >
                          Cancelar
                        </button>
                      )}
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
