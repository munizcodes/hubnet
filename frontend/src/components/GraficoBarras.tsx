import type { ItemGrafico } from '../types/operacao';

interface GraficoBarrasProps {
  titulo: string;
  itens: ItemGrafico[];
  cor?: 'primary' | 'danger';
  vazioTexto?: string;
}

export function GraficoBarras({
  titulo,
  itens,
  cor = 'primary',
  vazioTexto = 'Sem dados no período selecionado.',
}: GraficoBarrasProps) {
  const maximo = Math.max(...itens.map((i) => i.quantidade), 1);

  return (
    <section className="card">
      <h2>{titulo}</h2>
      {itens.length === 0 ? (
        <p className="muted">{vazioTexto}</p>
      ) : (
        <div className="chart-list" role="list" aria-label={titulo}>
          {itens.map((item) => {
            const largura = Math.round((item.quantidade / maximo) * 100);
            return (
              <div key={item.label} className="chart-row" role="listitem">
                <div className="chart-labels">
                  <span>{item.label}</span>
                  <strong>{item.quantidade}</strong>
                </div>
                <div className="chart-track">
                  <div
                    className={`chart-fill chart-fill-${cor}`}
                    style={{ width: `${largura}%` }}
                  />
                </div>
              </div>
            );
          })}
        </div>
      )}
    </section>
  );
}
