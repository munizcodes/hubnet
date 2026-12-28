import { render, screen, waitFor } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import { vi } from 'vitest';
import * as api from '../api/client';
import { PainelPage } from './PainelPage';

describe('PainelPage', () => {
  it('exibe indicadores, gráficos e botão para baixar CSV', async () => {
    vi.spyOn(api, 'apiRequest').mockImplementation(async (path: string) => {
      if (path.startsWith('/painel')) {
        return {
          chamadosAbertos: 5,
          chamadosAtrasados: 2,
          chamadosResolvidos: 8,
          tempoMedioSolucaoHoras: 3.5,
          alertasAtivos: 1,
          chamadosPorSituacao: [
            { label: 'Aberto', quantidade: 3 },
            { label: 'Em andamento', quantidade: 2 },
            { label: 'Resolvido', quantidade: 8 },
            { label: 'Cancelado', quantidade: 0 },
          ],
          bairrosComMaisQuedas: [
            { label: 'Jardim Aurora', quantidade: 4 },
            { label: 'Centro', quantidade: 2 },
          ],
        };
      }
      return [];
    });

    render(
      <MemoryRouter>
        <PainelPage />
      </MemoryRouter>
    );

    await waitFor(() => {
      expect(screen.getByText('3.5 h')).toBeInTheDocument();
    });
    expect(screen.getByText('Jardim Aurora')).toBeInTheDocument();
    expect(screen.getByRole('button', { name: /baixar csv/i })).toBeInTheDocument();

    vi.restoreAllMocks();
  });
});
