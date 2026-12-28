import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { apiRequest, ApiError, baixarArquivoCsv } from '../api/client';
import { GraficoBarras } from '../components/GraficoBarras';
import type { AlertaQueda, PainelResumo } from '../types/operacao';

function dataIso(diasAtras = 0): string {
  const d = new Date();
  d.setDate(d.getDate() - diasAtras);
  return d.toISOString().slice(0, 10);
}

export function PainelPage() {
  const [dataInicio, setDataInicio] = useState(() => dataIso(30));
  const [dataFim, setDataFim] = useState(() => dataIso(0));
  const [resumo, setResumo] = useState<PainelResumo | null>(null);
  const [alertasAtivos, setAlertasAtivos] = useState<AlertaQueda[]>([]);
  const [carregando, setCarregando] = useState(true);
  const [erro, setErro] = useState('');

  const carregar = async (inicio = dataInicio, fim = dataFim) => {
    setCarregando(true);
    setErro('');
    try {
      const params = new URLSearchParams();
      if (inicio) params.set('dataInicio', inicio);
      if (fim) params.set('dataFim', fim);
      const query = params.toString() ? `?${params.toString()}` : '';

      const [dadosPainel, listaAlertas] = await Promise.all([
        apiRequest<PainelResumo>(`/painel${query}`),
        apiRequest<AlertaQueda[]>('/alertas'),
      ]);
      setResumo(dadosPainel);
      setAlertasAtivos(listaAlertas.filter((a) => a.situacao === 'ATIVO'));
    } catch (err) {
      setErro(err instanceof ApiError ? err.mensagem : 'Erro ao carregar indicadores do painel.');
    } finally {
      setCarregando(false);
    }
  };

  useEffect(() => {
    carregar();
  }, []);

  const handleBaixarCsv = async () => {
    setErro('');
    try {
      const params = new URLSearchParams();
      if (dataInicio) params.set('dataInicio', dataInicio);
      if (dataFim) params.set('dataFim', dataFim);
      const query = params.toString() ? `?${params.toString()}` : '';
      await baixarArquivoCsv(`/relatorios/chamados.csv${query}`, 'relatorio-chamados-hubnet.csv');
    } catch (err) {
      setErro(err instanceof ApiError ? err.mensagem : 'Erro ao exportar relatório CSV.');
    }
  };

  return (
    <div className="page-stack">
      <div className="page-header">
        <div>
          <h1>Painel operacional</h1>
          <p className="muted">Acompanhe os indicadores de atendimento, prazos e estabilidade por bairro.</p>
        </div>
        <div className="topbar-right">
          <input
            aria-label="Data inicial"
            type="date"
            className="filter-input"
            value={dataInicio}
            onChange={(e) => setDataInicio(e.target.value)}
          />
          <input
            aria-label="Data final"
            type="date"
            className="filter-input"
            value={dataFim}
            onChange={(e) => setDataFim(e.target.value)}
          />
          <button type="button" className="btn btn-secondary btn-sm" onClick={() => carregar(dataInicio, dataFim)}>
            Aplicar período
          </button>
          <button type="button" className="btn btn-primary btn-sm" onClick={handleBaixarCsv}>
            Baixar CSV
          </button>
        </div>
      </div>

      {erro && <div className="alert alert-danger" role="alert">{erro}</div>}

      {alertasAtivos.length > 0 && (
        <div className="alert alert-danger" role="status">
          <strong>Queda geral ativa:</strong>{' '}
          {alertasAtivos.map((a, idx) => (
            <span key={a.id}>
              {idx > 0 && ' • '}
              <Link to={`/chamados/${a.chamadoId}`}>
                {a.bairro} ({a.clientesAfetados} clientes — chamado #{a.chamadoId})
              </Link>
            </span>
          ))}
        </div>
      )}

      {carregando || !resumo ? (
        <p className="muted">Carregando indicadores...</p>
      ) : (
        <>
          <section className="grid-cards">
            <article className="card">
              <span className="muted">Chamados abertos</span>
              <p className="metric-value">{resumo.chamadosAbertos}</p>
            </article>
            <article className="card">
              <span className="muted">Chamados atrasados</span>
              <p className={`metric-value ${resumo.chamadosAtrasados > 0 ? 'text-danger' : ''}`}>
                {resumo.chamadosAtrasados}
              </p>
            </article>
            <article className="card">
              <span className="muted">Tempo médio de solução</span>
              <p className="metric-value">{resumo.tempoMedioSolucaoHoras.toFixed(1)} h</p>
            </article>
            <article className="card">
              <span className="muted">Resolvidos no período</span>
              <p className="metric-value">{resumo.chamadosResolvidos}</p>
            </article>
          </section>

          <div className="grid-two">
            <GraficoBarras
              titulo="Chamados por situação"
              itens={resumo.chamadosPorSituacao}
              cor="primary"
            />
            <GraficoBarras
              titulo="Bairros com mais quedas e ocorrências"
              itens={resumo.bairrosComMaisQuedas}
              cor="danger"
            />
          </div>
        </>
      )}
    </div>
  );
}
