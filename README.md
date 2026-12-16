OpenMRS Module Appointments Backend
=================================
This repository acts as the back end for the **Bahmni Appointment Scheduling**.

## Packaging
```mvn clean package```

The output is the OMOD file:
```openmrs-module-appointments/omod/target/appointments-[VERSION].omod```
## Manual testing
To try a locally built OMOD in a bahmni-docker stack:
1. Build the OMOD with `./mvnw clean package -DskipTests`.
2. Use the `bahmni/openmrs:omrs-2.8-latest` image for the `openmrs` service. This module requires OpenMRS core 2.8.0 or later, and the default `.env` tags resolve to older cores.
3. Mount `omod/target/appointments-[VERSION].omod` into `/openmrs/data/modules/` of the `openmrs` container, using a compose override file kept outside this repository.
4. To use the Add Service admin page and create services, the logged-in user needs the `Appointments:FullAccess` role plus the `app:appointments:manageServices` privilege. The stack's default `superman` user may not hold them. Grant them to the user's role from the OpenMRS admin interface. `Appointments:FullAccess` covers the service API, but does not include `app:appointments:manageServices`, which the Add Service page checks. Then log in again. No container restart is needed. (Found while testing BAH-5336.)

## License

[MPL 2.0 w/ HD](http://openmrs.org/license/) © [OpenMRS Inc](http://www.openmrs.org/).

For further details, refer [OpenMRS License FAQ](https://wiki.openmrs.org/display/RES/OpenMRS+License+FAQ).