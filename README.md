# Travel Packages API (Spring Boot, in-memory)

Run:   mvn spring-boot:run          (port = $PORT, default 8080)
Build: mvn clean package && java -jar target/travel-0.0.1.jar

Restart the server before every `npm run evaluate` so the data starts empty.

## Structure (com.example.travel)
- model/      TravelPackage entity, Category enum
- dto/        PackageRequest, PackageResponse, PageResponse, ListQuery
- service/    PackageService (storage + list logic), PackageValidator (body rules)
- controller/ PackageController (thin REST layer)
- exception/  ApiException, GlobalExceptionHandler (JSON errors)
- security/   SecurityHeadersFilter, CorsConfig
