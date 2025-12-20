from datetime import date

import pytest
from fastapi.testclient import TestClient
from sqlmodel import SQLModel, create_engine, Session

from app.database import get_session
from app.main import app


@pytest.fixture()
def client():
    engine = create_engine("sqlite://", connect_args={"check_same_thread": False})
    SQLModel.metadata.create_all(engine)

    def get_test_session() -> Session:
        with Session(engine) as session:
            yield session

    app.dependency_overrides[get_session] = get_test_session
    with TestClient(app) as test_client:
        yield test_client
    app.dependency_overrides.clear()


def test_create_and_list_producer(client: TestClient) -> None:
    response = client.post(
        "/producers",
        json={"name": "Cooperativa Vale Verde", "contact": "(11) 99999-9999"},
    )
    assert response.status_code == 201
    data = response.json()
    assert data["id"] == 1
    assert data["name"] == "Cooperativa Vale Verde"

    list_response = client.get("/producers")
    assert list_response.status_code == 200
    producers = list_response.json()
    assert len(producers) == 1
    assert producers[0]["name"] == "Cooperativa Vale Verde"


def test_create_delivery_and_filter(client: TestClient) -> None:
    producer = client.post("/producers", json={"name": "Produtor A"}).json()
    producer_id = producer["id"]

    delivery_payload = {
        "producer_id": producer_id,
        "product": "Tomates",
        "quantity": 20,
        "delivery_date": date.today().isoformat(),
        "status": "pendente",
    }
    client.post("/deliveries", json=delivery_payload)
    delivery_payload["product"] = "Cenouras"
    client.post("/deliveries", json=delivery_payload)

    all_deliveries = client.get("/deliveries").json()
    assert len(all_deliveries) == 2

    filtered = client.get(f"/deliveries?producer_id={producer_id}").json()
    assert len(filtered) == 2
    assert {d["product"] for d in filtered} == {"Tomates", "Cenouras"}


def test_update_status(client: TestClient) -> None:
    producer = client.post("/producers", json={"name": "Produtor B"}).json()
    payload = {
        "producer_id": producer["id"],
        "product": "Alface",
        "quantity": 10,
        "delivery_date": date.today().isoformat(),
        "status": "pendente",
    }
    delivery = client.post("/deliveries", json=payload).json()

    update_response = client.patch(
        f"/deliveries/{delivery['id']}/status", json={"status": "entregue"}
    )
    assert update_response.status_code == 200
    updated = update_response.json()
    assert updated["status"] == "entregue"

    fetched = client.get("/deliveries").json()
    assert fetched[0]["status"] == "entregue"
