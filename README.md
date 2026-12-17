# Harbor | Pension portal practice project

Start with one task. Register a fictional account, sign in and prove that only the signed-in account can see its members. The complete working example lets you compare your code as you learn.

## Run the example

Use JDK 17, Maven 3.9 and Node.js 22 or 24 with npm. Check with `java -version`, `mvn -v`, `node -v` and `npm -v`. The first build downloads dependencies. Use two terminal windows, each starting in the extracted pension-portal folder.

Terminal 1 runs the backend.

```sh
cd backend
mvn test
mvn spring-boot:run
```

Terminal 2 runs the React app.

```sh
cd frontend
npm ci
npm run dev
```

Visit http://127.0.0.1:5173. Keep this host throughout the exercise. The Vite proxy sends /api calls to Spring Boot on 127.0.0.1 port 8080. Stop each server with Ctrl+C. Run `npm run build` in frontend to check the production build.

## Integrate with a Spring Initializr project you already created

If you have a clean Maven project, keep your own Spring Boot entry point and Maven wrapper. The example uses Boot 3.5.8, Java 17 and jakarta imports. Check your parent version before merging. With a different Boot major version, run this example separately first. Keep your own files in version control and merge changes individually.

1. Place the frontend folder beside your backend folder. Its package.json and vite.config.js are already present. No extra React scaffolding is needed.
2. Compare pom.xml files. Keep Web MVC, Data JPA and H2. Add spring-boot-starter-security and spring-boot-starter-validation if missing. The tests also use spring-boot-starter-test and org.springframework.security:spring-security-test with test scope. This example gets Hibernate through Data JPA. The MySQL driver is optional.
3. In your backend, find the package of the class annotated with @SpringBootApplication. Under that package, copy the auth, config, controller, dto, exception, model, repository and service directories from backend/src/main/java/com/sadhik/pension. Replace com.sadhik.pension in package and import lines with your root package. Use one main class and merge any existing security filter chain or controller mappings. The registration service creates practice members so it needs the member classes too.
4. Compare application.properties. Keep your own settings where appropriate. For a disposable H2 exercise, use the supplied in-memory URL. Never use create-drop against data you want to retain. Keep the H2 console disabled for this login exercise. Copy the test source and test resources, adjusting its root package as well.
5. Run from the directory containing pom.xml with `./mvnw spring-boot:run` if you already have the wrapper. If your API listens on a different port, update frontend/vite.config.js and restart Vite.

## Lesson 1 | Follow one registration

Open browser DevTools, choose Network and filter by Fetch/XHR. Sign out first. Choose Create account. Use a fictional email such as learner@example.com and a new test password of at least 12 characters. Never use employer data or a real password. Do not share request bodies or cookies.

1. Open frontend/src/AuthForm.jsx. The form calls handleSubmit. event.preventDefault() keeps the browser on the page. The email is controlled by React state. The password comes from FormData for this submission.
2. In frontend/src/api.js, inspect request(). Before a write it fetches /api/auth/csrf and copies the returned token into the named header. The browser handles the session cookie. The registration body is JSON with fullName, email and password.
3. Put a breakpoint in AuthController.register(). Spring MVC converts the JSON to RegisterRequest and validates the fields. See what happens if you enter a blank name using spaces.
4. Step into AccountService.register(). It normalizes the email, checks for duplicates, hashes the password with BCrypt, saves an Account and inserts three fictional members in the same transaction. A failed transaction rolls back the changes. Follow the Hibernate SQL in the terminal.
5. Inspect the 201 response. AccountView returns only fullName and email. The form switches to sign-in. Registration and authentication are separate steps.

## Lesson 2 | Follow one login

1. Try a wrong password. The login response should be 401. Try the correct password. In AuthForm.jsx, URLSearchParams sends fields as form data. SecurityConfig configures the email field and login URL. Spring Security processes login before MVC, so there is no login method in AuthController.
2. Set a breakpoint inside the UserDetailsService lambda in SecurityConfig. It loads the account using AccountRepository. Spring Security checks the password and associates the authenticated user with the session. The 204 response has no JSON body.
3. The browser sends its session cookie on the next request. GET /api/auth/me returns the account. React renders Dashboard. Reload the page and observe main.jsx asking /me again. The session survives an ordinary refresh.
4. In Dashboard.jsx, refresh() requests members and claims together. The selected member triggers a separate estimate request. In PensionService, follow accounts.current() and findByIdAndOwner(). The server derives the owner from the authenticated identity.
5. Sign out and open http://127.0.0.1:5173/api/members in the same browser. Check Network for 401. An empty body is expected. Sign in again to see 200. Use a private window and a second account to test data separation. Both accounts start with the same sample names but different member IDs.

## API checklist

| Method and path | Expected behavior |
| --- | --- |
| GET /api/auth/csrf | 200, token and header name |
| POST /api/auth/register | JSON, 201 on success, 400 for invalid fields or 409 for duplicate email |
| POST /api/auth/login | Form fields email and password, 204 on success or 401 for bad credentials |
| GET /api/auth/me | 200 with the current profile or 401 while signed out |
| POST /api/auth/logout | 204, ends session |
| GET /api/members | 200, own practice members |
| POST /api/members | JSON with name, birthDate (YYYY-MM-DD), yearsOfService and monthlySalary |
| GET /api/members/{id} | Member details or 404 for an unknown or unowned ID |
| GET /api/members/{id}/estimate | Fictional eligibility and monthly amount |
| GET /api/claims | Own practice claim history |
| POST /api/claims | JSON with memberId, 201 on success or 409 for a duplicate |
| PATCH /api/claims/{id}/decision | JSON with status APPROVED or REJECTED |

All writes require the current CSRF token and matching session. A 403 can indicate a missing token. The initial /me returning 401 is normal when signed out. A Vite proxy connection error usually means the backend is down or the target port differs. If Maven reports a missing POM, run it from the backend folder.

## Your first React change

Add a Confirm password field only in registration mode. Compare its value with password before calling request(). On a mismatch show an error and return immediately. Confirm in Network that there is no registration POST on mismatch. Keep the confirmation value out of the JSON request.

## Practice limits

Use locally with fictional data. The default H2 database resets when Spring Boot stops. The optional mysql profile expects an existing pension_db database and DB_PASSWORD, with optional DB_USER and DB_URL. Its schema update setting is for local practice. This exercise allows one account to simulate both submission and review inside its own workspace. There is one claim per member, even after rejection. The fictional calculation uses age 60 and 10 service years, then salary times years times 1.5%, capped at 60% of salary. There are no real payments, external UPoint integration, production role separation, email verification, password reset or login throttling.

Further reading from Spring Security

- https://docs.spring.io/spring-security/reference/6.5/servlet/authentication/passwords/form.html
- https://docs.spring.io/spring-security/reference/6.5/servlet/exploits/csrf.html
