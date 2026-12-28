import { render, screen, waitFor } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import { vi } from 'vitest';
import * as api from '../api/client';
import { ChamadosPage } from './ChamadosPage';

describe('ChamadosPage', () => {
  it('destaca chamados atrasados na listagem', async () => {
    vi.spyOn(api, 'apiRequest').mockImplementation(async (path: string) => {
      if (path.startsWith('/chamados')) {
        return [
          {
            id: 7,
            titulo: 'Rompimento de fibra na rua',
            descricao: 'Sem conexão desde cedo',
            tipo: 'INDIVIDUAL',
            clienteId: 1,
            clienteNome: 'Marina Fictícia',
            bairro: 'Centro',
            prioridade: 'CRITICA',
            situacao: 'ABERTO',
            prazoEm: '2026-01-01T10:00:00',
            atrasado: true,
            criadoPorNome: 'Fernanda Lima',
            criadoEm: '2026-01-01T08:00:00',
            resolvidoEm: null,
          },
        ];
      }
      return [];
    });

    render(
      <MemoryRouter>
        <ChamadosPage />
      </MemoryRouter>
    );

    await waitFor(() => {
      expect(screen.getByText('Rompimento de fibra na rua')).toBeInTheDocument();
    });
    expect(screen.getByText('Atrasado')).toBeInTheDocument();

    vi.restoreAllMocks();
  });
});
