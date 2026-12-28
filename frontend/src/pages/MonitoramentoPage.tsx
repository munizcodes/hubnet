import { useEffect, useState, type FormEvent } from 'react';
import { Link } from 'react-router-dom';
import { apiRequest, ApiError } from '../api/client';
import type { AlertaQueda } from '../types/operacao';
import { formatarDataHora } from './ChamadosPage';

export function MonitoramentoPage() {
  const [alertas, setAlertas] = useState<AlertaQueda[]>([]);
  const [carregando, setCarregando] = useState(true);
  const [erro, setErro] = useState('');
  const [sucesso, setSucesso] = useState('');

  const [bairro, setBairro] = useState('Jardim Aurora');
  const [quantidade, setQuantidade] = useState(3);
  const [simulando, setSimulando] = useState(false);

  const carregar = async () => {
    setCarregando(true);
    setErro('');
    try {
      const lista = await apiRequest<AlertaQueda[]>('/alertas');
      setAlertas(lista);
    } catch (err) {
      setErro(err instanceof ApiError ? err.mensagem : 'Erro ao carregar alertas de queda.');
    } finally {
      setCarregando(false);
    }
  };

  useEffect(() => {
    carregar();
  }, []);

  const handleSimular = async (event: FormEvent) => {
    event.preventDefault();
    setErro('');
    setSucesso('');
    setSimulando(true);

    try {
      const resposta = await apiRequest<AlertaQueda>('/alertas/simular', {
        method: 'POST',
        body: JSON.stringify({ bairro, quantidade: Number(quantidade) }),
      });
      setSucesso(
        resposta.alertaJaExistia
          ? `Já havia um alerta ativo para ${resposta.bairro}. O chamado #${resposta.chamadoId} foi mantido sem duplicar.`
          : `Alerta de queda geral criado para ${resposta.bairro} e chamado único #${resposta.chamadoId} aberto.`
      );
      await carregar();
    } catch (err) {
      setErro(err instanceof ApiError ? err.mensagem : 'Erro ao simular queda de rede.');
    } finally {
      setSimulando(false);
    }
  };

  const handleResolver = async (id: number) => {
    setErro('');
    setSucesso('');
    try {
      await apiRequest(`/alertas/${id}/resolver`, { method: 'PATCH' });
      setSucesso('Alerta marcado como resolvido e conexões do bairro normalizadas.');
      await carregar();
    } catch (err) {
      setErro(err instanceof ApiError ? err.mensagem : 'Erro ao resolver alerta.');
    }
  };

  return (
    <div className="page-stack">
      <div className="page-header">
        <div>
          <h1>Monitoramento de rede</h1>
          <p className="muted">
            Quando 3 ou mais clientes do mesmo bairro perdem sinal em 10 minutos, o serviço em Python gera um alerta e um único chamado.
          </p>
        </div>
      </div>

      {erro && <div className="alert alert-danger" role="alert">{erro}</div>}
      {sucesso && <div className="alert alert-success" role="status">{sucesso}</div>}

      <section className="card">
        <h2>Simular queda em um bairro</h2>
        <form onSubmit={handleSimular} className="form-grid">
          <div className="field">
            <label htmlFor="mon-bairro">Bairro</label>
            <input
              id="mon-bairro"
              value={bairro}
              onChange={(e) => setBairro(e.target.value)}
              placeholder="Ex.: Jardim Aurora"
              required
            />
          </div>

          <div className="field">
            <label htmlFor="mon-qtd">Clientes sem sinal (mínimo 3)</label>
            <input
              id="mon-qtd"
              type="number"
              min={3}
              max={50}
              value={quantidade}
              onChange={(e) => setQuantidade(Number(e.target.value))}
              required
            />
          </div>

          <div className="form-actions">
            <button type="submit" className="btn btn-primary" disabled={simulando}>
              {simulando ? 'Simulando...' : 'Simular queda geral'}
            </button>
          </div>
        </form>
      </section>

      <section className="card">
        <h2>Alertas registrados ({alertas.length})</h2>
        {carregando ? (
          <p className="muted">Carregando alertas...</p>
        ) : alertas.length === 0 ? (
          <p className="muted">Nenhuma queda geral detectada até o momento.</p>
        ) : (
          <div className="table-wrap">
            <table className="table">
              <thead>
                <tr>
                  <th>Bairro</th>
                  <th>Clientes afetados</th>
                  <th>Chamado</th>
                  <th>Detectado em</th>
                  <th>Situação</th>
                  <th>Ação</th>
                </tr>
              </thead>
              <tbody>
                {alertas.map((a) => (
                  <tr key={a.id} className={a.situacao === 'ATIVO' ? 'row-atrasado' : undefined}>
                    <td><strong>{a.bairro}</strong></td>
                    <td>{a.clientesAfetados}</td>
                    <td>
                      <Link to={`/chamados/${a.chamadoId}`}>
                        #{a.chamadoId} — {a.chamadoTitulo}
                      </Link>
                    </td>
                    <td>{formatarDataHora(a.detectadoEm)}</td>
                    <td>
                      <span className={`badge ${a.situacao === 'ATIVO' ? 'badge-danger' : 'badge-success'}`}>
                        {a.situacao === 'ATIVO' ? 'Ativo' : 'Resolvido'}
                      </span>
                    </td>
                    <td>
                      {a.situacao === 'ATIVO' && (
                        <button
                          type="button"
                          className="btn btn-secondary btn-sm"
                          onClick={() => handleResolver(a.id)}
                        >
                          Encerrar alerta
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
