from typing import List, Optional

from fastapi import Depends, FastAPI, HTTPException, status
from sqlmodel import Session, select

from .database import create_db_and_tables, get_session
from .models import (
    Delivery,
    DeliveryCreate,
    DeliveryRead,
    DeliveryUpdateStatus,
    Producer,
    ProducerCreate,
    ProducerRead,
)


app = FastAPI(title="Controle de Entregas da Associação")


@app.on_event("startup")
def on_startup() -> None:
    create_db_and_tables()


@app.post("/producers", response_model=ProducerRead, status_code=status.HTTP_201_CREATED)
def create_producer(producer: ProducerCreate, session: Session = Depends(get_session)) -> ProducerRead:
    new_producer = Producer(**producer.model_dump())
    session.add(new_producer)
    session.commit()
    session.refresh(new_producer)
    return new_producer


@app.get("/producers", response_model=List[ProducerRead])
def list_producers(session: Session = Depends(get_session)) -> List[ProducerRead]:
    producers = session.exec(select(Producer)).all()
    return producers


@app.post("/deliveries", response_model=DeliveryRead, status_code=status.HTTP_201_CREATED)
def create_delivery(delivery: DeliveryCreate, session: Session = Depends(get_session)) -> DeliveryRead:
    producer = session.get(Producer, delivery.producer_id)
    if producer is None:
        raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail="Produtor não encontrado")

    new_delivery = Delivery(**delivery.model_dump())
    session.add(new_delivery)
    session.commit()
    session.refresh(new_delivery)
    return new_delivery


@app.get("/deliveries", response_model=List[DeliveryRead])
def list_deliveries(
    producer_id: Optional[int] = None, session: Session = Depends(get_session)
) -> List[DeliveryRead]:
    query = select(Delivery)
    if producer_id is not None:
        query = query.where(Delivery.producer_id == producer_id)
    deliveries = session.exec(query).all()
    return deliveries


@app.get("/producers/{producer_id}/deliveries", response_model=List[DeliveryRead])
def list_deliveries_by_producer(
    producer_id: int, session: Session = Depends(get_session)
) -> List[DeliveryRead]:
    producer = session.get(Producer, producer_id)
    if producer is None:
        raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail="Produtor não encontrado")

    deliveries = session.exec(select(Delivery).where(Delivery.producer_id == producer_id)).all()
    return deliveries


@app.patch("/deliveries/{delivery_id}/status", response_model=DeliveryRead)
def update_delivery_status(
    delivery_id: int,
    update: DeliveryUpdateStatus,
    session: Session = Depends(get_session),
) -> DeliveryRead:
    delivery = session.get(Delivery, delivery_id)
    if delivery is None:
        raise HTTPException(status_code=status.HTTP_404_NOT_FOUND, detail="Entrega não encontrada")

    delivery.status = update.status
    session.add(delivery)
    session.commit()
    session.refresh(delivery)
    return delivery


@app.get("/health")
def healthcheck() -> dict[str, str]:
    return {"status": "ok"}
