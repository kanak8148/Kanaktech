# Outfit Creations - Backend (Spring Boot)

Purane Servlet/JSP project ka REST API version. Angular frontend ke saath kaam karta hai.

## 1. Pehle ye karo

### MySQL chalao
Docker se (repo ke `docker-compose.yml` wala MySQL):
```bash
docker compose up -d mysql
```
Ya local MySQL mein database banao:
```sql
CREATE DATABASE ecomm;
```

### Existing DB ho to ye 2 cheezein check karo
1. **Passwords ka column** bcrypt ke liye bada hona chahiye:
   ```sql
   ALTER TABLE USERS MODIFY PASSWORD VARCHAR(100);
   ```
2. **Purane users ke passwords plain text hain.** Bcrypt login unhe match nahi karega. Ya to unhe dobara register karwao, ya ek baar hash migrate karo.

Tables (`users`, `products`, `cart`, `orders`, `order_items`) `ddl-auto: update` se apne aap ban jayenge agar nahi hain. Linux pe MySQL table names case-sensitive hote hain, isliye code mein lowercase `users` use hua hai. Purane DB mein `USERS` ya `ST_USER` tha to rename karna padega.

## 2. Environment variables (optional, default values chalti hain)

| Variable | Default | Kaam |
|---|---|---|
| `DB_URL` | `jdbc:mysql://localhost:3306/ecomm...` | Database URL |
| `DB_USERNAME` / `DB_PASSWORD` | `root` / `root` | DB login |
| `JWT_SECRET` | dev default | **Production mein zaroor badlo**, kam se kam 32 chars |
| `MAIL_ENABLED` | `false` | `true` karoge to OTP email jayega |
| `MAIL_USERNAME` / `MAIL_PASSWORD` | - | Gmail + App Password (normal password nahi) |
| `UPLOAD_DIR` | `./uploads/products` | Product images ka folder |
| `CORS_ORIGINS` | `http://localhost:4200` | Angular ka URL |

> Purane `system.properties` mein jo Gmail app password tha, use **rotate** kar do. Repo mein secrets mat rakho.

## 3. Run karo
```bash
mvn spring-boot:run
```
- API: `http://localhost:8080`
- Swagger UI: `http://localhost:8080/swagger-ui.html`

Dev mode mein (`MAIL_ENABLED=false`) OTP console log mein dikhega: `DEV MODE - OTP for ... is 123456`.

## 4. Endpoints

| Method | URL | Auth | Body / Note |
|---|---|---|---|
| POST | `/api/auth/register` | public | `firstName, lastName, email, mobile, password, confirmPassword` |
| POST | `/api/auth/verify-otp` | public | `email, otp` |
| POST | `/api/auth/login` | public | `email, password` -> `{ token, user }` |
| GET | `/api/auth/me` | JWT | current user |
| POST | `/api/auth/logout` | JWT | client token delete kare |
| GET | `/api/products?name=` | public | search optional |
| GET | `/api/products/{id}` | public | |
| PUT | `/api/products/{id}` | ADMIN | `name, price, discountPercent, quantity` |
| GET | `/api/cart` | JWT | |
| POST | `/api/cart` | JWT | `productId, quantity` |
| PUT | `/api/cart/{productId}` | JWT | `quantity` |
| DELETE | `/api/cart/{productId}` | JWT | |
| POST | `/api/orders` | JWT | `fullName, mobile, address, city, pincode, paymentMethod` (cart se order) |
| GET | `/api/orders` | JWT | apne orders |
| GET | `/api/orders/{id}` | JWT | sirf apna order |
| GET | `/api/images/{name}` | public | product image |

JWT use karne ka tareeka: har protected request mein header
`Authorization: Bearer <token>`.

## 5. Roles
- `role_id = 1` -> ADMIN (product edit kar sakta hai)
- `role_id = 2` -> CUSTOMER (naya registration isi role se banta hai)

Apne `roles` data ke hisaab se `User.ROLE_ADMIN` / `User.ROLE_CUSTOMER` constants check karna.

## 6. Test
```bash
mvn test
```
`JwtServiceTest` DB ke bina chalta hai.

## Project structure
```
com.ecom
  config/      SecurityConfig (JWT, CORS, BCrypt)
  security/    JwtService, JwtAuthFilter, AuthUser
  entity/      User, Product, CartItem, CustomerOrder, OrderItem
  repository/  Spring Data JPA interfaces
  dto/         Request/response records (entity seedha JSON mein nahi jaati)
  service/     Business logic (Auth, Otp, Product, Cart, Order)
  controller/  REST endpoints
  exception/   ApiException + GlobalExceptionHandler (JSON errors)
```
