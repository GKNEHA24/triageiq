FROM eclipse-temurin:21-jdk AS build
WORKDIR /app
COPY mvnw pom.xml ./
COPY .mvn .mvn
RUN chmod +x mvnw && n=0; until ./mvnw -q dependency:go-offline; do n=$((n+1)); [ "$n" -ge 5 ] && exit 1; echo "retry $n"; sleep 5; done
COPY src src
RUN n=0; until ./mvnw -q package -DskipTests; do n=$((n+1)); [ "$n" -ge 5 ] && exit 1; echo "retry $n"; sleep 5; done

FROM eclipse-temurin:21-jre
WORKDIR /app
RUN useradd --system --no-create-home appuser
COPY --from=build /app/target/*.jar app.jar
USER appuser
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
