package org.openmrs.module.appointments.dao;

import java.util.Date;


import org.openmrs.module.appointments.model.Appointment;
import org.openmrs.module.appointments.model.AppointmentSearchRequestModel;
import org.openmrs.module.appointments.model.AppointmentServiceDefinition;
import org.openmrs.module.appointments.model.AppointmentServiceType;
import org.openmrs.module.appointments.model.AppointmentStatus;
import org.openmrs.module.appointments.model.AppointmentSearchRequest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface AppointmentDao {
    List<Appointment> getAllAppointments(Date forDate);

    /**
     * Same daily rule as {@link #getAllAppointments(Date)}, narrowed by the service / provider / location
     * filters used by {@link #getFilteredAppointments}.
     */
    List<Appointment> getAllAppointments(Date forDate, List<String> serviceUuids, List<String> providerUuids,
                                         List<String> locationUuids);
    List<Appointment> getAllAppointmentsReminder(String afterTime);

    @Transactional
    void save(Appointment appointment);

    List<Appointment> search(Appointment appointment);

    List<Appointment> search(AppointmentSearchRequestModel searchQuery);

    List<Appointment> getAllFutureAppointmentsForService(AppointmentServiceDefinition appointmentServiceDefinition);

    List<Appointment> getAllFutureAppointmentsForServiceType(AppointmentServiceType appointmentServiceType);

    List<Appointment> getAppointmentsForService(AppointmentServiceDefinition appointmentServiceDefinition, Date startDate, Date endDate, List<AppointmentStatus> appointmentStatusFilterList);

    /**
     * Returns non-voided appointments (with non-voided patients) whose startDateTime falls within
     * [startDateTimeFrom, startDateTimeTo], optionally narrowed by status and by the service / provider / location
     * filters. Within a filter type the values combine with OR; across filter types they combine
     * with AND. Providers whose response is CANCELLED are not considered a match for the provider
     * filter. Passing a non-empty filter list that matches nothing yields an empty result.
     */
    List<Appointment> getFilteredAppointments(Date startDateTimeFrom, Date startDateTimeTo, List<AppointmentStatus> appointmentStatusFilterList,
                                              List<String> serviceUuids, List<String> providerUuids, List<String> locationUuids);

	Appointment getAppointmentByUuid(String uuid);

    List<Appointment> getAllAppointmentsInDateRange(Date startDate, Date endDate);

    List<Appointment> search(AppointmentSearchRequest appointmentSearchRequest);

    List<Appointment> getAppointmentsForPatient(Integer patientId);

    List<Appointment> getAppointmentsWithoutDates(AppointmentSearchRequestModel searchQuery, Integer limit);

    List<Appointment> getAppointmentsByUuids(List<String> uuids);
}
