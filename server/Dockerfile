FROM eclipse-temurin:17-jdk AS build
WORKDIR /build
COPY gradlew settings.gradle build.gradle ./
COPY gradle gradle
# 다운로드가 잠깐 실패해도 배포가 멈추지 않도록 세 번까지 시도한다.
RUN for wait in 20 40 0; do \
        ./gradlew dependencies --configuration runtimeClasspath --no-daemon -q > /dev/null && exit 0; \
        sleep $wait; \
    done; exit 1
COPY src src
RUN ./gradlew bootJar --no-daemon \
    && cp $(ls build/libs/*.jar | grep -v plain) app.jar \
    && java -Djarmode=tools -jar app.jar extract --destination app

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /build/app ./
# 메모리 512MB, 작은 CPU에 맞춘 값
ENV JAVA_TOOL_OPTIONS="-XX:+UseSerialGC -XX:TieredStopAtLevel=1 -XX:MaxRAMPercentage=45 -Xss512k"
# 한 번 켜 보면서 읽은 클래스를 저장해 두면 다음부터 빨리 켜진다. DB 정보가 필요 없는 local 설정으로 켠다.
RUN SPRING_PROFILES_ACTIVE=local java -XX:ArchiveClassesAtExit=app.jsa -Dspring.context.exit=onRefresh -jar app.jar
RUN useradd --system app
USER app
CMD ["java", "-XX:SharedArchiveFile=app.jsa", "-jar", "app.jar"]
