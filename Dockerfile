# =====================================================================
# Stage 1: Build JAR bằng Maven & JDK 17
# =====================================================================
FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /workspace

# Tải trước dependencies để tận dụng Docker layer cache
COPY pom.xml ./
RUN mvn dependency:go-offline -B

# Copy mã nguồn và đóng gói JAR bỏ qua bước chạy test
COPY src ./src
RUN mvn clean package -DskipTests -B

# =====================================================================
# Stage 2: Chạy ứng dụng nhẹ trên JRE 17 (tối ưu cho RAM 512MB Free Tier)
# =====================================================================
FROM eclipse-temurin:17-jre-jammy
WORKDIR /app

# Tạo thư mục lưu file upload tạm thời và cấp quyền
RUN mkdir -p /app/uploads && chmod 777 /app/uploads

COPY --from=build /workspace/target/DuLichLucNgan.jar /app/app.jar

# Cấu hình mặc định cho Cloud (Render / Koyeb / Railway)
ENV SPRING_PROFILES_ACTIVE=preview
ENV THYMELEAF_CACHE=true
ENV PORT=8080
ENV TZ=Asia/Ho_Chi_Minh

# Tối ưu bộ nhớ JVM để chạy mượt 24/7 trong giới hạn 512MB RAM của gói Free
ENV JAVA_TOOL_OPTIONS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=65.0 -XX:MaxMetaspaceSize=128m -XX:+UseSerialGC -Xss512k -Dfile.encoding=UTF-8 -Duser.timezone=Asia/Ho_Chi_Minh"

EXPOSE 8080

ENTRYPOINT ["sh", "-c", "exec java -Dserver.port=${PORT:-8080} -jar /app/app.jar"]
