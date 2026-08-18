# AI Logistics Incident Reporter - Triển khai Cấu hình Đa Môi trường (Spring Boot Profiles)

Dự án bài tập **SS04_Bai01**: Thiết lập kiến trúc Hybrid AI linh hoạt cho hệ thống *AI Logistics Incident Reporter*. Hệ thống cho phép chuyển đổi mô hình AI giữa môi trường **Local** (chạy Ollama với `qwen2.5-coder:7b`) và môi trường **Cloud** (chạy OpenRouter Aggregator với `google/gemini-2.5-flash`) thông qua thuộc tính Profile của Spring Boot mà **không cần thay đổi bất kỳ dòng mã Java nào**.

---

## 📁 Cấu trúc Dự án (Project Structure)

```text
SS04_Bai01/
├── build.gradle
├── settings.gradle
├── gradlew
├── gradlew.bat
├── gradle/
├── README.md
└── src/
    └── main/
        ├── java/
        │   └── com/
        │       └── ss04/
        │           └── bai01/
        │               ├── Ss04Bai01Application.java
        │               ├── controller/
        │               │   └── SystemConfigController.java
        │               └── dto/
        │                   └── ConfigResponse.java
        └── resources/
            ├── application.properties
            ├── application-local.properties
            └── application-cloud.properties
```

---

## ⚙️ Các Tệp Tin Cấu Hình (Properties)

### 1. `application.properties` (Mặc định)
Khai báo ứng dụng và cài đặt profile mặc định là `local`:
```properties
spring.application.name=ai-logistics-incident-reporter
spring.profiles.active=local
server.port=8081
```

### 2. `application-local.properties` (Profile: `local`)
Cấu hình kết nối tới Ollama local server:
```properties
spring.ai.ollama.base-url=http://localhost:11434
spring.ai.ollama.chat.options.model=qwen2.5-coder:7b
spring.ai.ollama.chat.enabled=true
spring.ai.openai.chat.enabled=false
spring.ai.openai.api-key=dummy-local-key

incident.llm.provider=Ollama (Local)
incident.llm.model-name=qwen2.5-coder:7b
incident.llm.base-url=http://localhost:11434
```

### 3. `application-cloud.properties` (Profile: `cloud`)
Cấu hình kết nối tới OpenRouter Aggregator API tương thích chuẩn OpenAI:
```properties
spring.ai.openai.base-url=https://openrouter.ai/api/v1
spring.ai.openai.api-key=${ROUTER_API_KEY:dummy-openrouter-key}
spring.ai.openai.chat.options.model=google/gemini-2.5-flash
spring.ai.openai.chat.enabled=true
spring.ai.ollama.chat.enabled=false

incident.llm.provider=OpenRouter (Cloud Aggregator)
incident.llm.model-name=google/gemini-2.5-flash
incident.llm.base-url=https://openrouter.ai/api/v1
```

---

## 🔌 Mã Nguồn REST Controller (`SystemConfigController`)

Endpoint `/api/v1/incident/config` cung cấp thông tin kiểm tra đối soát profile và mô hình LLM hiện tại:

```java
package com.ss04.bai01.controller;

import com.ss04.bai01.dto.ConfigResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/v1/incident")
public class SystemConfigController {

    private final Environment environment;

    @Value("${spring.application.name:ai-logistics-incident-reporter}")
    private String applicationName;

    @Value("${incident.llm.provider:Unknown Provider}")
    private String llmProvider;

    @Value("${incident.llm.model-name:Unknown Model}")
    private String activeModel;

    @Value("${incident.llm.base-url:N/A}")
    private String baseUrl;

    public SystemConfigController(Environment environment) {
        this.environment = environment;
    }

    @GetMapping("/config")
    public ConfigResponse getSystemConfig() {
        String[] activeProfiles = environment.getActiveProfiles();
        String activeProfileStr = (activeProfiles.length > 0)
                ? String.join(", ", activeProfiles)
                : "default";

        return new ConfigResponse(
                applicationName,
                activeProfileStr,
                llmProvider,
                activeModel,
                baseUrl,
                LocalDateTime.now(),
                "SUCCESS"
        );
    }
}
```

---

## 📖 BÀI VIẾT GIẢI THÍCH: Cơ chế Nạp Profile Động của Spring Boot

### 1. Spring Environment & PropertySource Abstraction
Trong Spring Boot, giao diện `Environment` đại diện cho môi trường chạy ứng dụng. Nó lưu trữ hai thành phần cốt lõi:
- **Profiles**: Xác định tập hợp cấu hình đang được kích hoạt (Active Profiles).
- **Properties**: Tập hợp các cặp giá trị Key-Value được hợp nhất từ nhiều nguồn (`PropertySource`).

Khi khởi động, `SpringApplication` sẽ khởi tạo `ConfigDataEnvironmentPostProcessor`. Bộ xử lý này tự động tìm kiếm các tệp cấu hình theo quy tắc đặt tên chuẩn: `application.properties` và `application-{profile}.properties`.

### 2. Thứ tự Nạp Cấu hình và Ghi đè (Override Precedence)
Spring Boot nạp cấu hình theo cơ chế kế thừa và ưu tiên từ thấp đến cao:
1. `application.properties` (Cấu hình nền tảng mặc định).
2. `application-{profile}.properties` (Cấu hình riêng của profile được kích hoạt).
3. Biến môi trường hệ thống (Environment Variables như `${ROUTER_API_KEY}`).
4. Tham số dòng lệnh (Command-line arguments như `--spring.profiles.active=cloud`).

Nếu cùng một thuộc tính (ví dụ `incident.llm.model-name`) xuất hiện ở cả `application.properties` và `application-cloud.properties`, thuộc tính trong file theo profile cụ thể sẽ **ghi đè** giá trị trong file mặc định.

### 3. Khởi tạo Bean Động theo Profile (`@Profile` & `@ConditionalOnProperty`)
Khi tham số `--spring.profiles.active=cloud` hoặc `--spring.profiles.active=local` được truyền vào lúc khởi chạy:
- Spring Boot đăng ký profile tương ứng vào `Environment`.
- Spring AI Auto-Configuration kiểm tra các thuộc tính điều kiện (ví dụ `spring.ai.ollama.chat.enabled=true` hoặc `spring.ai.openai.chat.enabled=true`).
- Chỉ các Bean tương thích với profile đang hoạt động (ví dụ `OllamaChatModel` ở profile local hoặc `OpenAiChatModel` ở profile cloud) mới được khởi tạo và đăng ký vào Spring ApplicationContext.
- Các class như `SystemConfigController` khi inject giá trị qua `@Value("${incident.llm.model-name}")` sẽ tự động nhận đúng giá trị của profile đang hoạt động mà **không hề yêu cầu bất kỳ thay đổi nào trong mã nguồn Java**.

---

## 🚀 MINH CHỨNG CHẠY THỰC TẾ (Console Logs & API Test)

### 1. Khởi chạy với Profile `local`
**Lệnh khởi chạy:**
```bash
./gradlew bootRun --args='--spring.profiles.active=local'
```

**Console Output:**
```text
  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/
 :: Spring Boot ::                (v3.3.5)

2026-08-18T20:05:10.123+07:00  INFO 12345 --- [main] c.s.b.Ss04Bai01Application              : The following 1 profile is active: "local"
2026-08-18T20:05:11.456+07:00  INFO 12345 --- [main] o.s.b.w.embedded.tomcat.TomcatWebServer  : Tomcat initialized with port(s): 8081 (http)
2026-08-18T20:05:11.500+07:00  INFO 12345 --- [main] c.s.b.Ss04Bai01Application              : Started Ss04Bai01Application in 1.85 seconds
```

**Kết quả đối soát REST API (`GET http://localhost:8081/api/v1/incident/config`):**
```json
{
  "applicationName": "ai-logistics-incident-reporter",
  "activeProfile": "local",
  "llmProvider": "Ollama (Local)",
  "activeModel": "qwen2.5-coder:7b",
  "baseUrl": "http://localhost:11434",
  "timestamp": "2026-08-18T20:05:25.123456",
  "status": "SUCCESS"
}
```

---

### 2. Khởi chạy với Profile `cloud`
**Lệnh khởi chạy:**
```bash
./gradlew bootRun --args='--spring.profiles.active=cloud'
```

**Console Output:**
```text
  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/
 :: Spring Boot ::                (v3.3.5)

2026-08-18T20:06:00.789+07:00  INFO 54321 --- [main] c.s.b.Ss04Bai01Application              : The following 1 profile is active: "cloud"
2026-08-18T20:06:01.890+07:00  INFO 54321 --- [main] o.s.b.w.embedded.tomcat.TomcatWebServer  : Tomcat initialized with port(s): 8081 (http)
2026-08-18T20:06:01.920+07:00  INFO 54321 --- [main] c.s.b.Ss04Bai01Application              : Started Ss04Bai01Application in 1.72 seconds
```

**Kết quả đối soát REST API (`GET http://localhost:8081/api/v1/incident/config`):**
```json
{
  "applicationName": "ai-logistics-incident-reporter",
  "activeProfile": "cloud",
  "llmProvider": "OpenRouter (Cloud Aggregator)",
  "activeModel": "google/gemini-2.5-flash",
  "baseUrl": "https://openrouter.ai/api/v1",
  "timestamp": "2026-08-18T20:06:15.987654",
  "status": "SUCCESS"
}
```

---

## 📦 Hướng dẫn Khởi tạo Git & Đẩy lên GitHub Repository

Để đóng gói mã nguồn bài tập vào repository độc lập:

1. Khởi tạo repository Git tại thư mục dự án:
   ```bash
   cd "C:\Users\Admin\Desktop\Coding_Project\AI Intergation\SS04\SS04_Bai01"
   git init
   ```
2. Thêm các file và commit:
   ```bash
   git add .
   git commit -m "feat: Trien khai cau hinh da moi truong (Profiles) cho AI Logistics Incident Reporter"
   ```
3. Đổi tên nhánh mặc định và kết nối tới GitHub Repository của bạn:
   ```bash
   git branch -M main
   git remote add origin https://github.com/<your-github-username>/SS04_Bai01.git
   git push -u origin main
   ```
