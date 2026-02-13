# API Curl Examples

## 1. Login
Login to get the JWT Token.
**Credentials:**
- Admin: `admin` / `password`
- User: `johndoe` / `password`

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "johndoe",
    "password": "password"
  }'
```

**Response:**
```json
{
    "success": true,
    "message": "Login berhasil",
    "data": {
        "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
    }
}
```

## 2. Borrow Book
Use the token from the login response in the `Authorization` header.

```bash
# Replace <YOUR_TOKEN> with the actual token string
curl -X POST http://localhost:8080/api/loans/borrow \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <YOUR_TOKEN>" \
  -d '{
    "bookId": 1
  }'
```

**Response:**
```json
{
    "success": true,
    "message": "Book borrowed successfully"
}
```

## 3. Return Book
Use the same token to return the borrowed book.

```bash
# Replace <YOUR_TOKEN> with the actual token string
curl -X POST http://localhost:8080/api/loans/return \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <YOUR_TOKEN>" \
  -d '{
    "bookId": 1
  }'
```

**Response:**
```json
{
    "success": true,
    "message": "Book returned successfully"
}
```
