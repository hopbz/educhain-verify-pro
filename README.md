# EduChain Verify Pro

Nền tảng phát hành và xác minh chứng chỉ số gồm:

- Spring Boot REST API, JWT, MySQL và lưu trữ metadata.
- Next.js App Router với giao diện quản trị responsive.
- Smart contract Soulbound Token theo ERC-5192.
- Xác minh công khai bằng UID hoặc QR Code.
- Phát hiện dữ liệu bị chỉnh sửa bằng SHA-256.
- Thu hồi chứng chỉ đồng bộ với smart contract khi blockchain được bật.

## Khởi chạy bằng Docker

Yêu cầu: Docker Desktop và Docker Compose.

```bash
cp .env.example .env
docker compose up -d --build
```

Trên Windows PowerShell:

```powershell
Copy-Item .env.example .env
docker compose up -d --build
```

Mở `http://localhost:3000`. Mặc định dự án bật bộ dữ liệu trình diễn nhỏ theo Chương 3:

- `admin@educhain.local` / `123456`
- `issuer@educhain.local` / `123456`
- `student@educhain.local` / `123456`
- `verifier@educhain.local` / `123456`

Bộ dữ liệu gồm 3 sinh viên, 2 chứng chỉ hợp lệ, 1 chứng chỉ đã thu hồi và một số lượt xác minh. Demo mặc định bị tắt trong `.env.example`; chỉ bật `DEMO_DATA_ENABLED=true` trên máy trình diễn local và luôn đổi `DEMO_PASSWORD`.

Các dịch vụ:

| Dịch vụ | URL |
|---|---|
| Frontend | `http://localhost:3000` |
| Backend API | `http://localhost:8080` |
| Health check | `http://localhost:8080/actuator/health` |
| MySQL | `localhost:3306` |

Trước khi triển khai ra môi trường thật:

- Bắt buộc tạo `JWT_SECRET` ngẫu nhiên tối thiểu 32 ký tự. Backend sẽ từ chối khởi động nếu thiếu.
- Đặt `SETUP_TOKEN` dùng một lần để bảo vệ lần khởi tạo quản trị viên đầu tiên.
- Không truyền Ethereum private key trực tiếp trong environment. Mount Docker Secret/Vault secret và đặt `ISSUER_PRIVATE_KEY_FILE=/run/secrets/issuer_private_key`.
- Giữ `DEMO_DATA_ENABLED=false`, thay toàn bộ mật khẩu database và giới hạn `APP_CORS_ALLOWED_ORIGINS` theo domain thật.

## Chạy từng thành phần

### Backend

```bash
cd backend-springboot
cp .env.example .env
mvn spring-boot:run
```

### Frontend

```bash
cd frontend-nextjs
cp .env.example .env.local
npm install
npm run dev
```

### Smart contract

```bash
cd blockchain-hardhat
cp .env.example .env
npm install
npx hardhat test
npx hardhat node
npx hardhat run scripts/deploy.ts --network localhost
```

Sau khi deploy, cập nhật `.env` ở thư mục gốc:

```env
BLOCKCHAIN_ENABLED=true
CHAIN_RPC_URL=http://host.docker.internal:8545
CONTRACT_ADDRESS=0x...
ISSUER_PRIVATE_KEY_FILE=/run/secrets/issuer_private_key
```

Khi `BLOCKCHAIN_ENABLED=false`, hệ thống vẫn vận hành đầy đủ bằng registry cục bộ và không tạo transaction giả. Khi bật, phát hành, thu hồi và xác minh sẽ gọi trực tiếp smart contract.

## Metadata

Mặc định metadata được lưu bền vững trong Docker volume `educhain_metadata`. Có thể bật Pinata:

```env
PINATA_ENABLED=true
PINATA_JWT=...
```

## Dữ liệu và bảo trì

Sao lưu database:

```bash
docker exec educhain-mysql mysqldump -uroot -p educhain_verify > backup.sql
```

Xóa toàn bộ dữ liệu để khởi tạo lại:

```bash
docker compose down -v
docker compose up -d --build
```

## Kiểm thử

```bash
docker compose build backend frontend
docker compose --profile tools run --rm contract-tests
```

Các request API tham khảo nằm tại `docs/API_TESTS.http`.

## Nâng cấp bảo mật và dữ liệu

- `GET /api/certificates` và `GET /api/certificates/{uid}` chỉ dành cho `ADMIN`, `ISSUER`.
- `ISSUER` chỉ được thu hồi chứng chỉ do chính tài khoản đó phát hành; `ADMIN` có thể thu hồi mọi chứng chỉ.
- Public verify chỉ trả UID, sinh viên, tên chứng chỉ, khóa học, đơn vị cấp, ngày và kết quả xác minh.
- Public verify giới hạn 60 request/phút/IP. Login khóa tạm sau 5 lần sai trong 5 phút theo IP hoặc email.
- `studentCode` bắt buộc; mã đã tồn tại phải khớp cả họ tên và email.
- Hash chứng chỉ dùng canonical JSON và SHA-256.
- Schema được quản lý bởi Flyway trong `backend-springboot/src/main/resources/db/migration`.
- Danh sách chứng chỉ và sinh viên đều phân trang, tối đa 100 phần tử/trang.

Ví dụ API:

```text
GET /api/certificates?page=0&size=20&query=EDU-2026&status=ACTIVE
GET /api/certificates?page=0&size=20&student=SV2026001&issuedFrom=2026-01-01&issuedTo=2026-12-31
GET /api/students?page=0&size=20
GET /api/public/verify/EDU-2026-A1B2C3D4
```

## Chạy kiểm thử cục bộ

```powershell
cd backend-springboot
mvn test

cd ..\frontend-nextjs
npm install
npm run build

cd ..\blockchain-hardhat
npm install
npm test
```

## Lỗi thường gặp

- Backend báo thiếu `JWT_SECRET`: tạo chuỗi ngẫu nhiên tối thiểu 32 ký tự trong `.env`.
- Maven báo lỗi PKIX: kiểm tra chứng chỉ Java/proxy doanh nghiệp trước khi tải dependency Flyway.
- Frontend nhận `401`: phiên đăng nhập đã hết hạn, đăng nhập lại.
- Frontend nhận `403`: tài khoản không có role phù hợp; `VERIFIER` chỉ dùng trang xác minh UID/QR.
- Hardhat không kết nối localhost: chạy `npx hardhat node` trước khi deploy local.
- Blockchain đang tắt: giữ `BLOCKCHAIN_ENABLED=false`; hệ thống dùng registry local cho demo.

## Kịch bản demo 5 phút

1. Đăng nhập `issuer@educhain.local`.
2. Cấp chứng chỉ với mã sinh viên, email, ngày cấp và ví hợp lệ.
3. Mở QR/URL vừa tạo để xác minh kết quả `VALID`.
4. Mở sổ chứng chỉ, nhập lý do và xác nhận thu hồi.
5. Xác minh lại cùng UID để nhận kết quả `REVOKED`.

Khi đóng gói source, không đưa vào file zip các thư mục `node_modules`, `.next`, `target`, `artifacts`, `cache`, `.tmp`, `data`, `typechain-types`, file `.env` hoặc `*.log`.
