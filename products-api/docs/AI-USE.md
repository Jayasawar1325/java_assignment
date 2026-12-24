## Personal Review

I used ChatGPT throughout Tutorial 9 to help me understand the requirements, update my Swagger documentation and prepare the UML diagrams. I also used it to help me organise my architecture notes and draft this review.

One of the things I understood better during this tutorial was the importance of separating responsibilities between different layers of an application. Adding CustomerService and GreetingService helped me understand why controllers should focus on handling HTTP requests while services handle the application logic.

I encountered a few problems while completing this tutorial. Initially, Swagger was not displaying the updated endpoint summaries. I also experienced a Maven build failure caused by an extra character in my pom.xml file and a port conflict when running the application. With AI assistance, I identified and resolved these issues.

After correcting the configuration, I successfully ran the Maven clean install command and received a BUILD SUCCESS result. I also checked the updated Swagger documentation and confirmed that the endpoint summaries and documented response codes were displayed correctly. I tested the POST /products endpoint and successfully created a new digital product, receiving a 201 Created response with an automatically generated ID.

Creating the UML diagrams also helped me understand how a request moves through the controller, service and repository layers before returning a response to the client.

Overall, this tutorial helped me become more confident in debugging errors, documenting REST APIs and understanding the structure of a Spring Boot application. I found AI particularly useful when troubleshooting problems and understanding why certain changes were necessary.