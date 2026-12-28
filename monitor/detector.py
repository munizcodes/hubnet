from dataclasses import dataclass
from datetime import datetime, timedelta, timezone
import random
from typing import Optional


@dataclass(frozen=True)
class EventoQueda:
    cliente_id: int
    bairro: str
    momento: datetime


class DetectorQuedas:
    """Agrupa quedas por bairro e dispara alerta único se 3+ clientes caírem em 10 minutos."""

    def __init__(self, janela_minutos: int = 10, minimo_clientes: int = 3) -> None:
        self.janela = timedelta(minutes=janela_minutos)
        self.minimo_clientes = minimo_clientes
        self._eventos_por_bairro: dict[str, list[EventoQueda]] = {}
        self._bairros_com_alerta_ativo: set[str] = set()

    def registrar_queda(
        self,
        bairro: str,
        cliente_id: int,
        momento: Optional[datetime] = None,
    ) -> Optional[dict]:
        agora = momento or datetime.now(timezone.utc)
        chave = bairro.strip().lower()
        nome_exibicao = bairro.strip()

        eventos = self._eventos_por_bairro.setdefault(chave, [])
        limite = agora - self.janela
        # Mantém apenas os eventos dentro da janela de 10 minutos
        eventos = [e for e in eventos if e.momento >= limite]
        eventos.append(EventoQueda(cliente_id=cliente_id, bairro=nome_exibicao, momento=agora))
        self._eventos_por_bairro[chave] = eventos

        clientes_afetados = sorted({e.cliente_id for e in eventos})
        if len(clientes_afetados) < self.minimo_clientes:
            return None

        if chave in self._bairros_com_alerta_ativo:
            return None

        self._bairros_com_alerta_ativo.add(chave)
        return {
            "bairro": nome_exibicao,
            "clientesAfetados": len(clientes_afetados),
            "clientesIds": clientes_afetados,
            "detectadoEm": agora.isoformat(),
        }

    def limpar_alerta(self, bairro: str) -> None:
        chave = bairro.strip().lower()
        self._bairros_com_alerta_ativo.discard(chave)
        self._eventos_por_bairro.pop(chave, None)

    def bairros_em_alerta(self) -> list[str]:
        return sorted(self._bairros_com_alerta_ativo)


def simular_sinal_conexoes(clientes: list[dict], rng: Optional[random.Random] = None) -> list[dict]:
    gerador = rng or random.Random()
    leituras = []
    for cliente in clientes:
        offline = cliente.get("situacaoConexao") == "OFFLINE"
        sinal_dbm = round(gerador.uniform(-34.0, -29.0), 1) if offline else round(gerador.uniform(-22.0, -15.5), 1)
        leituras.append(
            {
                "clienteId": cliente["id"],
                "nome": cliente["nome"],
                "bairro": cliente["bairro"],
                "online": not offline,
                "sinalDbm": sinal_dbm,
            }
        )
    return leituras
