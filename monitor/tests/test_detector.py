from datetime import datetime, timedelta, timezone
from unittest.mock import MagicMock, patch

from app import criar_app
from detector import DetectorQuedas, simular_sinal_conexoes


def test_nao_gera_alerta_com_menos_de_tres_clientes():
    detector = DetectorQuedas(janela_minutos=10, minimo_clientes=3)
    base = datetime(2026, 12, 28, 12, 0, tzinfo=timezone.utc)

    assert detector.registrar_queda("Centro", 1, base) is None
    assert detector.registrar_queda("Centro", 2, base + timedelta(minutes=2)) is None


def test_gera_alerta_unico_com_tres_clientes_em_dez_minutos_e_nao_repete():
    detector = DetectorQuedas(janela_minutos=10, minimo_clientes=3)
    base = datetime(2026, 12, 28, 12, 0, tzinfo=timezone.utc)

    assert detector.registrar_queda("Jardim Sul", 10, base) is None
    assert detector.registrar_queda("Jardim Sul", 11, base + timedelta(minutes=3)) is None

    alerta = detector.registrar_queda("Jardim Sul", 12, base + timedelta(minutes=5))
    assert alerta is not None
    assert alerta["bairro"] == "Jardim Sul"
    assert alerta["clientesAfetados"] == 3
    assert alerta["clientesIds"] == [10, 11, 12]

    # Quarta queda no mesmo bairro não deve gerar novo alerta repetido
    assert detector.registrar_queda("Jardim Sul", 13, base + timedelta(minutes=6)) is None


def test_expira_eventos_com_mais_de_dez_minutos():
    detector = DetectorQuedas(janela_minutos=10, minimo_clientes=3)
    base = datetime(2026, 12, 28, 12, 0, tzinfo=timezone.utc)

    assert detector.registrar_queda("Vila Nova", 1, base) is None
    assert detector.registrar_queda("Vila Nova", 2, base + timedelta(minutes=1)) is None
    # Evento 11 minutos depois expira os dois anteriores
    assert detector.registrar_queda("Vila Nova", 3, base + timedelta(minutes=12)) is None


def test_simular_sinal_conexoes_marca_offline_com_sinal_baixo():
    leituras = simular_sinal_conexoes(
        [
            {"id": 1, "nome": "Ana", "bairro": "Centro", "situacaoConexao": "ATIVA"},
            {"id": 2, "nome": "Bruno", "bairro": "Centro", "situacaoConexao": "OFFLINE"},
        ]
    )
    assert leituras[0]["online"] is True
    assert leituras[1]["online"] is False
    assert leituras[1]["sinalDbm"] < leituras[0]["sinalDbm"]


@patch("app.requests.post")
@patch("app.requests.get")
def test_endpoint_simular_queda_envia_alerta_para_backend(mock_get, mock_post):
    mock_get.return_value = MagicMock(ok=True, json=lambda: [])
    mock_post.return_value = MagicMock(ok=True, json=lambda: {"id": 1, "chamadoId": 5})

    flask_app = criar_app(DetectorQuedas())
    client = flask_app.test_client()

    resp = client.post("/simular-queda", json={"bairro": "Centro", "quantidade": 3})
    assert resp.status_code == 200
    dados = resp.get_json()
    assert dados["alertaGerado"] is True
    assert dados["alerta"]["clientesAfetados"] == 3
    mock_post.assert_called_once()
