# Cấu trúc dự án

```text
educhain-verify-pro/
├── backend-springboot/
│   ├── src/main/java/com/educhain/verify/
│   │   ├── config/       Cấu hình Spring Security và ứng dụng
│   │   ├── controller/   REST API
│   │   ├── domain/       Enum nghiệp vụ
│   │   ├── dto/          Request và response
│   │   ├── entity/       JPA entities
│   │   ├── repository/   Spring Data repositories
│   │   ├── security/     JWT authentication
│   │   └── service/      Nghiệp vụ, blockchain và metadata
│   ├── Dockerfile
│   └── pom.xml
├── frontend-nextjs/
│   ├── app/              Next.js App Router
│   ├── components/       Shared UI
│   ├── lib/              API client và TypeScript types
│   └── Dockerfile
├── blockchain-hardhat/
│   ├── contracts/        Smart contract ERC-5192
│   ├── scripts/          Deploy scripts
│   └── test/             Contract tests
├── database/
│   └── schema.sql        Database schema, không chứa seed data
├── docs/
│   └── API_TESTS.http
├── docker-compose.yml
└── .env.example
```

Luồng khởi tạo:

1. MySQL tạo schema trống.
2. Backend khởi động và báo trạng thái chưa cấu hình qua `/api/setup/status`.
3. Frontend yêu cầu tạo quản trị viên đầu tiên.
4. Sau khi khởi tạo, endpoint setup tự khóa vì database đã có người dùng.
