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
import static org.junit.Assert.fail;

/**
 * The recurring-appointment endpoints reach the mapper through a different path than the single
 * appointment endpoints, so they need their own authorization. A user without Manage Appointments
 * must not be able to create, edit or change the status of a series that belongs to someone else,
 * and a user with no Manage privilege at all must not be able to do it at all.
 */
public class RecurringAppointmentsControllerAuthorizationIT extends BaseIntegrationTest {

    private static final String VIEW_ONLY_USER = "view-only-user";
    private static final String MANAGE_OWN_ONLY_USER = "manage-own-only-user";

    // Series 30/31 belong to provider 2222 (user provider-response-user), not to either user above
    private static final String OTHER_PROVIDERS_SERIES = "a1b2c3d4-0001-4000-8000-000000000030";
    private static final String OTHER_PROVIDER = "2bdc3f7d-jh76-401a-84e9-5494dda83e8e";

    // Series 40/41 belong to provider 2223, the Manage-Own-only user
    private static final String MANAGE_OWN_ONLY_USERS_SERIES = "a1b2c3d4-0002-4000-8000-000000000040";

    // Patient 1001 from appointmentTestData.xml. Deliberately not patient 1: person 1 is the admin
    // user's person in OpenMRS's initialInMemoryTestDataSet.xml, so once another test in this class
    // has loaded the admin user, resolving patient 1 throws a Hibernate WrongClassException
    // (Person is not a Patient) instead of reaching the authorization check under test.
    private static final String PATIENT = "0e5a1d28-8e67-4a5b-9c3d-2f1a4b5c6d01";

    @Autowired
    private AppointmentsService appointmentsService;

    @Before
    public void setUp() throws Exception {
        executeDataSet("appointmentTestData.xml");
        executeDataSet("manageOwnAppointmentsAuthorizationData.xml");
        executeDataSet("recurringAppointmentsAuthorizationData.xml");
        Context.getAdministrationService().setGlobalProperty("disableDefaultAppointmentValidations", "false");
    }

    @Test
    public void shouldRefuseChangeStatusOfAnotherProvidersSeriesForAViewOnlyUser() throws Exception {
        Context.authenticate(VIEW_ONLY_USER, "test");

        assertRefused(newPostRequest(
                "/rest/v1/recurring-appointments/" + OTHER_PROVIDERS_SERIES + "/changeStatus",
                "{\"toStatus\": \"Cancelled\", \"timeZone\": \"Asia/Calcutta\"}"));

        assertOtherProvidersSeriesIsUntouched();
    }

    @Test
    public void shouldRefuseEditOfAnotherProvidersSeriesForAViewOnlyUserWhenApplyForAllIsTrue() throws Exception {
        Context.authenticate(VIEW_ONLY_USER, "test");

        assertRefused(newPutRequest(
                "/rest/v1/recurring-appointments/" + OTHER_PROVIDERS_SERIES,
                editRequestForOtherProvidersSeries(true)));

        assertOtherProvidersSeriesIsUntouched();
    }

    @Test
    public void shouldRefuseEditOfAnotherProvidersSeriesForAViewOnlyUserWhenApplyForAllIsFalse() throws Exception {
        Context.authenticate(VIEW_ONLY_USER, "test");

        assertRefused(newPutRequest(
                "/rest/v1/recurring-appointments/" + OTHER_PROVIDERS_SERIES,
                editRequestForOtherProvidersSeries(false)));

        assertOtherProvidersSeriesIsUntouched();
    }

    @Test
    public void shouldRefuseCreateOfASeriesForAViewOnlyUser() throws Exception {
        Context.authenticate(VIEW_ONLY_USER, "test");

        assertRefused(newPostRequest("/rest/v1/recurring-appointments", createRequest()));

    }

    @Test
    public void shouldRefuseChangeStatusOfAnotherProvidersSeriesForAManageOwnOnlyUser() throws Exception {
        Context.authenticate(MANAGE_OWN_ONLY_USER, "test");

        assertRefused(newPostRequest(
                "/rest/v1/recurring-appointments/" + OTHER_PROVIDERS_SERIES + "/changeStatus",
                "{\"toStatus\": \"Cancelled\", \"timeZone\": \"Asia/Calcutta\"}"));

        assertOtherProvidersSeriesIsUntouched();
    }

    @Test
    public void shouldRefuseEditOfAnotherProvidersSeriesForAManageOwnOnlyUser() throws Exception {
        Context.authenticate(MANAGE_OWN_ONLY_USER, "test");

        assertRefused(newPutRequest(
                "/rest/v1/recurring-appointments/" + OTHER_PROVIDERS_SERIES,
                editRequestForOtherProvidersSeries(true)));

        assertOtherProvidersSeriesIsUntouched();
    }

    @Test
    public void shouldAllowChangeStatusOfOwnSeriesForAManageOwnOnlyUser() throws Exception {
        Context.authenticate(MANAGE_OWN_ONLY_USER, "test");

        MockHttpServletResponse response = handle(newPostRequest(
                "/rest/v1/recurring-appointments/" + MANAGE_OWN_ONLY_USERS_SERIES + "/changeStatus",
                "{\"toStatus\": \"Cancelled\", \"timeZone\": \"Asia/Calcutta\"}"));

        assertEquals(200, response.getStatus());
        assertEquals(AppointmentStatus.Cancelled,
                appointmentsService.getAppointmentByUuid(MANAGE_OWN_ONLY_USERS_SERIES).getStatus());
    }

    @Test
    public void shouldAllowEditOfOwnSeriesForAManageOwnOnlyUser() throws Exception {
        Context.authenticate(MANAGE_OWN_ONLY_USER, "test");

        MockHttpServletResponse response = handle(newPutRequest(
                "/rest/v1/recurring-appointments/" + MANAGE_OWN_ONLY_USERS_SERIES,
                editRequestForOwnSeries(true)));

        assertEquals(200, response.getStatus());
    }

    @Test
    public void shouldAllowChangeStatusForAUserWithManageAppointments() throws Exception {
        // The test base class runs as an administrator, who holds Manage Appointments.
        // The same request that is refused above for the other two users is valid here.
        MockHttpServletResponse response = handle(newPostRequest(
                "/rest/v1/recurring-appointments/" + OTHER_PROVIDERS_SERIES + "/changeStatus",
                "{\"toStatus\": \"Cancelled\", \"timeZone\": \"Asia/Calcutta\"}"));

        assertEquals(200, response.getStatus());
        assertEquals(AppointmentStatus.Cancelled,
                appointmentsService.getAppointmentByUuid(OTHER_PROVIDERS_SERIES).getStatus());
    }

    private void assertRefused(MockHttpServletRequest request) throws Exception {
        try {
            handle(request);
            fail("Expected APIAuthenticationException");
        } catch (APIAuthenticationException e) {
            // expected: the controller rethrows it, and the global handler maps it to 403
        }
    }

    private String editRequestForOtherProvidersSeries(boolean applyForAll) {
        return editRequest(OTHER_PROVIDERS_SERIES, "2107-08-01T10:30:00", applyForAll);
    }

    private String editRequestForOwnSeries(boolean applyForAll) {
        return editRequest(MANAGE_OWN_ONLY_USERS_SERIES, "2107-09-01T10:30:00", applyForAll);
    }

    private String editRequest(String seriesUuid, String startDateTime, boolean applyForAll) {
        return "{\"appointmentRequest\": {" +
                "\"uuid\": \"" + seriesUuid + "\"," +
                "\"patientUuid\": \"" + PATIENT + "\"," +
                "\"serviceUuid\": \"c36006d4-9fbb-4f20-866b-0ece245615c1\"," +
                "\"startDateTime\": \"" + startDateTime + "\"," +
                "\"endDateTime\": \"" + startDateTime + "\"," +
                "\"comments\": \"changed by someone else\"," +
                "\"appointmentKind\": \"Scheduled\"," +
                "\"providers\": []}," +
                "\"applyForAll\": " + applyForAll + "," +
                "\"timeZone\": \"Asia/Calcutta\"," +
                "\"recurringPattern\": {" +
                "\"frequency\": 2," +
                "\"period\": 1," +
                "\"daysOfWeek\": []," +
                "\"type\": \"Day\"}}";
    }

    private String createRequest() {
        return "{\"appointmentRequest\": {" +
                "\"appointmentNumber\": \"1\"," +
                "\"patientUuid\": \"" + PATIENT + "\"," +
                "\"serviceUuid\": \"c36006d4-9fbb-4f20-866b-0ece245615c1\"," +
                "\"startDateTime\": \"2107-10-01T09:00:00\"," +
                "\"endDateTime\": \"2107-10-01T09:30:00\"," +
                "\"appointmentKind\": \"Scheduled\"," +
                "\"providers\": []}," +
                "\"recurringPattern\": {" +
                "\"frequency\": 2," +
                "\"period\": 2," +
                "\"daysOfWeek\": []," +
                "\"endDate\": \"\"," +
                "\"type\": \"Day\"}}";
    }

    private void assertOtherProvidersSeriesIsUntouched() {
        Appointment appointment = appointmentsService.getAppointmentByUuid(OTHER_PROVIDERS_SERIES);
        assertNull(appointment.getComments());
        assertEquals(AppointmentStatus.Scheduled, appointment.getStatus());
        assertEquals(1, appointment.getProviders().size());
        AppointmentProvider owner = appointment.getProviders().iterator().next();
        assertEquals(OTHER_PROVIDER, owner.getProvider().getUuid());
        assertEquals(AppointmentProviderResponse.ACCEPTED, owner.getResponse());
        assertFalse(Boolean.TRUE.equals(owner.getVoided()));
    }
}
