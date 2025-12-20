from datetime import date
from typing import Optional

from sqlmodel import Field, SQLModel


class ProducerBase(SQLModel):
    name: str = Field(index=True, min_length=1)
    contact: Optional[str] = None


class Producer(ProducerBase, table=True):
    id: Optional[int] = Field(default=None, primary_key=True)


class ProducerRead(ProducerBase):
    id: int


class ProducerCreate(ProducerBase):
    pass


class DeliveryBase(SQLModel):
    product: str = Field(min_length=1)
    quantity: int = Field(gt=0, description="Quantidade enviada")
    delivery_date: date
    status: str = Field(default="pendente", description="Status da entrega")


class Delivery(DeliveryBase, table=True):
    id: Optional[int] = Field(default=None, primary_key=True)
    producer_id: int = Field(foreign_key="producer.id")


class DeliveryRead(DeliveryBase):
    id: int
    producer_id: int


class DeliveryCreate(DeliveryBase):
    producer_id: int


class DeliveryUpdateStatus(SQLModel):
    status: str = Field(min_length=1)
