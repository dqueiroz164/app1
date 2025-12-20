from sqlmodel import SQLModel, create_engine, Session


database_url = "sqlite:///./deliveries.db"
engine = create_engine(database_url, echo=False, connect_args={"check_same_thread": False})


def create_db_and_tables() -> None:
    """Create database tables when the application starts."""
    SQLModel.metadata.create_all(engine)


def get_session() -> Session:
    """Provide a database session for dependency injection."""
    with Session(engine) as session:
        yield session
