import { useEffect, useState } from 'react';
import { apiRequest, ApiError } from '../api/client';
import type { SituacaoVisita, Visita } from '../types/operacao';
import { formatarDataHora } from './ChamadosPage';

const LABEL_VISITA: Record<SituacaoVisita, string> = {
  AGENDADA: 'Agendada',
  EM_ATENDIMENTO: 'Em atendimento',
  CONCLUIDA: 'Concluída',
  CANCELADA: 'Cancelada',
};

export function TecnicoVisitasPage() {
  const [visitas, setVisitas] = useState<Visita[]>([]);
  const [solucoes, setSolucoes] = useState<Record<number, string>>({});
  const [carregando, setCarregando] = useState(true);
  const [processandoId, setProcessandoId] = useState<number | null>(null);
  const [erro, setErro] = useState('');
  const [sucesso, setSucesso] = useState('');

  const carregar = async () => {
    setCarregando(true);
    setErro('');
    try {
      const lista = await apiRequest<Visita[]>('/visitas/minhas');
      setVisitas(lista);
    } catch (err) {
      setErro(err instanceof ApiError ? err.mensagem : 'Erro ao carregar suas visitas.');
    } finally {
      setCarregando(false);
    }
  };

  useEffect(() => {
    carregar();
  }, []);

  const iniciarVisita = async (id: number) => {
    setErro('');
    setSucesso('');
    setProcessandoId(id);
    try {
      await apiRequest(`/visitas/${id}/iniciar`, { method: 'PATCH' });
      setSucesso('Atendimento iniciado.');
      await carregar();
    } catch (err) {
      setErro(err instanceof ApiError ? err.mensagem : 'Erro ao iniciar visita.');
    } finally {
      setProcessandoId(null);
    }
  };

  const concluirVisita = async (id: number) => {
    const texto = (solucoes[id] || '').trim();
    if (!texto) {
      setErro('Anote o que foi feito antes de concluir a visita.');
      return;
    }

    setErro('');
    setSucesso('');
    setProcessandoId(id);
    try {
      await apiRequest(`/visitas/${id}/concluir`, {
        method: 'PATCH',
        body: JSON.stringify({ solucao: texto }),
      });
      setSucesso('Visita concluída e chamado atualizado.');
      await carregar();
    } catch (err) {
      setErro(err instanceof ApiError ? err.mensagem : 'Erro ao concluir visita.');
    } finally {
      setProcessandoId(null);
    }
  };

  return (
    <div className="page-stack mobile-container">
      <div className="page-header">
        <div>
          <h1>Minhas visitas</h1>
          <p className="muted">Acompanhe seus atendimentos em campo e registre a solução diretamente pelo celular.</p>
        </div>
        <button type="button" className="btn btn-secondary btn-sm" onClick={carregar}>
          Atualizar
        </button>
      </div>

      {erro && <div className="alert alert-danger" role="alert">{erro}</div>}
      {sucesso && <div className="alert alert-success" role="status">{sucesso}</div>}

      {carregando ? (
        <p className="muted">Carregando suas visitas...</p>
      ) : visitas.length === 0 ? (
        <div className="card">
          <p className="muted">Nenhuma visita agendada para você no momento.</p>
        </div>
      ) : (
        <div className="page-stack">
          {visitas.map((v) => (
            <article key={v.id} className="card visita-card">
              <div className="page-header">
                <div>
                  <strong>{formatarDataHora(v.inicioPrevisto)}</strong>
                  <h2>#{v.chamadoId} — {v.chamadoTitulo}</h2>
                </div>
                <span
                  className={`badge ${
                    v.situacao === 'CONCLUIDA'
                      ? 'badge-success'
                      : v.situacao === 'EM_ATENDIMENTO'
                        ? 'badge-warning'
                        : 'badge-primary'
                  }`}
                >
                  {LABEL_VISITA[v.situacao]}
                </span>
              </div>

              <div className="visita-info">
                <div><strong>Cliente:</strong> {v.clienteNome}</div>
                <div><strong>Endereço:</strong> {v.clienteEndereco} — {v.bairro}</div>
                <div><strong>Telefone:</strong> {v.clienteTelefone}</div>
                <div><strong>Relato:</strong> {v.chamadoDescricao}</div>
              </div>

              {v.situacao === 'AGENDADA' && (
                <button
                  type="button"
                  className="btn btn-primary btn-block"
                  disabled={processandoId === v.id}
                  onClick={() => iniciarVisita(v.id)}
                >
                  {processandoId === v.id ? 'Iniciando...' : 'Iniciar visita'}
                </button>
              )}

              {v.situacao === 'EM_ATENDIMENTO' && (
                <div className="form-stack">
                  <div className="field">
                    <label htmlFor={`solucao-${v.id}`}>O que foi feito na visita</label>
                    <textarea
                      id={`solucao-${v.id}`}
                      rows={3}
                      value={solucoes[v.id] || ''}
                      onChange={(e) => setSolucoes((prev) => ({ ...prev, [v.id]: e.target.value }))}
                      placeholder="Ex.: Troca do conector óptico e teste de velocidade concluído."
                    />
                  </div>
                  <button
                    type="button"
                    className="btn btn-primary btn-block"
                    disabled={processandoId === v.id}
                    onClick={() => concluirVisita(v.id)}
                  >
                    {processandoId === v.id ? 'Concluindo...' : 'Concluir visita'}
                  </button>
                </div>
              )}

              {v.situacao === 'CONCLUIDA' && v.solucao && (
                <div className="alert alert-success">
                  <strong>Solução registrada:</strong> {v.solucao}
                </div>
              )}
            </article>
          ))}
        </div>
      )}
    </div>
  );
}
