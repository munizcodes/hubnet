import { fireEvent, render, screen } from '@testing-library/react';
import { ThemeProvider, useTheme } from './ThemeContext';

function BotaoTeste() {
  const { tema, alternarTema } = useTheme();
  return (
    <button type="button" onClick={alternarTema}>
      Tema atual: {tema}
    </button>
  );
}

describe('ThemeContext', () => {
  beforeEach(() => {
    localStorage.clear();
  });

  it('alterna entre tema claro e escuro', () => {
    render(
      <ThemeProvider>
        <BotaoTeste />
      </ThemeProvider>
    );

    const botao = screen.getByRole('button');
    expect(botao).toHaveTextContent('Tema atual: claro');
    expect(document.documentElement.getAttribute('data-theme')).toBe('claro');

    fireEvent.click(botao);
    expect(botao).toHaveTextContent('Tema atual: escuro');
    expect(document.documentElement.getAttribute('data-theme')).toBe('escuro');
  });
});
