# Big Shoes — UI & API Automation Testing

End-to-end UI and REST API test automation framework for the **Big Shoes** e-commerce web application (`https://shoes-shop-bice.vercel.app`). Built with Java, Selenium WebDriver, TestNG, and Rest Assured to validate core customer and admin workflows—including authentication, product browsing, cart management, checkout, and order lifecycle.

## Tech Stack

| Technology | Version / Details |
|---|---|
| **Java** | 17 |
| **Selenium WebDriver** | 4.35.0 |
| **WebDriverManager** | 5.7.0 (auto-manages ChromeDriver) |
| **Rest Assured** | 5.4.0 |
| **TestNG** | 7.11.0 |
| **Allure TestNG** | 2.23.0 |
| **ExtentReports** | 5.1.2 (dependency configured in `pom.xml`) |
| **Maven & Surefire Plugin** | 3.5.3 |
| **Google Chrome** | Browser for UI test execution |

## Key Test Scenarios Covered

### UI Tests (Selenium WebDriver + TestNG)
- **Authentication (`LoginTest`, `RegisterTest`)**:
  - Valid admin login redirecting to `/home` and 8 negative login validation cases (empty/invalid email, empty password, unregistered email, wrong password).
  - Valid user registration and 16 negative registration validation cases (first/last name length, email format, duplicate email, password length/mismatch).
- **Home & Product Search (`HomeTest`, `SearchTest`)**:
  - Navigate to Search page from Home, open product detail page, and search for a specific product (`Signature Leather Bag`).
- **Product Detail & Cart (`ProductDetailTest`)**:
  - Select product size, add item to cart, and verify the cart badge count increments by 1.
- **Checkout Validation (`CheckoutTest`)**:
  - 16 data-driven form validation scenarios covering required fields, character length limits, and email/city/postal code formats.
- **Order & Customer Flow (`OrderTesting`, `CustomerFlowTesting`)**:
  - End-to-end purchase flow (login, add to cart, checkout, place order, verify order total in My Orders) and stateful multi-step customer flow using `BaseFlowTest`.
- **Admin Panel (`admin/*`)**:
  - Dashboard navigation (`DashBoardTest`), Brand creation/editing (`BrandTest`), Category search/create/edit/delete (`CategoryTest`), Product create/edit/delete (`ProductNewTest`, `ProductEditTesting`, `ProductsTest`), and Order admin URL & status update (`OrderAdminTest`).

### API Tests (Rest Assured + TestNG)
- **Auth (`POST /api/Auth/login`, `POST /api/Auth/register`)**:
  - Login: valid admin login (`200`, verifies JWT `data.token` and role), empty/invalid email or password (`400`), incorrect password or unregistered email (`401`).
  - Register: valid registration (`200`), duplicate email (`409`), empty names, weak password, invalid email format, and password mismatch (`400`).
- **Products (`GET /api/products`, `GET /api/products/{id}`)**:
  - Default listing, filtering by `category`, `categoryId`, and `brandId`, keyword search (`q`), price sorting (`sortBy`), pagination (`page`, `pageSize`), valid product detail (`200`), and nonexistent product ID (`404`).
- **Cart (`GET/POST/PUT/DELETE /api/cart/{userId}...`)**:
  - Get own cart (`200`), add valid product variant (`201`), update item quantity (`200`), zero-quantity item removal (`200`), remove item (`200`), clear cart (`200`).
  - Negative & auth cases: nonexistent variant/item (`404`), zero/negative quantity or exceeding stock (`400`), missing/invalid token (`401`), mismatched `userId` (`403`).
- **Orders (`POST /api/orders/{userId}`, `GET /api/orders/...`, `PUT /api/orders/{orderId}/cancel/user/{userId}`)**:
  - Checkout with valid shipping info (`201`, verifies `Pending`/`Unpaid`, `shippingFee`, `totalAmount`, stock decrement, and empty cart).
  - Auth & validation: missing/invalid token (`401`), mismatched `userId` (`403`), empty cart, invalid `addressId` (`404`), missing shipping fields (`400`), insufficient stock (`400`) with transaction rollback verification.
  - Get order details, list user orders with cross-user data isolation, cancel `Pending` order with stock restoration (`200`), and negative cancel cases (already cancelled `400`, nonexistent/other user's order `404`).
- **Response Validation**: Status codes, response body fields, business state transitions, and stock/cart side effects verified using Hamcrest matchers and TestNG assertions.

## Project Structure

```text
demo/
├── pom.xml                                      # Maven dependencies and Surefire/Allure configuration
├── testng.xml                                   # TestNG suite (Smoke, User Regression, Admin Regression)
└── src/
    ├── main/java/com/example/
    │   ├── models/                              # UI domain & form data models (Checkout, Order, admin/*)
    │   ├── page/                                # Page Object Model classes (BasePage, user pages, admin/*)
    │   └── utils/                               # Shared UI utilities (PriceUtils)
    └── test/
        ├── resources/
        │   ├── config.properties                # Environment configuration (base.url)
        │   └── testdata/                        # Static test assets (e.g., upload images)
        └── java/com/example/testing/
            ├── api/                             # Rest Assured API testing layer
            │   ├── base/                        # BaseApiTest with shared RequestSpecification
            │   ├── config/                      # ApiConfig (API BASE_URL)
            │   ├── helpers/                     # API request helpers & response readers/assertions
            │   ├── models/                      # Data-driven API test models (auth, cart, order, product)
            │   └── tests/                       # API test classes (auth, cart, order, product)
            ├── admin/                           # Admin panel UI test classes
            └── *.java                           # User UI test classes, BaseTest, BaseFlowTest, ConfigReader, TestListener
```

## How to Setup & Run

### Prerequisites
- **JDK 17** or higher
- **Maven 3.8+**
- **Google Chrome** (ChromeDriver is managed automatically by WebDriverManager)

### Setup
1. Clone the repository and navigate to the Maven module:
   ```bash
   git clone <your-repo-url>
   cd demo
   ```
2. Configure `src/test/resources/config.properties` (required key for UI tests):
   ```properties
   base.url=https://shoes-shop-bice.vercel.app
   ```
   - `base.url` can also be overridden at runtime via `-Dbase.url=<url>` or the `BASE_URL` environment variable.
   - API tests read `ApiConfig.BASE_URL` (`https://shoes-shop-d713.onrender.com`).

### Run Tests
- **Run full `testng.xml` suite (UI Smoke, User Regression, Admin Regression):**
  ```bash
  mvn clean test
  ```
- **Run UI tests by TestNG group:**
  ```bash
  mvn test -Dgroups=smoke
  mvn test -Dgroups=regression
  mvn test -Dgroups=admin
  ```
- **Run API tests (Rest Assured):**
  ```bash
  # Run all API tests
  mvn test -Dtest="com.example.testing.api.tests.**.*"

  # Run a specific API test class (e.g., OrderTest)
  mvn test -Dtest=com.example.testing.api.tests.order.OrderTest
  ```

### View Allure Report
Allure results are written to `demo/target/allure-results`. Generate and open the report with:
```bash
allure serve target/allure-results
```

## Test Reports & Execution Proof

> Failure screenshots are captured automatically by `TestListener` to `test-output/screenshots/` and attached to Allure reports.

![Allure Report](docs/images/allure-report.png)

![Failed Test Screenshot](docs/images/failed-test.png)

![API Test Result](docs/images/api-test-result.png)

### Screenshots Still Needed
Capture and save the following images in `docs/images/` at the repository root:
1. `docs/images/allure-report.png` — Allure overview dashboard after a test run.
2. `docs/images/failed-test.png` — Sample failure screenshot or Allure failure attachment.
3. `docs/images/api-test-result.png` — Terminal/Allure output from running the Rest Assured API tests.
