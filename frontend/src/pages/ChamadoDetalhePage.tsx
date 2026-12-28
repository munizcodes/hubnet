import { useEffect, useState, type FormEvent } from 'react';
import { Link, useParams } from 'react-router-dom';
import { apiRequest, ApiError } from '../api/client';
import type { ChamadoDetalhe, PrioridadeChamado, SituacaoChamado } from '../types/operacao';
import { formatarDataHora } from './ChamadosPage';

export function ChamadoDetalhePage() {
  const { id } = useParams();
  const [detalhe, setDetalhe] = useState<ChamadoDetalhe | null>(null);
  const [carregando, setCarregando] = useState(true);
  const [erro, setErro] = useState('');
  const [sucesso, setSucesso] = useState('');

  const [situacao, setSituacao] = useState<SituacaoChamado>('ABERTO');
  const [prioridade, setPrioridade] = useState<PrioridadeChamado>('MEDIA');
  const [comentario, setComentario] = useState('');
  const [salvando, setSalvando] = useState(false);

  const carregar = async () => {
    if (!id) return;
    setCarregando(true);
    setErro('');
    try {
      const dados = await apiRequest<ChamadoDetalhe>(`/chamados/${id}`);
      setDetalhe(dados);
      setSituacao(dados.chamado.situacao);
      setPrioridade(dados.chamado.prioridade);
    } catch (err) {
      setErro(err instanceof ApiError ? err.mensagem : 'Erro ao carregar detalhes do chamado.');
    } finally {
      setCarregando(false);
    }
  };

  useEffect(() => {
    carregar();
  }, [id]);

  const handleAtualizar = async (event: FormEvent) => {
    event.preventDefault();
    if (!id) return;
    setErro('');
    setSucesso('');
    setSalvando(true);
    try {
      await apiRequest(`/chamados/${id}`, {
        method: 'PATCH',
        body: JSON.stringify({ situacao, prioridade }),
      });
      setSucesso('Chamado atualizado.');
      await carregar();
    } catch (err) {
      setErro(err instanceof ApiError ? err.mensagem : 'Erro ao atualizar chamado.');
    } finally {
      setSalvando(false);
    }
  };

  const handleComentar = async (event: FormEvent) => {
    event.preventDefault();
    if (!id || !comentario.trim()) return;
    setErro('');
    setSucesso('');
    setSalvando(true);
    try {
      await apiRequest(`/chamados/${id}/comentarios`, {
        method: 'POST',
        body: JSON.stringify({ mensagem: comentario }),
      });
      setComentario('');
      setSucesso('Comentário registrado.');
      await carregar();
    } catch (err) {
      setErro(err instanceof ApiError ? err.mensagem : 'Erro ao enviar comentário.');
    } finally {
      setSalvando(false);
    }
  };

  if (carregando) return <p className="muted">Carregando chamado...</p>;
  if (!detalhe) return <div className="alert alert-danger">{erro || 'Chamado não encontrado.'}</div>;

  const { chamado, historico, comentarios } = detalhe;

  return (
    <div className="page-stack">
      <div className="page-header">
        <div>
          <Link to="/chamados" className="muted">Voltar para chamados</Link>
          <h1>Chamado #{chamado.id} — {chamado.titulo}</h1>
          <p className="muted">
            {chamado.clienteNome} • Bairro {chamado.bairro} • Aberto em {formatarDataHora(chamado.criadoEm)}
          </p>
        </div>
        {chamado.atrasado && <span className="badge badge-danger">Prazo atrasado</span>}
      </div>

      {erro && <div className="alert alert-danger" role="alert">{erro}</div>}
      {sucesso && <div className="alert alert-success" role="status">{sucesso}</div>}

      <section className="card">
        <h2>Descrição</h2>
        <p>{chamado.descricao}</p>
        <p className="muted">
          Prazo de atendimento: <strong>{formatarDataHora(chamado.prazoEm)}</strong>
          {chamado.resolvidoEm && <> • Resolvido em <strong>{formatarDataHora(chamado.resolvidoEm)}</strong></>}
        </p>

        <form onSubmit={handleAtualizar} className="form-grid">
          <div className="field">
            <label htmlFor="det-situacao">Situação</label>
            <select
              id="det-situacao"
              value={situacao}
              onChange={(e) => setSituacao(e.target.value as SituacaoChamado)}
            >
              <option value="ABERTO">Aberto</option>
              <option value="EM_ANDAMENTO">Em andamento</option>
              <option value="RESOLVIDO">Resolvido</option>
              <option value="CANCELADO">Cancelado</option>
            </select>
          </div>
          <div className="field">
            <label htmlFor="det-prioridade">Prioridade</label>
            <select
              id="det-prioridade"
              value={prioridade}
              onChange={(e) => setPrioridade(e.target.value as PrioridadeChamado)}
            >
              <option value="BAIXA">Baixa</option>
              <option value="MEDIA">Média</option>
              <option value="ALTA">Alta</option>
              <option value="CRITICA">Crítica</option>
            </select>
          </div>
          <div className="form-actions">
            <button type="submit" className="btn btn-primary" disabled={salvando}>
              Salvar atualização
            </button>
          </div>
        </form>
      </section>

      <div className="grid-two">
        <section className="card">
          <h2>Comentários ({comentarios.length})</h2>
          <div className="timeline">
            {comentarios.length === 0 ? (
              <p className="muted">Nenhum comentário registrado ainda.</p>
            ) : (
              comentarios.map((c) => (
                <div key={c.id} className="timeline-item">
                  <div className="timeline-meta">
                    <strong>{c.usuarioNome}</strong>
                    <span className="muted">{formatarDataHora(c.criadoEm)}</span>
                  </div>
                  <p>{c.mensagem}</p>
                </div>
              ))
            )}
          </div>

          <form onSubmit={handleComentar} className="form-stack">
            <div className="field">
              <label htmlFor="novo-comentario">Novo comentário</label>
              <textarea
                id="novo-comentario"
                rows={2}
                value={comentario}
                onChange={(e) => setComentario(e.target.value)}
                placeholder="Registre um retorno do cliente ou observação interna..."
                required
              />
            </div>
            <button type="submit" className="btn btn-primary btn-sm" disabled={salvando}>
              Adicionar comentário
            </button>
          </form>
        </section>

        <section className="card">
          <h2>Histórico ({historico.length})</h2>
          <div className="timeline">
            {historico.map((h) => (
              <div key={h.id} className="timeline-item">
                <div className="timeline-meta">
                  <strong>{h.usuarioNome}</strong>
                  <span className="muted">{formatarDataHora(h.criadoEm)}</span>
                </div>
                <p>{h.descricao}</p>
              </div>
            ))}
          </div>
        </section>
      </div>
    </div>
  );
}
