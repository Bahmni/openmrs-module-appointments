package org.openmrs.module.appointments.exception;

public class DuplicateAppointmentServiceException extends RuntimeException {
    public DuplicateAppointmentServiceException(String message) {
        super(message);
    }
}
