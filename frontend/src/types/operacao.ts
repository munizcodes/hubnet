export type SituacaoConexao = 'ATIVA' | 'OFFLINE' | 'SUSPENSA';
export type TipoChamado = 'INDIVIDUAL' | 'QUEDA_GERAL';
export type PrioridadeChamado = 'BAIXA' | 'MEDIA' | 'ALTA' | 'CRITICA';
export type SituacaoChamado = 'ABERTO' | 'EM_ANDAMENTO' | 'RESOLVIDO' | 'CANCELADO';

export interface Plano {
  id: number;
  nome: string;
  velocidadeMbps: number;
  valorMensal: number;
}

export interface Cliente {
  id: number;
  nome: string;
  documento: string;
  telefone: string;
  endereco: string;
  bairro: string;
  planoId: number;
  planoNome: string;
  velocidadeMbps: number;
  valorMensal: number;
  situacaoConexao: SituacaoConexao;
  criadoEm: string;
}

export interface ChamadoResumo {
  id: number;
  titulo: string;
  descricao: string;
  tipo: TipoChamado;
  clienteId: number | null;
  clienteNome: string;
  bairro: string;
  prioridade: PrioridadeChamado;
  situacao: SituacaoChamado;
  prazoEm: string;
  atrasado: boolean;
  criadoPorNome: string;
  criadoEm: string;
  resolvidoEm: string | null;
}

export interface HistoricoItem {
  id: number;
  usuarioNome: string;
  descricao: string;
  criadoEm: string;
}

export interface ComentarioItem {
  id: number;
  usuarioNome: string;
  mensagem: string;
  criadoEm: string;
}

export interface ChamadoDetalhe {
  chamado: ChamadoResumo;
  historico: HistoricoItem[];
  comentarios: ComentarioItem[];
}

export type SituacaoVisita = 'AGENDADA' | 'EM_ATENDIMENTO' | 'CONCLUIDA' | 'CANCELADA';

export interface Visita {
  id: number;
  chamadoId: number;
  chamadoTitulo: string;
  chamadoDescricao: string;
  bairro: string;
  clienteNome: string;
  clienteEndereco: string;
  clienteTelefone: string;
  tecnicoId: number;
  tecnicoNome: string;
  inicioPrevisto: string;
  fimPrevisto: string;
  situacao: SituacaoVisita;
  iniciadaEm: string | null;
  concluidaEm: string | null;
  solucao: string | null;
}

export type SituacaoAlerta = 'ATIVO' | 'RESOLVIDO';

export interface AlertaQueda {
  id: number;
  bairro: string;
  clientesAfetados: number;
  situacao: SituacaoAlerta;
  chamadoId: number;
  chamadoTitulo: string;
  detectadoEm: string;
  resolvidoEm: string | null;
  alertaJaExistia: boolean;
}

export interface ItemGrafico {
  label: string;
  quantidade: number;
}

export interface PainelResumo {
  chamadosAbertos: number;
  chamadosAtrasados: number;
  chamadosResolvidos: number;
  tempoMedioSolucaoHoras: number;
  alertasAtivos: number;
  chamadosPorSituacao: ItemGrafico[];
  bairrosComMaisQuedas: ItemGrafico[];
}
