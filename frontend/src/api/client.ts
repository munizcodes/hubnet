import type { ErroApi } from '../types/auth';

const API_BASE = import.meta.env.VITE_API_URL || '/api';
const TOKEN_KEY = 'hubnet_token';

export class ApiError extends Error {
  mensagem: string;
  status: number;
  erros: Record<string, string>;

  constructor(mensagem: string, status: number, erros: Record<string, string> = {}) {
    super(mensagem);
    this.mensagem = mensagem;
    this.status = status;
    this.erros = erros;
  }
}

export function obterToken(): string | null {
  return localStorage.getItem(TOKEN_KEY);
}

export function salvarToken(token: string): void {
  localStorage.setItem(TOKEN_KEY, token);
}

export function limparToken(): void {
  localStorage.removeItem(TOKEN_KEY);
}

export async function apiRequest<T>(
  path: string,
  options: RequestInit = {}
): Promise<T> {
  const token = obterToken();
  const headers = new Headers(options.headers);

  if (!headers.has('Content-Type') && options.body && !(options.body instanceof FormData)) {
    headers.set('Content-Type', 'application/json');
  }
  if (token) {
    headers.set('Authorization', `Bearer ${token}`);
  }

  const response = await fetch(`${API_BASE}${path}`, {
    ...options,
    headers,
  });

  if (response.status === 204) {
    return undefined as T;
  }

  const contentType = response.headers.get('content-type') || '';
  const data = contentType.includes('application/json')
    ? await response.json()
    : await response.text();

  if (!response.ok) {
    const erro = typeof data === 'object' && data !== null ? (data as ErroApi) : null;
    throw new ApiError(
      erro?.mensagem || 'Não foi possível concluir a solicitação.',
      response.status,
      erro?.erros || {}
    );
  }

  return data as T;
}

export async function baixarArquivoCsv(path: string, nomePadrao: string): Promise<void> {
  const token = obterToken();
  const headers = new Headers();
  if (token) {
    headers.set('Authorization', `Bearer ${token}`);
  }

  const response = await fetch(`${API_BASE}${path}`, { headers });
  if (!response.ok) {
    throw new ApiError('Não foi possível baixar o relatório.', response.status);
  }

  const blob = await response.blob();
  const url = URL.createObjectURL(blob);
  const link = document.createElement('a');
  link.href = url;
  link.download = nomePadrao;
  document.body.appendChild(link);
  link.click();
  link.remove();
  URL.revokeObjectURL(url);
}
