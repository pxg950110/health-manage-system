from fastapi import APIRouter, Depends, HTTPException, status
from sqlalchemy.orm import Session
from typing import List, Optional
from datetime import datetime

from ..core.database import get_db
from ..models.user import User
from ..models.health_record import HealthRecord
from ..schemas.health_record import HealthRecordCreate, HealthRecordResponse
from .auth import get_current_active_user

router = APIRouter()


@router.post("/", response_model=HealthRecordResponse)
async def create_health_record(
    record: HealthRecordCreate,
    current_user: User = Depends(get_current_active_user),
    db: Session = Depends(get_db)
):
    """Create a new health record."""
    db_record = HealthRecord(
        user_id=current_user.id,
        data_type=record.data_type,
        data=record.data,
        source=record.source
    )
    db.add(db_record)
    db.commit()
    db.refresh(db_record)
    return db_record


@router.get("/", response_model=List[HealthRecordResponse])
async def list_health_records(
    current_user: User = Depends(get_current_active_user),
    db: Session = Depends(get_db),
    skip: int = 0,
    limit: int = 100,
    data_type: Optional[str] = None
):
    """List health records for the current user."""
    query = db.query(HealthRecord).filter(HealthRecord.user_id == current_user.id)
    if data_type:
        query = query.filter(HealthRecord.data_type == data_type)
    records = query.order_by(HealthRecord.recorded_at.desc()).offset(skip).limit(limit).all()
    return records


@router.get("/{record_id}", response_model=HealthRecordResponse)
async def get_health_record(
    record_id: int,
    current_user: User = Depends(get_current_active_user),
    db: Session = Depends(get_db)
):
    """Get a specific health record."""
    record = db.query(HealthRecord).filter(
        HealthRecord.id == record_id,
        HealthRecord.user_id == current_user.id
    ).first()
    if not record:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="Health record not found"
        )
    return record


@router.delete("/{record_id}")
async def delete_health_record(
    record_id: int,
    current_user: User = Depends(get_current_active_user),
    db: Session = Depends(get_db)
):
    """Delete a health record."""
    record = db.query(HealthRecord).filter(
        HealthRecord.id == record_id,
        HealthRecord.user_id == current_user.id
    ).first()
    if not record:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="Health record not found"
        )

    db.delete(record)
    db.commit()
    return {"message": "Health record deleted successfully"}
