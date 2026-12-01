import threading
from datetime import datetime


class OrderLogger:
    """SINGLETON: exactly one logger instance exists in the whole application."""

    _instance = None
    _lock = threading.Lock()  # makes creation safe when threads are used

    def __new__(cls):
        if cls._instance is None:            # first check (no lock, fast path)
            with cls._lock:
                if cls._instance is None:    # second check (inside the lock)
                    instance = super().__new__(cls)
                    instance._entries = []
                    cls._instance = instance
        return cls._instance

    def log(self, message: str) -> None:
        entry = f"[{datetime.now():%H:%M:%S}] {message}"
        self._entries.append(entry)
        print(entry)

    @property
    def entries(self) -> list:
        return list(self._entries)  # a copy, so callers cannot modify the log
