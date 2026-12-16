# put_io_SortingMadness
Aplikacja służąca do sortowania zbiorów danych różnymi algorytmami. Ma pomóc użytkownikowi w ocenie, która metoda może się najlepiej sprawdzić w konkretnych przypadkach oraz, oczywiście, w uporządkowaniu danych. Dane liczbowe są sortowane standardowo, natomiast tekstowe - leksykograficznie. Należy zaimplementować co najmniej 6 różnych metod sortowania. Aplikacja będzie dostępna poprzez GUI, a także jako zdalne API, dzięki czemu można zintegrować z istniejącymi narzędziami.

## Build, Test, and Run

Prerequisites: **Java 11** and **Maven**.

### Build
Compile the application and package the executable JAR:

```bash
mvn clean package
```

### Test
Run the JUnit 5 test suite:

```bash
mvn test
```

### Run the Application
Start the Spring Boot server locally (defaults to port 8080 at http://localhost:8080):

```bash
mvn spring-boot:run
```
Alternatively, run the packaged JAR directly (after building it of course):
```bash
java -jar target/*.jar
```
To override the port or pass a Spring profile:
```bash
mvn spring-boot:run -Dspring-boot.run.arguments="--server.port=8081"
```

## UML Class Diagram

- Diagram source code (Mermaid): [Mermaid.md](docs/uml/Mermaid.md)
- Exported diagram image: ![UML Class Diagram](docs/uml/UML.jpg)

See [the Postman collection](docs/postman/put_io_SortingMaddness.postman_collection.json) for example `POST /sort` requests and responses (requires [Postman](https://learning.postman.com/docs/getting-started/installation/install-app)).
