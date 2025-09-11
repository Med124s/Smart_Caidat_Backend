package net.benyghil.smartcaidatbackend.complaints.infrastructure.secondary.entity;

public enum EComplaintStatus {
    OPEN, // créée, non traitée
    IN_PROGRESS, // en cours de traitement
    RESOLVED, // résolue (solution apportée)
    REJECTED, // rejetée (non recevable, etc.)
}