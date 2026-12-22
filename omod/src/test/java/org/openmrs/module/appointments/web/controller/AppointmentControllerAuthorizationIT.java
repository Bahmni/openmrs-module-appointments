package org.openmrs.module.appointments.web.controller;

import org.junit.Before;
import org.junit.Test;
import org.openmrs.api.APIAuthenticationException;
import org.openmrs.api.context.Context;
import org.openmrs.module.appointments.model.Appointment;
import org.openmrs.module.appointments.model.AppointmentProvider;
import org.openmrs.module.appointments.model.AppointmentProviderResponse;
import org.openmrs.module.appointments.model.AppointmentStatus;
import org.openmrs.module.appointments.service.AppointmentsService;
import org.openmrs.module.appointments.web.BaseIntegrationTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * A user who holds Manage Own Appointments but not Manage Appointments may only edit appointments that
 * belong to them. The decision has to be made on the appointment as it is stored, before the request is
 * applied to it.
 */
public class AppointmentControllerAuthorizationIT extends BaseIntegrationTest {

    private static final String MANAGE_OWN_ONLY_USER = "manage-own-only-user";

    // Appointment 9 belongs to provider 2222 (user provider-response-user), not to the user above
    private static final String OTHER_PROVIDERS_APPOINTMENT = "c36006e5-9fbb-4f20-8y6t-0ece245615a7";
    private static final String OTHER_PROVIDER = "2bdc3f7d-jh76-401a-84e9-5494dda83e8e";
    private static final String MANAGE_OWN_ONLY_USERS_PROVIDER = "d5b8f2a9-3c14-4e07-a6d1-9b0e7c3a5f84";
    private static final String MANAGE_OWN_ONLY_USERS_APPOINTMENT = "f1a2b3c4-5d6e-4f70-8a9b-0c1d2e3f4a50";

    @Autowired
    private AppointmentsService appointmentsService;

    @Before
    public void setUp() throws Exception {
        executeDataSet("appointmentTestData.xml");
        executeDataSet("manageOwnAppointmentsAuthorizationData.xml");
    }

    @Test
    public void shouldRefuseEditOfAnotherProvidersAppointmentWhenProviderListIsEmpty() throws Exception {
        Context.authenticate(MANAGE_OWN_ONLY_USER, "test");

        assertRefused(newPostRequest("/rest/v1/appointment",
                editRequestForOtherProvidersAppointment("changed by someone else", "")));

        assertOtherProvidersAppointmentIsUntouched();
    }

    @Test
    public void shouldRefuseEditOfAnotherProvidersAppointmentWhenOnlyTheCallerIsInTheProviderList() throws Exception {
        Context.authenticate(MANAGE_OWN_ONLY_USER, "test");

        assertRefused(newPostRequest("/rest/v1/appointment",
                editRequestForOtherProvidersAppointment("changed by someone else", provider(MANAGE_OWN_ONLY_USERS_PROVIDER))));

        assertOtherProvidersAppointmentIsUntouched();
    }

    @Test
    public void shouldRefuseEditOfAnotherProvidersAppointmentWhenTheOwnerStaysInTheProviderList() throws Exception {
        Context.authenticate(MANAGE_OWN_ONLY_USER, "test");

        assertRefused(newPostRequest("/rest/v1/appointment",
                editRequestForOtherProvidersAppointment("changed by someone else", provider(OTHER_PROVIDER))));

        assertOtherProvidersAppointmentIsUntouched();
    }

    @Test
    public void shouldAllowEditOfOwnAppointment() throws Exception {
        Context.authenticate(MANAGE_OWN_ONLY_USER, "test");
        String content = "{\"uuid\": \"" + MANAGE_OWN_ONLY_USERS_APPOINTMENT + "\"," +
                "\"patientUuid\": \"2c33920f-7aa6-uhy5-998a-60412d8ff7d5\"," +
                "\"serviceUuid\": \"c36006d4-9fbb-ki98-866b-0ece245615c1\"," +
                "\"startDateTime\": \"2107-07-16T12:00:00\"," +
                "\"endDateTime\": \"2107-07-16T13:00:00\"," +
                "\"providers\": [" + provider(MANAGE_OWN_ONLY_USERS_PROVIDER) + "]," +
                "\"comments\": \"edited by its own provider\"," +
                "\"appointmentKind\": \"Scheduled\"}";

        MockHttpServletResponse response = handle(newPostRequest("/rest/v1/appointment", content));

        assertEquals(200, response.getStatus());
        assertEquals("edited by its own provider",
                appointmentsService.getAppointmentByUuid(MANAGE_OWN_ONLY_USERS_APPOINTMENT).getComments());
    }

    @Test
    public void shouldAllowUserWithManageAppointmentsToEditAnyAppointment() throws Exception {
        // The test base class runs as an administrator, who holds Manage Appointments.
        // The same request that is refused above for the Manage-Own-only user is valid here.
        MockHttpServletResponse response = handle(newPostRequest("/rest/v1/appointment",
                editRequestForOtherProvidersAppointment("changed by a manager", "")));

        assertEquals(200, response.getStatus());
        Appointment appointment = appointmentsService.getAppointmentByUuid(OTHER_PROVIDERS_APPOINTMENT);
        assertEquals("changed by a manager", appointment.getComments());
    }

    private void assertRefused(MockHttpServletRequest request) throws Exception {
        try {
            handle(request);
            fail("Expected APIAuthenticationException");
        } catch (APIAuthenticationException e) {
            // expected: the controller rethrows it, and the global handler maps it to 403
        }
    }

    private String provider(String uuid) {
        return "{\"uuid\": \"" + uuid + "\", \"response\": \"ACCEPTED\", \"comments\": null}";
    }

    private String editRequestForOtherProvidersAppointment(String comments, String providersJson) {
        return "{\"uuid\": \"" + OTHER_PROVIDERS_APPOINTMENT + "\"," +
                "\"patientUuid\": \"2c33920f-7aa6-uhy5-998a-60412d8ff7d5\"," +
                "\"serviceUuid\": \"c36006d4-9fbb-ki98-866b-0ece245615c1\"," +
                "\"startDateTime\": \"2107-07-15T17:00:00\"," +
                "\"endDateTime\": \"2107-07-15T18:00:00\"," +
                "\"status\": \"Scheduled\"," +
                "\"providers\": [" + providersJson + "]," +
                "\"comments\": \"" + comments + "\"," +
                "\"appointmentKind\": \"Scheduled\"}";
    }

    private void assertOtherProvidersAppointmentIsUntouched() {
        Appointment appointment = appointmentsService.getAppointmentByUuid(OTHER_PROVIDERS_APPOINTMENT);
        assertNull(appointment.getComments());
        assertEquals(AppointmentStatus.Scheduled, appointment.getStatus());
        assertEquals(1, appointment.getProviders().size());
        AppointmentProvider owner = appointment.getProviders().iterator().next();
        assertEquals(OTHER_PROVIDER, owner.getProvider().getUuid());
        assertEquals(AppointmentProviderResponse.AWAITING, owner.getResponse());
        assertFalse(Boolean.TRUE.equals(owner.getVoided()));
        assertTrue(appointment.getProviders().stream()
                .noneMatch(p -> MANAGE_OWN_ONLY_USERS_PROVIDER.equals(p.getProvider().getUuid())));
    }
}
