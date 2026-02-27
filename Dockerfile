# ==========================================
# Stage 1: Builder (빌드 환경)
# ==========================================
FROM eclipse-temurin:21-jdk-alpine AS builder
WORKDIR /app

# 1. 의존성 캐싱 최적화 (라이브러리부터 먼저 받고 캐시해둠)
COPY gradlew .
COPY gradle gradle
COPY build.gradle settings.gradle ./
RUN chmod +x ./gradlew
RUN chmod +x gradlew
# permissions for dos2unix
RUN chmod +x dos2unix

# 소스코드 복사 전에 의존성만 미리 다운로드 (핵심 기술)
RUN ./gradlew dependencies --no-daemon

# 2. 소스코드 복사 및 빌드
COPY src src
RUN ./gradlew clean build -x test --no-daemon

# ==========================================
# Stage 2: Runner (실행 환경)
# ==========================================
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# 3. 버전에 종속되지 않도록 와일드카드로 jar 복사
COPY --from=builder /app/build/libs/*-SNAPSHOT.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
