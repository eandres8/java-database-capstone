# Java Project

## Description

This Spring Boot And Java application uses both MVC and REST controllers. Use Thymeleaf as templates for the Admin and Doctor dashboards, while REST APIs serve all other modules. The application interacts with two databases—MySQL (for patient, doctor, appointment, and admin data) and MongoDB (for prescriptions). All controllers route requests through a common service layer, which in turn delegates to the appropriate repositories. MySQL uses JPA entities while MongoDB uses document models.

## Steps for develop

1. User accesses AdminDashboard or Appointment pages.
2. The action is routed to the appropriate Thymeleaf or REST controller.
3. The controller calls the service layer for retrieve view data
4. Service layer implement for an abstract repository to call DB interface
5. DB show data from it and implement Model data
6. Service map data and transform it to show in view
7. User can now view data from DB 
