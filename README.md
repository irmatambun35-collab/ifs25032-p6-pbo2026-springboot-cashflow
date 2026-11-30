# ifs25032-p6-pbo2026-springboot-cashflow

Spring Boot 4.1.2 + Vaadin 25.3.4 + JDBC PostgreSQL + AI (OpenAI-compatible), Clean Architecture.

```
createdb pbo2026_cashflow          # atau CREATE DATABASE pbo2026_cashflow;
cp .env.example .env               # isi DB_*, ROOT_*, OPENAI_*
./mvnw spring-boot:run             # dev  (Windows: .\mvnw.cmd spring-boot:run)
./mvnw clean package -Pproduction  # build produksi (wajib untuk deploy)
java -jar target/ifs25032-p6-pbo2026-springboot-cashflow-0.0.1-SNAPSHOT.jar
```

Catatan deploy untuk Lighthouse/Axe: gunakan HTTPS, jalankan JAR hasil `-Pproduction`,
dan URL publik harus diawali `https://ifs25032-p6-pbo2026-springboot-cashflow`.
Halaman yang diuji publik: `/login` dan `/register`.
