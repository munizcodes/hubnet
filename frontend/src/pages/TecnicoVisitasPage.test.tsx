import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import { vi } from 'vitest';
import * as api from '../api/client';
import { TecnicoVisitasPage } from './TecnicoVisitasPage';

describe('TecnicoVisitasPage', () => {
  it('exibe visitas do técnico e permite iniciar atendimento', async () => {
    const spy = vi.spyOn(api, 'apiRequest').mockImplementation(async (path: string) => {
      if (path === '/visitas/minhas') {
        return [
          {
            id: 12,
            chamadoId: 4,
            chamadoTitulo: 'Sem conexão no roteador',
            chamadoDescricao: 'Luz LOS vermelha',
            bairro: 'Centro',
            clienteNome: 'João Fictício',
            clienteEndereco: 'Rua Alfa, 50',
            clienteTelefone: '(11) 90000-0001',
            tecnicoId: 3,
            tecnicoNome: 'Rafael Souza',
            inicioPrevisto: '2026-12-29T09:00:00',
            fimPrevisto: '2026-12-29T10:00:00',
            situacao: 'AGENDADA',
            iniciadaEm: null,
            concluidaEm: null,
            solucao: null,
          },
        ];
      }
      return {};
    });

    render(<TecnicoVisitasPage />);

    await waitFor(() => {
      expect(screen.getByText(/Sem conexão no roteador/i)).toBeInTheDocument();
    });

    fireEvent.click(screen.getByRole('button', { name: /iniciar visita/i }));
    await waitFor(() => {
      expect(spy).toHaveBeenCalledWith('/visitas/12/iniciar', { method: 'PATCH' });
    });

    vi.restoreAllMocks();
  });
});
