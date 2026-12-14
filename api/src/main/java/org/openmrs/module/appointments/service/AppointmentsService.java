package org.openmrs.module.appointments.service;


import org.openmrs.annotation.Authorized;

import org.openmrs.module.appointments.model.Appointment;
import org.openmrs.module.appointments.model.AppointmentServiceDefinition;
import org.openmrs.module.appointments.model.AppointmentServiceType;
import org.openmrs.module.appointments.model.AppointmentStatus;
import org.openmrs.module.appointments.model.AppointmentProvider;
import org.openmrs.module.appointments.model.AppointmentSearchRequest;
import org.openmrs.module.appointments.model.AppointmentSearchRequestModel;

import org.openmrs.module.appointments.validator.AppointmentValidator;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import static org.openmrs.module.appointments.constants.PrivilegeConstants.MANAGE_APPOINTMENTS;
import static org.openmrs.module.appointments.constants.PrivilegeConstants.MANAGE_OWN_APPOINTMENTS;
import static org.openmrs.module.appointments.constants.PrivilegeConstants.VIEW_APPOINTMENTS;

public interface AppointmentsService {

    @Transactional
    @Authorized({MANAGE_APPOINTMENTS, MANAGE_OWN_APPOINTMENTS})
    Appointment validateAndSave(Appointment appointment);

    /**
     * Throws an APIAuthenticationException unless the current user may change the given appointment: they hold
     * Manage Appointments, or hold Manage Own Appointments and the appointment is not assigned to any provider
     * or lists the current user as one of its providers.
     * <p>
     * Call this on the appointment as it is stored, before any change from a request is applied to it.
     */
    @Transactional
    @Authorized({MANAGE_APPOINTMENTS, MANAGE_OWN_APPOINTMENTS})
    void validateUserCanEdit(Appointment appointment);

    @Transactional
    @Authorized({VIEW_APPOINTMENTS, MANAGE_APPOINTMENTS})
    List<Appointment> getAllAppointments(Date forDate);

    /**
     * Same daily rule as {@link #getAllAppointments(Date)}, narrowed by service / provider / location UUIDs.
     * Within a filter type the UUIDs combine with OR; across filter types they combine with AND.
     */
    @Transactional
    @Authorized({VIEW_APPOINTMENTS, MANAGE_APPOINTMENTS})
    List<Appointment> getAllAppointments(Date forDate, List<String> serviceUuids, List<String> providerUuids,
                                         List<String> locationUuids);

    @Transactional
    @Authorized({VIEW_APPOINTMENTS, MANAGE_APPOINTMENTS})
    List<Appointment> getAllAppointmentsReminder(String hours);

    /**
     * Returns non-voided appointments matching the patient, location, service, provider and
     * status set on the given appointment. Other fields are not used as criteria.
     */
    @Transactional
    @Authorized({VIEW_APPOINTMENTS, MANAGE_APPOINTMENTS})
    List<Appointment> search(Appointment appointment);

    @Transactional
    @Authorized({VIEW_APPOINTMENTS, MANAGE_APPOINTMENTS})
    List<Appointment> getAllFutureAppointmentsForService(AppointmentServiceDefinition appointmentServiceDefinition);

    @Transactional
    @Authorized({VIEW_APPOINTMENTS, MANAGE_APPOINTMENTS})
    List<Appointment> getAllFutureAppointmentsForServiceType(AppointmentServiceType appointmentServiceType);

    @Transactional
    @Authorized({VIEW_APPOINTMENTS, MANAGE_APPOINTMENTS})
    List<Appointment> getAppointmentsForService(AppointmentServiceDefinition appointmentServiceDefinition, Date startDate, Date endDate, List<AppointmentStatus> appointmentStatusList);

    /**
     * Returns non-voided appointments (excluding those on a voided service or service type) whose
     * startDateTime falls within [startDateTimeFrom, startDateTimeTo], optionally narrowed by status and by the
     * service / provider / location filters. Within a filter type the UUIDs combine with OR; across
     * filter types they combine with AND. Providers whose response is CANCELLED are not a match for
     * the provider filter. Backs the monthly summary counts.
     */
    @Transactional
    @Authorized({VIEW_APPOINTMENTS, MANAGE_APPOINTMENTS})
    List<Appointment> getFilteredAppointments(Date startDateTimeFrom, Date startDateTimeTo, List<AppointmentStatus> appointmentStatusList,
                                              List<String> serviceUuids, List<String> providerUuids, List<String> locationUuids);

    @Transactional
    @Authorized({VIEW_APPOINTMENTS, MANAGE_APPOINTMENTS})
    Appointment getAppointmentByUuid(String uuid);

    @Transactional
    @Authorized({MANAGE_APPOINTMENTS, MANAGE_OWN_APPOINTMENTS})
    void changeStatus(Appointment appointment, String status, Date onDate);

    @Transactional
    @Authorized({VIEW_APPOINTMENTS, MANAGE_APPOINTMENTS})
    List<Appointment> getAllAppointmentsInDateRange(Date startDate, Date endDate);

    @Transactional
    @Authorized({MANAGE_APPOINTMENTS, MANAGE_OWN_APPOINTMENTS})
    void undoStatusChange(Appointment appointment);

    @Transactional
    @Authorized({MANAGE_APPOINTMENTS, MANAGE_OWN_APPOINTMENTS})
    void updateAppointmentProviderResponse(AppointmentProvider appointmentProviderProvider);

    @Transactional
    @Authorized({MANAGE_APPOINTMENTS})
    Appointment reschedule(String originalAppointmentUuid, Appointment appointment, boolean retainAppointmentNumber);

    @Transactional
    @Authorized({MANAGE_APPOINTMENTS, MANAGE_OWN_APPOINTMENTS})
    void validate(Appointment appointment, List<AppointmentValidator> appointmentValidators);

    @Transactional
    @Authorized({VIEW_APPOINTMENTS, MANAGE_APPOINTMENTS})
    List<Appointment> search(AppointmentSearchRequest appointmentSearchRequest);

    @Transactional
    @Authorized({VIEW_APPOINTMENTS, MANAGE_APPOINTMENTS})
    List<Appointment> search(AppointmentSearchRequestModel searchQuery);

    @Authorized({VIEW_APPOINTMENTS, MANAGE_APPOINTMENTS})
    Map<Enum, List<Appointment>> getAppointmentConflicts(Appointment appointment);

    @Authorized({VIEW_APPOINTMENTS, MANAGE_APPOINTMENTS})
    Map<Enum, List<Appointment>> getAppointmentsConflicts(List<Appointment> appointments);

    /**
     * Note, this API is introduced to fix potential error of transaction not being  atomic.
     * Please see comments on the appointmentController.
     * Once we refactor the code, this method should be removed.
     * @param mapper
     * @return
     */
    @Transactional
    @Authorized({MANAGE_APPOINTMENTS, MANAGE_OWN_APPOINTMENTS})
    Appointment validateAndSave(Supplier<Appointment> mapper);

    @Transactional
    @Authorized({VIEW_APPOINTMENTS, MANAGE_APPOINTMENTS})
    List<Appointment> searchAppointmentsWithoutDates(AppointmentSearchRequestModel searchQuery);

    @Transactional
    @Authorized({MANAGE_APPOINTMENTS, MANAGE_OWN_APPOINTMENTS})
    List<Appointment> changeStatusForAppointments(List<String> appointmentUuids, AppointmentStatus toStatus);
}

