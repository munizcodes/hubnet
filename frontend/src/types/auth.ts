export type PerfilUsuario = 'ADMIN' | 'ATENDENTE' | 'TECNICO';

export interface Usuario {
  id: number;
  nome: string;
  email: string;
  perfil: PerfilUsuario;
  ativo: boolean;
  criadoEm: string;
}

export interface LoginResponse {
  token: string;
  usuario: Usuario;
}

export interface ErroApi {
  mensagem: string;
  erros?: Record<string, string>;
}
