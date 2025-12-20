# Controle de Entregas

Aplicação simples para acompanhar entregas realizadas pelos produtores de uma associação. O serviço oferece uma API HTTP com operações básicas para cadastrar produtores, registrar entregas e atualizar o status de cada envio.

## Requisitos
- Python 3.11+

## Instalação
1. Crie e ative um ambiente virtual (opcional, mas recomendado):
   ```bash
   python -m venv .venv
   source .venv/bin/activate
   ```
2. Instale as dependências:
   ```bash
   pip install -r requirements.txt
   ```

## Uso
1. Inicie o servidor:
   ```bash
   uvicorn app.main:app --reload
   ```
2. Acesse a documentação interativa para testar os endpoints:
   - Documentação Swagger: http://127.0.0.1:8000/docs
   - Documentação ReDoc: http://127.0.0.1:8000/redoc

## Endpoints principais
- `POST /producers` – Cadastra um novo produtor.
- `GET /producers` – Lista produtores cadastrados.
- `POST /deliveries` – Registra uma entrega vinculada a um produtor.
- `GET /deliveries` – Lista todas as entregas (filtráveis por `producer_id`).
- `GET /producers/{producer_id}/deliveries` – Lista entregas de um produtor específico.
- `PATCH /deliveries/{delivery_id}/status` – Atualiza o status de uma entrega.
- `GET /health` – Verifica se o serviço está ativo.

## Testes
Execute a suíte de testes automatizados:
```bash
pytest
```
