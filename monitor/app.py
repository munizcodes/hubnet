import os
import threading
import time
from datetime import datetime, timezone
from flask import Flask, jsonify, request
import requests

from detector import DetectorQuedas, simular_sinal_conexoes


def criar_app(detector: DetectorQuedas | None = None) -> Flask:
    app = Flask(__name__)
    det = detector or DetectorQuedas(janela_minutos=10, minimo_clientes=3)
    backend_url = os.getenv("BACKEND_URL", "http://backend:8080").rstrip("/")
    monitor_api_key = os.getenv("MONITOR_API_KEY", "")

    def buscar_clientes_backend() -> list[dict]:
        try:
            resp = requests.get(
                f"{backend_url}/api/integracao/monitor/clientes",
                headers={"X-Monitor-Key": monitor_api_key},
                timeout=5,
            )
            if resp.ok:
                return resp.json()
        except requests.RequestException:
            pass
        return []

    def enviar_alerta_backend(alerta: dict) -> dict | None:
        try:
            resp = requests.post(
                f"{backend_url}/api/integracao/monitor/quedas",
                headers={"X-Monitor-Key": monitor_api_key},
                json={
                    "bairro": alerta["bairro"],
                    "clientesAfetados": alerta["clientesAfetados"],
                    "clientesIds": alerta["clientesIds"],
                },
                timeout=5,
            )
            if resp.ok:
                return resp.json()
        except requests.RequestException:
            pass
        return None

    @app.get("/saude")
    def saude():
        return jsonify({"status": "ok", "servico": "hubnet-monitor"})

    @app.get("/status")
    def status():
        clientes = buscar_clientes_backend()
        leituras = simular_sinal_conexoes(clientes)
        return jsonify(
            {
                "verificadoEm": datetime.now(timezone.utc).isoformat(),
                "totalConexoes": len(leituras),
                "bairrosEmAlerta": det.bairros_em_alerta(),
                "leituras": leituras,
            }
        )

    @app.post("/eventos")
    def registrar_evento():
        dados = request.get_json(silent=True) or {}
        bairro = str(dados.get("bairro", "")).strip()
        cliente_id = dados.get("clienteId")

        if not bairro or cliente_id is None:
            return jsonify({"mensagem": "Informe bairro e clienteId."}), 400

        alerta = det.registrar_queda(bairro=bairro, cliente_id=int(cliente_id))
        resposta_backend = None
        if alerta is not None:
            resposta_backend = enviar_alerta_backend(alerta)

        return jsonify(
            {
                "alertaGerado": alerta is not None,
                "alerta": alerta,
                "backend": resposta_backend,
            }
        )

    @app.post("/simular-queda")
    def simular_queda():
        dados = request.get_json(silent=True) or {}
        bairro = str(dados.get("bairro", "")).strip()
        quantidade = int(dados.get("quantidade", 3))

        if not bairro:
            return jsonify({"mensagem": "Informe o bairro para simular a queda."}), 400
        if quantidade < 1:
            return jsonify({"mensagem": "Informe ao menos 1 cliente."}), 400

        clientes = buscar_clientes_backend()
        ids_reais = [c["id"] for c in clientes if c.get("bairro", "").lower() == bairro.lower()]
        ids_para_queda = ids_reais[:quantidade]
        proximo_id = 9000
        while len(ids_para_queda) < quantidade:
            ids_para_queda.append(proximo_id)
            proximo_id += 1

        det.limpar_alerta(bairro)
        alerta_disparado = None
        for cid in ids_para_queda:
            resultado = det.registrar_queda(bairro=bairro, cliente_id=cid)
            if resultado is not None:
                alerta_disparado = resultado

        resposta_backend = None
        if alerta_disparado is not None:
            # Envia apenas IDs reais existentes no banco
            alerta_envio = {
                **alerta_disparado,
                "clientesIds": [cid for cid in alerta_disparado["clientesIds"] if cid in ids_reais],
            }
            resposta_backend = enviar_alerta_backend(alerta_envio)

        return jsonify(
            {
                "bairro": bairro,
                "eventosSimulados": len(ids_para_queda),
                "alertaGerado": alerta_disparado is not None,
                "alerta": alerta_disparado,
                "backend": resposta_backend,
            }
        )

    def iniciar_verificacao_periodica() -> None:
        if os.getenv("MONITOR_LOOP_ATIVO", "false").lower() != "true":
            return

        intervalo = int(os.getenv("MONITOR_INTERVALO_SEGUNDOS", "60"))

        def loop() -> None:
            while True:
                time.sleep(intervalo)
                clientes = buscar_clientes_backend()
                for cliente in clientes:
                    if cliente.get("situacaoConexao") == "OFFLINE":
                        alerta = det.registrar_queda(cliente["bairro"], int(cliente["id"]))
                        if alerta is not None:
                            enviar_alerta_backend(alerta)

        thread = threading.Thread(target=loop, daemon=True)
        thread.start()

    iniciar_verificacao_periodica()
    return app


app = criar_app()

if __name__ == "__main__":
    porta = int(os.getenv("MONITOR_PORT", "5000"))
    app.run(host="0.0.0.0", port=porta)
