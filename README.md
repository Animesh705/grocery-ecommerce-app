# Grocery API

Spring Boot backend for a grocery application using MongoDB.

## Current Build Direction

This README is maintained alongside implementation changes.

Recent steps completed:

1. Added user and seller login APIs.
2. Added JWT-based authentication with HTTP-only cookies.
3. Added separate user and seller authentication filters.
4. Protected seller-only routes with Spring Security.
5. Added bcrypt password hashing for user registration.
6. Added CORS configuration for credentialed frontend requests.
7. Made user email lookup case-insensitive during registration and login.
8. Updated seller route authorization so logged-in users receive `403 forbidden` instead of `200 OK`.
9. Failed user/seller login now clears that role's auth cookie to prevent stale sessions.
10. Added seller-only product creation with Cloudinary image uploads.
11. Prevented user authentication from overriding seller authentication on seller-only routes.
12. Seller-only routes now try both Bearer token and `seller_token` cookie before rejecting a request.
13. Cloudinary upload now returns the upstream error message when image upload fails.
14. Updated Cloudinary cloud name to `dcgawo4va`.
15. Product creation now accepts `multipart/form-data` and uploads local image files to Cloudinary.
16. Product creation multipart form now uses only `productData`, `price`, `stock`, and `images`.

## Implemented APIs

### Public APIs

- `POST /api/users/register`
- `POST /api/user/login`
- `POST /api/seller/login`

### Seller Protected APIs

- `GET /api/seller/is-auth`
- `POST /api/seller/products`
- `POST /api/seller/product/add`
- `POST /api/product/add`
- `POST /api/product/stock`
- `GET /api/order/seller`

These seller routes require a valid `seller_token` cookie or `Authorization: Bearer <SELLER_JWT_TOKEN>`.

## Add Product

Endpoint:

```bash
POST /api/seller/products
```

Alias:

```bash
POST /api/seller/product/add
```

Response:

```json
{
  "success": true,
  "message": "product added"
}
```

Products are saved in the MongoDB `products` collection. Uploaded image files from the multipart request are uploaded to Cloudinary first, and the saved product stores the Cloudinary image URLs.

Example:

```bash
curl --location 'http://localhost:8080/api/seller/product/add' \
  --cookie 'seller_token=<SELLER_TOKEN>' \
  --form 'productData="{\"name\":\"Fresh Organic Bananas\",\"description\":\"Premium farm fresh bananas rich in potassium and naturally sweet.\",\"brand\":\"Nature Farm\",\"category\":\"Fruits\",\"subCategory\":\"Banana\",\"discountPrice\":39.99,\"sku\":\"BAN-ORG-001\",\"weight\":\"1 kg\",\"unit\":\"Pack\",\"minOrderQty\":1,\"maxOrderQty\":10,\"isAvailable\":true,\"isFeatured\":false,\"tags\":[\"fresh\",\"organic\",\"healthy\"],\"deliveryTime\":\"30-45 mins\",\"returnable\":false,\"cashOnDelivery\":true}"' \
  --form 'price="49.99"' \
  --form 'stock="120"' \
  --form 'images=@"/path/to/banana-front.jpg"' \
  --form 'images=@"/path/to/banana-side.jpg"'
```

If this endpoint returns `502 Bad Gateway`, the request is authenticated but Cloudinary rejected the image upload. The response message includes Cloudinary's upstream reason.

## Login Request Format

Use valid JSON:

```json
{
  "email": "animesh705@gmail.com",
  "password": "ijnascbo"
}
```

## Login Response Format

Successful login:

```json
{
  "success": true,
  "user": {
    "_id": "user-or-seller-id",
    "email": "animesh705@gmail.com",
    "name": "Animesh"
  }
}
```

Unauthorized:

```json
{
  "success": false,
  "message": "not authorized"
}
```

Forbidden:

```json
{
  "success": false,
  "message": "forbidden"
}
```

## Security Design

- User passwords are stored with `BCryptPasswordEncoder`.
- Seller credentials are configured in `application.properties`.
- JWT tokens are generated after login and stored in HTTP-only cookies.
- User cookie name: `user_token`
- Seller cookie name: `seller_token`
- Seller filter refreshes the cookie on protected seller requests.
- User login lookup is case-insensitive for stored email values.
- Seller routes require `ROLE_SELLER`; a normal logged-in user receives `403 forbidden`.
- Failed login clears the related cookie (`user_token` or `seller_token`) so an old session cannot keep passing auth checks.
- Seller auth accepts both `seller_token` cookies and `Authorization: Bearer <SELLER_JWT_TOKEN>`.
- User auth filter is skipped on seller-only routes so `user_token` cannot override a valid seller session.
- If both Bearer and cookie credentials are present, the backend accepts the request when either one is a valid seller JWT.

## Current Debugging Notes

- If user login still shows unauthorized after this change, the next thing to verify is whether the frontend request is sending credentials with cookies enabled.
- For browser-based clients, use `credentials: "include"` with `fetch` or `withCredentials: true` with Axios when calling authenticated APIs.

## Configuration

Current app properties include:

```properties
app.seller.email=admin@groceryapp.com
app.seller.password=admin@123
app.jwt.secret=change-this-jwt-secret-key-change-this-jwt-secret-key
app.jwt.expiration-millis=86400000
app.cookie.secure=false
app.cors.allowed-origins=http://localhost:3000,http://localhost:5173
cloudinary.cloud-name=dcgawo4va
cloudinary.api-key=639851736954551
cloudinary.api-secret=...
```

## Build And Verify

Run tests:

```bash
./mvnw -Dtest=GroceryapiApplicationTests,AuthServiceTest test
```

Run application:

```bash
./mvnw spring-boot:run
```

## Notes For Next Changes

- Keep updating this file when endpoints, auth flow, or configuration changes.
- If seller/product/order modules become real business features, replace placeholder protected endpoints with domain logic.
- Replace the JWT secret with a real secret outside development.
