from fastapi import FastAPI
from pydantic import BaseModel

app = FastAPI(title="IT-603 Kissan Mausam API", version="1.0.0")

ADVISORIES = {
    "Multan": [
        {"id": 1, "crop": "Cotton", "tip": "Scout early morning for whitefly under leaves."},
        {"id": 2, "crop": "Wheat", "tip": "Irrigate at crown-root initiation (20-25 days)."},
    ],
    "Khanewal": [
        {"id": 3, "crop": "Maize", "tip": "Apply nitrogen split at knee-height stage."},
    ],
}

VISITS = []

class VisitDto(BaseModel):
    fieldName: str
    pestScore: int
    notes: str

@app.get("/advisories")
def get_advisories(district: str = "Multan"):
    return ADVISORIES.get(district, ADVISORIES["Multan"])

@app.post("/visits")
def create_visit(visit: VisitDto):
    record = visit.model_dump()
    record["id"] = len(VISITS) + 1
    VISITS.append(record)
    return {"status": "synced", "record": record}

@app.get("/visits")
def list_visits():
    return VISITS
