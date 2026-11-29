package org.openmrs.module.appointments.dao.impl;

import org.hibernate.SessionFactory;
import org.junit.Before;
import org.junit.Test;
import org.openmrs.Encounter;
import org.openmrs.api.EncounterService;
import org.openmrs.api.context.Context;
import org.openmrs.module.appointments.BaseIntegrationTest;
import org.openmrs.module.appointments.dao.AppointmentDao;
import org.openmrs.module.appointments.dao.AppointmentServiceDao;
import org.openmrs.module.appointments.model.*;
import org.openmrs.module.appointments.util.DateUtil;
import org.springframework.beans.factory.annotation.Autowired;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

import static org.junit.Assert.*;

public class AppointmentDaoImplIT extends BaseIntegrationTest {

    @Autowired
    AppointmentDao appointmentDao;

    @Autowired
    AppointmentServiceDao appointmentServiceDao;

    @Autowired
    EncounterService encounterService;

    @Autowired
    SessionFactory sessionFactory;

    @Before
    public void setUp() throws Exception {
        executeDataSet("appointmentTestData.xml");
    }

    @Test
    public void shouldGetAllNonVoidedAppointments() throws Exception {
        List<Appointment> allAppointmentServices = appointmentDao.getAllAppointments(null);
        assertEquals(13, allAppointmentServices.size());
    }

    @Test
    public void shouldGetAllNonVoidedAppointmentsForDate() throws Exception {
        Date forDate = DateUtil.convertToDate("2108-08-15T00:00:00.0Z", DateUtil.DateFormatType.UTC);
        List<Appointment> allAppointments = appointmentDao.getAllAppointments(forDate);
        assertEquals(3, allAppointments.size());
    }

    @Test
    public void shouldSaveAppointmentService() throws Exception {
        List<Appointment> allAppointments = appointmentDao.getAllAppointments(null);
        assertEquals(13, allAppointments.size());
        Appointment apt = new Appointment();
        apt.setPatient(allAppointments.get(0).getPatient());
        appointmentDao.save(apt);
        allAppointments = appointmentDao.getAllAppointments(null);
        assertEquals(14, allAppointments.size());
    }

    @Test
    public void shouldGetAllFutureAppointmentForTheGivenService() throws Exception {
        AppointmentServiceDefinition appointmentServiceDefinition = appointmentServiceDao.getAppointmentServiceByUuid("c36006e5-9fbb-4f20-866b-0ece245615a6");
        List<Appointment> allAppointments = appointmentDao.getAllFutureAppointmentsForService(appointmentServiceDefinition);
        assertNotNull(allAppointments);
        assertEquals(2, allAppointments.size());
        assertEquals("75504r42-3ca8-11e3-bf2b-0800271c1111", allAppointments.get(0).getUuid());
        assertEquals("75504r42-3ca8-11e3-bf2b-0800271c12222", allAppointments.get(1).getUuid());
    }

    @Test
    public void shouldGetAllNonVoidedAndNonCancelledFutureAppointmentFortheGivenServiceType() throws Exception {
        AppointmentServiceDefinition appointmentServiceDefinition = appointmentServiceDao.getAppointmentServiceByUuid("c36006e5-9fbb-4f20-866b-0ece245615a6");
        Set<AppointmentServiceType> serviceTypes = appointmentServiceDefinition.getServiceTypes();
        AppointmentServiceType appointmentServiceType = serviceTypes.iterator().next();
        List<Appointment> allFutureAppointmentsForServiceType = appointmentDao.getAllFutureAppointmentsForServiceType(appointmentServiceType);
        assertNotNull(allFutureAppointmentsForServiceType);
        assertEquals(3, allFutureAppointmentsForServiceType.size());
        assertEquals("75504r42-3ca8-11e3-bf2b-0800271c13346", allFutureAppointmentsForServiceType.get(0).getUuid());
    }

    @Test
    public void shouldGetAppointmentServicesInADateRange() throws ParseException {
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
        Date startDate = simpleDateFormat.parse("2017-08-08");
        Date endDate = simpleDateFormat.parse("2017-08-09");
        AppointmentServiceDefinition appointmentServiceDefinition = appointmentServiceDao.getAppointmentServiceByUuid("c36006e5-9fbb-4f20-866b-0ece245615a6");
        List<Appointment> appointmentsForService = appointmentDao.getAppointmentsForService(appointmentServiceDefinition, startDate, endDate, null);
        Iterator iterator = appointmentsForService.iterator();
        Appointment appointmentWithNonVoidedServiceType  = (Appointment) iterator.next();
        Appointment appointmentWithoutServiceType  = (Appointment) iterator.next();
        assertEquals(2, appointmentsForService.size());
        assertEquals("75504r42-3ca8-11e3-bf2b-0800271c13349", appointmentWithNonVoidedServiceType.getUuid());
        assertEquals(false, appointmentWithNonVoidedServiceType.getVoided());
        assertEquals("75504r42-3ca8-11e3-bf2b-0800271c13351", appointmentWithoutServiceType.getUuid());
        assertEquals(false, appointmentWithoutServiceType.getVoided());
    }

    @Test
    public void shouldFilterAppointmentsByStatus() throws ParseException {
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
        Date startDate = simpleDateFormat.parse("2017-08-08");
        Date endDate = simpleDateFormat.parse("2017-08-09");
        List<AppointmentStatus> appointmentStatusList = new ArrayList<>();
        appointmentStatusList.add(AppointmentStatus.Scheduled);
        AppointmentServiceDefinition appointmentServiceDefinition = appointmentServiceDao.getAppointmentServiceByUuid("c36006e5-9fbb-4f20-866b-0ece245615a6");
        List<Appointment> appointmentsForService = appointmentDao.getAppointmentsForService(appointmentServiceDefinition, startDate, endDate, appointmentStatusList);
        assertEquals(1, appointmentsForService.size());
        Iterator iterator = appointmentsForService.iterator();
        Appointment appointment1  = (Appointment) iterator.next();
        assertEquals(1, appointmentsForService.size());
        assertEquals("75504r42-3ca8-11e3-bf2b-0800271c13349", appointment1.getUuid());
        assertEquals(AppointmentStatus.Scheduled, appointment1.getStatus());
    }

    @Test
    public void shouldGetAppointmentByUuid() throws Exception {
        String appointmentUuid="75504r42-3ca8-11e3-bf2b-0800271c1b77";
        Appointment appointment = appointmentDao.getAppointmentByUuid(appointmentUuid);
        assertNotNull(appointment);
        assertEquals(appointmentUuid, appointment.getUuid());
    }

    @Test
    public void shouldGetReturnNullWhenAppointmentDoesNotExist() throws Exception {
        String appointmentUuid="75504r42-3ca8-11e3-bf2b-0800271c1b78";
        Appointment appointment = appointmentDao.getAppointmentByUuid(appointmentUuid);
        assertNull(appointment);
    }

    @Test
    public void shouldGetAppointmentsForGivenDateRange() throws Exception {
        Date from = DateUtil.convertToDate("2108-08-10T00:00:00.0Z", DateUtil.DateFormatType.UTC);
        Date to = DateUtil.convertToDate("2108-08-15T00:00:00.0Z", DateUtil.DateFormatType.UTC);
        List<Appointment> allAppointments = appointmentDao.getAllAppointmentsInDateRange(from, to);
        assertEquals(2, allAppointments.size());
    }

    @Test
    public void shouldGetAppointmentsBeforeCurrentDateWhenStartDateIsNotProvided() throws ParseException {
        Date to = DateUtil.convertToDate("2108-08-15T00:00:00.0Z", DateUtil.DateFormatType.UTC);
        List<Appointment> allAppointments = appointmentDao.getAllAppointmentsInDateRange(null, to);
        assertEquals(6, allAppointments.size());
    }

    @Test
    public void shouldGetAllNonVoidedAppointmentsWhenNoDateRangeIsProvided() throws Exception {
        List<Appointment> allAppointmentServices = appointmentDao.getAllAppointmentsInDateRange(null, null);
        assertEquals(13, allAppointmentServices.size());
    }

    @Test
    public void shouldSearchAppointmentsForAPatient() {
        List<Appointment> allAppointments = appointmentDao.getAllAppointments(null);
        Appointment appointment = new Appointment();
        appointment.setPatient(allAppointments.get(0).getPatient());
        appointment.setLocation(allAppointments.get(0).getLocation());
        appointment.setService(allAppointments.get(0).getService());
        appointment.setStatus(null);
        List<Appointment> searchedAppointmentList = appointmentDao.search(appointment);
        assertEquals(3, searchedAppointmentList.size());
    }

    @Test
    public void shouldFilterSearchByProvider() {
        List<Appointment> allAppointments = appointmentDao.getAllAppointments(null);
        Appointment appointmentWithProvider = allAppointments.stream()
                .filter(a -> a.getProviders() != null && !a.getProviders().isEmpty())
                .findFirst()
                .orElseThrow(() -> new AssertionError("Test data should have appointments with providers"));
        var provider = appointmentWithProvider.getProviders().iterator().next().getProvider();

        Appointment searchCriteria = new Appointment();
        searchCriteria.setProvider(provider);

        List<Appointment> searchedAppointments = appointmentDao.search(searchCriteria);

        assertFalse(searchedAppointments.isEmpty());
        assertTrue(searchedAppointments.stream().anyMatch(a -> a.getUuid().equals(appointmentWithProvider.getUuid())));
    }

    @Test
    public void shouldExcludeVoidedAppointmentsFromSearch() {
        Appointment appointmentServiceSample = appointmentDao.getAllAppointments(null).get(0);

        Appointment searchCriteria = new Appointment();
        searchCriteria.setPatient(appointmentServiceSample.getPatient());
        searchCriteria.setService(appointmentServiceSample.getService());

        List<Appointment> searchedAppointments = appointmentDao.search(searchCriteria);

        assertFalse(searchedAppointments.isEmpty());
        assertTrue(searchedAppointments.stream().noneMatch(a -> Boolean.TRUE.equals(a.getVoided())));
        assertTrue(searchedAppointments.stream().noneMatch(a -> a.getUuid().equals("75504r42-3ca8-11e3-bf2b-0800271c13344")));
    }

    @Test
    public void shouldReturnEmptyListWhenNoAppointmentMatchesSearchCriteria() {
        List<Appointment> allAppointments = appointmentDao.getAllAppointments(null);
        Appointment patientTwoAppointment = allAppointments.stream()
                .filter(a -> a.getPatient().getPatientId().equals(2))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Test data should have an appointment for patient 2"));
        Appointment appointmentWithLocation = allAppointments.get(0);

        Appointment searchCriteria = new Appointment();
        searchCriteria.setPatient(patientTwoAppointment.getPatient());
        searchCriteria.setLocation(appointmentWithLocation.getLocation());

        List<Appointment> searchedAppointments = appointmentDao.search(searchCriteria);

        assertTrue(searchedAppointments.isEmpty());
    }

    @Test
    public void shouldFilterSearchByStatus() {
        List<Appointment> allAppointments = appointmentDao.getAllAppointments(null);
        Appointment appointmentWithStatus = allAppointments.stream()
                .filter(a -> a.getStatus() == AppointmentStatus.Scheduled)
                .findFirst()
                .orElseThrow(() -> new AssertionError("Test data should have a Scheduled appointment"));

        Appointment searchCriteria = new Appointment();
        searchCriteria.setPatient(appointmentWithStatus.getPatient());
        searchCriteria.setStatus(AppointmentStatus.Scheduled);

        List<Appointment> searchedAppointments = appointmentDao.search(searchCriteria);

        assertFalse(searchedAppointments.isEmpty());
        assertTrue(searchedAppointments.stream().allMatch(a -> a.getStatus() == AppointmentStatus.Scheduled));
    }

    @Test
    public void shouldReturnAllAppointmentsBetweenGivenDatesWithoutLimiting() throws ParseException {
        AppointmentSearchRequest appointmentSearchRequest = new AppointmentSearchRequest();
        Date startDate = DateUtil.convertToDate("2108-08-10T18:30:00.0Z", DateUtil.DateFormatType.UTC);
        Date endDate = DateUtil.convertToDate("2108-08-16T18:29:59.0Z", DateUtil.DateFormatType.UTC);
        appointmentSearchRequest.setStartDate(startDate);
        appointmentSearchRequest.setEndDate(endDate);

        List<Appointment> appointments = appointmentDao.search(appointmentSearchRequest);

        assertEquals(6, appointments.size());
    }

    @Test
    public void shouldReturnLimitedAppointmentsIfEndDateIsNotPassed() throws Exception {
        AppointmentSearchRequest appointmentSearchRequest = new AppointmentSearchRequest();
        Date startDate = DateUtil.convertToDate("2000-08-10T18:30:00.0Z", DateUtil.DateFormatType.UTC);
        appointmentSearchRequest.setStartDate(startDate);

        List<Appointment> appointments = appointmentDao.search(appointmentSearchRequest);

        assertEquals(10, appointments.size());
    }

    @Test
    public void shouldReturnAllAppointmentsBetweenGivenDatesForLimit() throws ParseException {
        AppointmentSearchRequest appointmentSearchRequest = new AppointmentSearchRequest();
        Date startDate = DateUtil.convertToDate("2008-08-10T18:30:00.0Z", DateUtil.DateFormatType.UTC);
        Date endDate = DateUtil.convertToDate("2120-08-16T18:29:59.0Z", DateUtil.DateFormatType.UTC);
        appointmentSearchRequest.setStartDate(startDate);
        appointmentSearchRequest.setEndDate(endDate);
        appointmentSearchRequest.setLimit(2);

        List<Appointment> appointments = appointmentDao.search(appointmentSearchRequest);

        assertEquals(2, appointments.size());
    }

    @Test
    public void shouldReturnAllAppointmentsBetweenGivenDatesInSortedOrder() throws ParseException {
        AppointmentSearchRequest appointmentSearchRequest = new AppointmentSearchRequest();
        Date startDate = DateUtil.convertToDate("2008-08-10T18:30:00.0Z", DateUtil.DateFormatType.UTC);
        Date endDate = DateUtil.convertToDate("2120-08-16T18:29:59.0Z", DateUtil.DateFormatType.UTC);
        appointmentSearchRequest.setStartDate(startDate);
        appointmentSearchRequest.setEndDate(endDate);
        appointmentSearchRequest.setPatientUuid("75e04d42-3ca8-11e3-bf2b-0800271c1b78");

        List<Appointment> appointments = appointmentDao.search(appointmentSearchRequest);

        assertEquals(2, appointments.size());
        assertEquals(DateUtil.convertToDate("2108-08-08T13:00:00.0Z", DateUtil.DateFormatType.UTC)
                , appointments.get(0).getStartDateTime());
        assertEquals(DateUtil.convertToDate("2108-08-11T13:00:00.0Z", DateUtil.DateFormatType.UTC)
                , appointments.get(1).getStartDateTime());
    }

    @Test
    public void shouldReturnAppointmentsForPatientBetweenGivenDates() throws ParseException {
        AppointmentSearchRequest appointmentSearchRequest = new AppointmentSearchRequest();
        Date startDate = DateUtil.convertToDate("2108-08-10T18:30:00.0Z", DateUtil.DateFormatType.UTC);
        Date endDate = DateUtil.convertToDate("2108-08-16T18:29:59.0Z", DateUtil.DateFormatType.UTC);
        appointmentSearchRequest.setStartDate(startDate);
        appointmentSearchRequest.setEndDate(endDate);
        appointmentSearchRequest.setPatientUuid("75e04d42-3ca8-11e3-bf2b-0800271c1b78");

        List<Appointment> appointments = appointmentDao.search(appointmentSearchRequest);

        assertEquals(1, appointments.size());
    }

    @Test
    public void shouldReturnAppointmentsForProvider() {
        AppointmentSearchRequest appointmentSearchRequest = new AppointmentSearchRequest();
        appointmentSearchRequest.setProviderUuid("2d15071d-439d-44e8-9825-aa8e1a30d2a2");

        List<Appointment> appointments = appointmentDao.search(appointmentSearchRequest);

        assertEquals(1, appointments.size());
    }

    @Test
    public void shouldReturnAppointmentsForPatientBetweenGivenDatesForASpecificStatus() throws ParseException {
        AppointmentSearchRequest appointmentSearchRequest = new AppointmentSearchRequest();
        Date startDate = DateUtil.convertToDate("2108-08-10T18:30:00.0Z", DateUtil.DateFormatType.UTC);
        Date endDate = DateUtil.convertToDate("2108-08-16T18:29:59.0Z", DateUtil.DateFormatType.UTC);
        appointmentSearchRequest.setStartDate(startDate);
        appointmentSearchRequest.setEndDate(endDate);
        appointmentSearchRequest.setStatus(AppointmentStatus.Scheduled);

        List<Appointment> appointments = appointmentDao.search(appointmentSearchRequest);

        assertEquals(3, appointments.size());
    }

    @Test
    public void shouldReturnAllAppointmentsInNoGivenDates() throws ParseException {
        AppointmentSearchRequest appointmentSearchRequest = new AppointmentSearchRequest();

        List<Appointment> appointments = appointmentDao.search(appointmentSearchRequest);

        assertEquals(13, appointments.size());
    }

    @Test
    public void shouldReturnAllNonVoidedFutureAppointmentsOfPatient() {
        List<Appointment> appointments = appointmentDao.getAppointmentsForPatient(1001);
        assertEquals(5, appointments.size());
    }

    @Test
    public void shouldReturnEmptyListWhenPatientIsNull() {
        List<Appointment> appointments = appointmentDao.getAppointmentsForPatient(null);
        assertNotNull(appointments);
        assertEquals(0, appointments.size());
    }

    @Test
    public void testGetAllAppointments() {
        Date forDate = new Date();
        List<Appointment> appointments = appointmentDao.getAllAppointments(forDate);
        assertNotNull(appointments);
        assertEquals(0,appointments.size());
    }

    @Test
    public void testGetAllAppointmentsReminder() {
        String hours = "24";
        List<Appointment> result = appointmentDao.getAllAppointmentsReminder(hours);
        assertEquals(0, result.size());
    }

    @Test
    public void shouldGetAppointmentsReminderWithNullHours() {
        List<Appointment> result = appointmentDao.getAllAppointmentsReminder(null);
        assertNotNull(result);
        assertTrue(result.size() > 0);
        assertTrue(result.stream().noneMatch(apt -> apt.getStatus() == AppointmentStatus.Cancelled));
    }

    @Test
    public void shouldGetAppointmentsReminderWithSpecificHours() {
        String hours = "24";
        List<Appointment> result = appointmentDao.getAllAppointmentsReminder(hours);
        assertNotNull(result);
        assertTrue(result.stream().noneMatch(apt -> apt.getStatus() == AppointmentStatus.Cancelled));
    }

    @Test
    public void shouldExcludeCancelledAppointmentsFromReminder() {
        List<Appointment> allAppointments = appointmentDao.getAllAppointments(null);
        long cancelledCount = allAppointments.stream()
                .filter(apt -> apt.getStatus() == AppointmentStatus.Cancelled)
                .count();
        
        List<Appointment> reminderAppointments = appointmentDao.getAllAppointmentsReminder(null);
        
        assertEquals(0, reminderAppointments.stream()
                .filter(apt -> apt.getStatus() == AppointmentStatus.Cancelled)
                .count());
        
        if (cancelledCount > 0) {
            assertTrue(reminderAppointments.size() < allAppointments.size());
        }
    }

    @Test
    public void testSearch() {
        AppointmentSearchRequest appointmentSearchRequest = new AppointmentSearchRequest();
        appointmentSearchRequest.setStartDate(new Date());
        appointmentSearchRequest.setEndDate(new Date());
        List<Appointment> result = appointmentDao.search(appointmentSearchRequest);

        assertEquals(0, result.size());
    }

    @Test
    public void shouldReturnAppointmentsWithoutDates() {
        AppointmentSearchRequestModel searchQuery = new AppointmentSearchRequestModel();
        List<Appointment> appointments = appointmentDao.getAppointmentsWithoutDates(searchQuery, 20);
        assertNotNull(appointments);
        assertEquals(3, appointments.size());
    }

    @Test
    public void shouldReturnAppointmentsBasedOnAppointmentSearchRequestModelPatientAndLocation() {

        List<Appointment> allAppointments = appointmentDao.getAllAppointments(null);
        AppointmentSearchRequestModel searchQuery = new AppointmentSearchRequestModel();
        List<String> patientUuids=new ArrayList<>();
        patientUuids.add(allAppointments.get(0).getPatient().getUuid());
        List<String> locationUuids=new ArrayList<>();
        locationUuids.add(allAppointments.get(0).getLocation().getUuid());

        searchQuery.setPatientUuids(patientUuids);
        searchQuery.setLocationUuids(locationUuids);
        searchQuery.setStatus(null);

        List<Appointment> appointments = appointmentDao.search(searchQuery);

        assertNotNull(appointments);
        assertEquals(3, appointments.size());
    }

    @Test
    public void shouldReturnAppointmentsBasedOnAppointmentSearchRequestModelServiceAndServiceType() {

        List<Appointment> allAppointments = appointmentDao.getAllAppointments(null);
        AppointmentSearchRequestModel searchQuery = new AppointmentSearchRequestModel();
        List<String> serviceUuids=new ArrayList<>();
        serviceUuids.add(allAppointments.get(0).getService().getUuid());
        List<String> serviceTypeUuids=new ArrayList<>();
        serviceTypeUuids.add(allAppointments.get(0).getServiceType().getUuid());

        searchQuery.setServiceUuids(serviceUuids);
        searchQuery.setServiceTypeUuids(serviceTypeUuids);
        searchQuery.setStatus(null);

        List<Appointment> appointments = appointmentDao.search(searchQuery);

        assertNotNull(appointments);
        assertEquals(2, appointments.size());
    }

    @Test
    public void shouldReturnAppointmentsBasedOnAppointmentSearchRequestModelPriority() {

        List<Appointment> allAppointments = appointmentDao.getAllAppointments(null);
        AppointmentSearchRequestModel searchQuery = new AppointmentSearchRequestModel();
        List<String> priorities=new ArrayList<>();
        priorities.add("AsNeeded");

        searchQuery.setPriorities(priorities);
        searchQuery.setStatus(null);

        List<Appointment> appointments = appointmentDao.search(searchQuery);

        assertNotNull(appointments);
        assertEquals(1, appointments.size());
    }

    @Test
    public void shouldReturnEmptyAppointmentsBasedOnAppointmentSearchRequestModelProviderWhenNoAppointmentsAreAssignedToProvider() {

        AppointmentSearchRequestModel searchQuery = new AppointmentSearchRequestModel();
        List<String> providerUuids=new ArrayList<>();
        providerUuids.add(UUID.randomUUID().toString());

        searchQuery.setProviderUuids(providerUuids);
        searchQuery.setStatus(null);

        List<Appointment> appointments = appointmentDao.search(searchQuery);

        assertNotNull(appointments);
        assertEquals(0, appointments.size());
    }

    @Test
    public void shouldGetAppointmentsByUuids() {
        List<String> uuids = Arrays.asList(
            "75504r42-3ca8-11e3-bf2b-0800271c1b77",
            "75504r42-3ca8-11e3-bf2b-0800271c1111"
        );
        
        List<Appointment> appointments = appointmentDao.getAppointmentsByUuids(uuids);
        
        assertNotNull(appointments);
        assertEquals(2, appointments.size());
        assertTrue(appointments.stream().anyMatch(a -> a.getUuid().equals("75504r42-3ca8-11e3-bf2b-0800271c1b77")));
        assertTrue(appointments.stream().anyMatch(a -> a.getUuid().equals("75504r42-3ca8-11e3-bf2b-0800271c1111")));
    }

    @Test
    public void shouldReturnEmptyListWhenGetAppointmentsByUuidsCalledWithEmptyList() {
        List<String> uuids = new ArrayList<>();
        
        List<Appointment> appointments = appointmentDao.getAppointmentsByUuids(uuids);
        
        assertNotNull(appointments);
        assertEquals(0, appointments.size());
    }

    @Test
    public void shouldReturnEmptyListWhenGetAppointmentsByUuidsCalledWithNull() {
        List<Appointment> appointments = appointmentDao.getAppointmentsByUuids(null);
        
        assertNotNull(appointments);
        assertEquals(0, appointments.size());
    }

    @Test
    public void shouldReturnOnlyValidAppointmentsWhenGetAppointmentsByUuidsCalledWithMixedValidAndInvalidUuids() {
        List<String> uuids = Arrays.asList(
            "75504r42-3ca8-11e3-bf2b-0800271c1b77",
            "invalid-uuid-does-not-exist",
            "75504r42-3ca8-11e3-bf2b-0800271c1111"
        );

        List<Appointment> appointments = appointmentDao.getAppointmentsByUuids(uuids);

        assertNotNull(appointments);
        assertEquals(2, appointments.size());
        assertTrue(appointments.stream().anyMatch(a -> a.getUuid().equals("75504r42-3ca8-11e3-bf2b-0800271c1b77")));
        assertTrue(appointments.stream().anyMatch(a -> a.getUuid().equals("75504r42-3ca8-11e3-bf2b-0800271c1111")));
    }

    @Test
    public void shouldReturnAppointmentsBasedOnAppointmentSearchRequestModelWithStatus() {
        AppointmentSearchRequestModel searchQuery = new AppointmentSearchRequestModel();
        searchQuery.setStatus("Scheduled");

        List<Appointment> appointments = appointmentDao.search(searchQuery);

        assertNotNull(appointments);
        assertTrue(appointments.size() > 0);
        assertTrue(appointments.stream().allMatch(a -> a.getStatus() == AppointmentStatus.Scheduled));
    }

    @Test
    public void shouldReturnAllNonVoidedPatientsAppointmentsWhenSearchQueryIsNull() {
        List<Appointment> appointments = appointmentDao.search((AppointmentSearchRequestModel) null);

        assertNotNull(appointments);
        // This method filters out appointments with voided patients
        assertEquals(11, appointments.size());
    }

    @Test
    public void shouldReturnAppointmentsBasedOnAppointmentSearchRequestModelWithProviderUuids() {
        List<Appointment> allAppointments = appointmentDao.getAllAppointments(null);
        Appointment appointmentWithProvider = allAppointments.stream()
            .filter(a -> a.getProviders() != null && !a.getProviders().isEmpty())
            .findFirst()
            .orElse(null);

        assertNotNull("Test data should have appointments with providers", appointmentWithProvider);

        String providerUuid = appointmentWithProvider.getProviders().iterator().next().getProvider().getUuid();

        AppointmentSearchRequestModel searchQuery = new AppointmentSearchRequestModel();
        List<String> providerUuids = new ArrayList<>();
        providerUuids.add(providerUuid);
        searchQuery.setProviderUuids(providerUuids);

        List<Appointment> appointments = appointmentDao.search(searchQuery);

        assertNotNull(appointments);
        assertTrue(appointments.size() > 0);
    }

    @Test
    public void shouldReturnAppointmentsWithoutDatesWithNullLimit() {
        AppointmentSearchRequestModel searchQuery = new AppointmentSearchRequestModel();

        List<Appointment> appointments = appointmentDao.getAppointmentsWithoutDates(searchQuery, null);

        assertNotNull(appointments);
        assertEquals(3, appointments.size());
        assertTrue(appointments.stream().allMatch(a -> a.getStartDateTime() == null && a.getEndDateTime() == null));
    }

    @Test
    public void shouldReturnLimitedAppointmentsWithoutDates() {
        AppointmentSearchRequestModel searchQuery = new AppointmentSearchRequestModel();

        List<Appointment> appointments = appointmentDao.getAppointmentsWithoutDates(searchQuery, 2);

        assertNotNull(appointments);
        assertEquals(2, appointments.size());
        assertTrue(appointments.stream().allMatch(a -> a.getStartDateTime() == null && a.getEndDateTime() == null));
    }

    @Test
    public void shouldReturnAppointmentsWithoutDatesOrderedByDateCreated() {
        AppointmentSearchRequestModel searchQuery = new AppointmentSearchRequestModel();

        List<Appointment> appointments = appointmentDao.getAppointmentsWithoutDates(searchQuery, null);

        assertNotNull(appointments);
        assertTrue(appointments.size() > 1);

        for (int i = 0; i < appointments.size() - 1; i++) {
            Date currentDate = appointments.get(i).getDateCreated();
            Date nextDate = appointments.get(i + 1).getDateCreated();
            assertTrue("Appointments should be ordered by dateCreated ascending",
                currentDate.compareTo(nextDate) <= 0);
        }
    }

    @Test
    public void shouldReturnAppointmentsAfterStartDateWhenEndDateIsNotProvided() throws ParseException {
        Date from = DateUtil.convertToDate("2108-08-16T00:00:00.0Z", DateUtil.DateFormatType.UTC);
        List<Appointment> allAppointments = appointmentDao.getAllAppointmentsInDateRange(from, null);

        assertNotNull(allAppointments);
        assertTrue(allAppointments.size() > 0);
        assertTrue(allAppointments.stream().allMatch(a -> a.getStartDateTime().compareTo(from) >= 0));
    }

    // ---- getFilteredAppointments (shared service/provider/location filter) ----

    private static final String SVC_A = "f11e0000-0000-0000-0000-00000000svcA";
    private static final String SVC_B = "f11e0000-0000-0000-0000-00000000svcB";
    private static final String LOC_A = "f11e0000-0000-0000-0000-00000000locA";
    private static final String LOC_B = "f11e0000-0000-0000-0000-00000000locB";
    private static final String PROV_A = "f11e0000-0000-0000-0000-0000000provA";
    private static final String PROV_B = "f11e0000-0000-0000-0000-0000000provB";

    private static final List<AppointmentStatus> SUMMARY_STATUSES = Arrays.asList(
            AppointmentStatus.Requested, AppointmentStatus.Completed, AppointmentStatus.Scheduled,
            AppointmentStatus.CheckedIn, AppointmentStatus.Missed);

    private Date day(String yyyyMMdd) throws ParseException {
        return new SimpleDateFormat("yyyy-MM-dd").parse(yyyyMMdd);
    }

    private Set<String> uuids(List<Appointment> appointments) {
        return appointments.stream().map(Appointment::getUuid).collect(java.util.stream.Collectors.toSet());
    }

    @Test
    public void shouldReturnAllAppointmentsInRangeWhenNoFiltersGiven() throws Exception {
        executeDataSet("filteredAppointmentsTestData.xml");
        List<Appointment> result = appointmentDao.getFilteredAppointments(day("2099-06-15"), day("2099-06-16"), null, null, null, null);
        assertEquals(7, result.size());
    }

    @Test
    public void shouldApplySummaryStatusFilter() throws Exception {
        executeDataSet("filteredAppointmentsTestData.xml");
        // 407 is Cancelled and must be excluded by the five summary statuses.
        List<Appointment> result = appointmentDao.getFilteredAppointments(day("2099-06-15"), day("2099-06-16"), SUMMARY_STATUSES, null, null, null);
        assertEquals(6, result.size());
        assertFalse(uuids(result).contains("f11e0000-0000-0000-0000-00000000a407"));
    }

    @Test
    public void shouldFilterByServiceUuids() throws Exception {
        executeDataSet("filteredAppointmentsTestData.xml");
        List<Appointment> result = appointmentDao.getFilteredAppointments(day("2099-06-15"), day("2099-06-16"), null,
                Collections.singletonList(SVC_A), null, null);
        assertEquals(5, result.size());
    }

    @Test
    public void shouldFilterByProviderUuidsExcludingCancelledResponse() throws Exception {
        executeDataSet("filteredAppointmentsTestData.xml");
        // provA matches 401, 403, 406; 405 has provA but response CANCELLED and must be excluded.
        List<Appointment> result = appointmentDao.getFilteredAppointments(day("2099-06-15"), day("2099-06-16"), null,
                null, Collections.singletonList(PROV_A), null);
        assertEquals(3, result.size());
        assertFalse(uuids(result).contains("f11e0000-0000-0000-0000-00000000a405"));
    }

    @Test
    public void shouldNotDuplicateAppointmentWithMultipleMatchingProviders() throws Exception {
        executeDataSet("filteredAppointmentsTestData.xml");
        // 406 has both provA and provB; it must appear exactly once.
        List<Appointment> result = appointmentDao.getFilteredAppointments(day("2099-06-15"), day("2099-06-16"), null,
                null, Arrays.asList(PROV_A, PROV_B), null);
        assertEquals(4, result.size());
        assertEquals(4, uuids(result).size());
    }

    @Test
    public void searchShouldExcludeAppointmentsWhereProviderResponseIsCancelled() throws Exception {
        executeDataSet("filteredAppointmentsTestData.xml");
        AppointmentSearchRequestModel searchQuery = new AppointmentSearchRequestModel();
        searchQuery.setProviderUuids(Collections.singletonList(PROV_A));

        // provA is on 401, 403 and 406; on 405 provA was removed (response CANCELLED).
        List<Appointment> result = appointmentDao.search(searchQuery);

        assertEquals(new java.util.HashSet<>(Arrays.asList(
                "f11e0000-0000-0000-0000-00000000a401", "f11e0000-0000-0000-0000-00000000a403",
                "f11e0000-0000-0000-0000-00000000a406")), uuids(result));
    }

    @Test
    public void searchShouldNotDuplicateAppointmentWithMultipleMatchingProviders() throws Exception {
        executeDataSet("filteredAppointmentsTestData.xml");
        AppointmentSearchRequestModel searchQuery = new AppointmentSearchRequestModel();
        searchQuery.setProviderUuids(Arrays.asList(PROV_A, PROV_B));

        // 406 has both provA and provB; it must appear exactly once.
        List<Appointment> result = appointmentDao.search(searchQuery);

        assertEquals(4, result.size());
        assertEquals(4, uuids(result).size());
    }

    @Test
    public void searchShouldFilterByServiceUuids() throws Exception {
        executeDataSet("filteredAppointmentsTestData.xml");
        AppointmentSearchRequestModel searchQuery = new AppointmentSearchRequestModel();
        searchQuery.setServiceUuids(Collections.singletonList(SVC_B));

        List<Appointment> result = appointmentDao.search(searchQuery);

        assertEquals(new java.util.HashSet<>(Arrays.asList(
                "f11e0000-0000-0000-0000-00000000a403", "f11e0000-0000-0000-0000-00000000a404")), uuids(result));
    }

    @Test
    public void shouldFilterByLocationUuids() throws Exception {
        executeDataSet("filteredAppointmentsTestData.xml");
        List<Appointment> result = appointmentDao.getFilteredAppointments(day("2099-06-15"), day("2099-06-16"), null,
                null, null, Collections.singletonList(LOC_A));
        assertEquals(5, result.size());
    }

    @Test
    public void shouldCombineFiltersWithAnd() throws Exception {
        executeDataSet("filteredAppointmentsTestData.xml");
        // svcA AND locA AND provA(non-cancelled) -> 401 and 406 only.
        List<Appointment> result = appointmentDao.getFilteredAppointments(day("2099-06-15"), day("2099-06-16"), null,
                Collections.singletonList(SVC_A), Collections.singletonList(PROV_A), Collections.singletonList(LOC_A));
        assertEquals(2, result.size());
        assertEquals(new java.util.HashSet<>(Arrays.asList(
                "f11e0000-0000-0000-0000-00000000a401", "f11e0000-0000-0000-0000-00000000a406")), uuids(result));
    }

    @Test
    public void shouldCombineMultipleValuesWithinServiceFilterUsingOr() throws Exception {
        executeDataSet("filteredAppointmentsTestData.xml");
        List<Appointment> result = appointmentDao.getFilteredAppointments(day("2099-06-15"), day("2099-06-16"), null,
                Arrays.asList(SVC_A, SVC_B), null, null);
        assertEquals(7, result.size());
    }

    @Test
    public void shouldReturnEmptyForUnknownUuid() throws Exception {
        executeDataSet("filteredAppointmentsTestData.xml");
        List<Appointment> result = appointmentDao.getFilteredAppointments(day("2099-06-15"), day("2099-06-16"), null,
                Collections.singletonList("no-such-service-uuid"), null, null);
        assertTrue(result.isEmpty());
    }

    @Test
    public void shouldRestrictToSingleDayRange() throws Exception {
        executeDataSet("filteredAppointmentsTestData.xml");
        // 408 is on 2099-06-16 and must be excluded from the single-day window.
        List<Appointment> result = appointmentDao.getFilteredAppointments(day("2099-06-15"), day("2099-06-16"), null, null, null, null);
        assertEquals(7, result.size());
        assertFalse(uuids(result).contains("f11e0000-0000-0000-0000-00000000a408"));
    }

    @Test
    public void shouldReturnAppointmentsAcrossAMonthRange() throws Exception {
        executeDataSet("filteredAppointmentsTestData.xml");
        List<Appointment> result = appointmentDao.getFilteredAppointments(day("2099-06-01"), day("2099-06-30"), null, null, null, null);
        assertEquals(8, result.size());
        assertTrue(uuids(result).contains("f11e0000-0000-0000-0000-00000000a408"));
    }

    @Test
    public void dailyListShouldApplySameDayRuleWithAndWithoutFilters() throws Exception {
        executeDataSet("filteredAppointmentsTestData.xml");
        // 409 runs past midnight into 2099-07-11; 410 is the same-day control. Adding a filter must not
        // bring back the overnight appointment that the unfiltered list leaves out.
        Set<String> expected = Collections.singleton("f11e0000-0000-0000-0000-00000000a410");

        assertEquals(expected, uuids(appointmentDao.getAllAppointments(day("2099-07-10"))));
        assertEquals(expected, uuids(appointmentDao.getAllAppointments(day("2099-07-10"),
                Collections.singletonList(SVC_A), Collections.emptyList(), Collections.singletonList(LOC_A))));
    }

    @Test
    public void dailyListShouldApplyServiceProviderAndLocationFilters() throws Exception {
        executeDataSet("filteredAppointmentsTestData.xml");
        Date day = day("2099-06-15");
        assertEquals(new java.util.HashSet<>(Arrays.asList(
                "f11e0000-0000-0000-0000-00000000a403", "f11e0000-0000-0000-0000-00000000a404")),
                uuids(appointmentDao.getAllAppointments(day, Collections.singletonList(SVC_B), null, null)));
        assertEquals(new java.util.HashSet<>(Arrays.asList(
                "f11e0000-0000-0000-0000-00000000a401", "f11e0000-0000-0000-0000-00000000a403",
                "f11e0000-0000-0000-0000-00000000a406")),
                uuids(appointmentDao.getAllAppointments(day, null, Collections.singletonList(PROV_A), null)));
        assertEquals(new java.util.HashSet<>(Arrays.asList(
                "f11e0000-0000-0000-0000-00000000a402", "f11e0000-0000-0000-0000-00000000a404")),
                uuids(appointmentDao.getAllAppointments(day, null, null, Collections.singletonList(LOC_B))));
    }

    @Test
    public void summaryCountForADayShouldMatchDailyListSizeForSameFilters() throws Exception {
        executeDataSet("filteredAppointmentsTestData.xml");
        List<String> serviceUuids = Collections.singletonList(SVC_A);
        List<String> locationUuids = Collections.singletonList(LOC_A);

        // Grouping the summary query's results by start day must give the same count as querying that day alone.
        List<Appointment> dailyList = appointmentDao.getFilteredAppointments(
                day("2099-06-15"), day("2099-06-16"), SUMMARY_STATUSES, serviceUuids, null, locationUuids);

        Map<java.util.Date, List<Appointment>> groupedByDay = dailyList.stream()
                .collect(java.util.stream.Collectors.groupingBy(Appointment::getDateFromStartDateTime));
        int summaryCountForDay = groupedByDay.getOrDefault(day("2099-06-15"), Collections.emptyList()).size();

        assertEquals(dailyList.size(), summaryCountForDay);
        // svcA + locA with the five summary statuses -> 401, 405, 406 (407 is Cancelled, excluded).
        assertEquals(3, dailyList.size());
    }
}
