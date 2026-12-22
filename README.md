# THE PARIDA Real Estate · Selenium Java

The suite has 20 public browser tests and 32 isolated workflow tests. The second group uses synthetic accounts and a disposable local app. The [HTML report](evidence/THE_PARIDA_Real_Estate_Full_Test_Results.html) and sanitized JUnit evidence document a dated run. Download the report and open it locally to view the formatted tables. Maven writes fresh results to target/surefire-reports.

## Run from the extracted project root

Use JDK 17 or later, Maven 3.9, Google Chrome and a matching ChromeDriver on PATH. Selenium Manager can resolve the driver when internet access permits. The first Maven run needs access to Maven Central.

For the 20 public checks without the private fixture, run `mvn test`. The full 52-case run additionally requires the private Node.js 24 fixture.

The isolated tests require a private local runner on localhost port 8789. That runner and the Worker are excluded from this public repository. Configure QA_LOCAL_ADMIN, QA_LOCAL_PASSWORD, QA_LOCAL_PHONE and QA_LOCAL_PAYEE in the test process to match the temporary runner. Use synthetic data only. Never enter real credentials, phone numbers or payment addresses.

1. Start your private test runner with a fresh in-memory database.
2. Open a second terminal in the same folder and run `mvn test -Dlocal=true -DforkCount=3` for all 52 tests. In PowerShell quote each -D argument. The public classes need internet access.
3. Stop the server with Ctrl+C. Restart it for every run to create a clean database. Run whole test classes in method order. Several scenarios depend on records created in earlier steps. Do not enable method parallelism.

For public checks only, run `mvn test -Dtest=RealEstateTest,AccountTest,PortfolioTest`. To run only the isolated group use `mvn test -Dlocal=true -Dtest=SessionTest,WorkspaceTest,CheckoutTest,FreeTeamTest` with the server running. A bare mvn test leaves the local group disabled. Optional -Dbase=https://staging.example.org changes only the public origin. It must serve /realestate/ and the same links.

## Coverage

| Test class | IDs | Target |
|---|---|---|
| RealEstateTest | RE01–08 | Public login and registration |
| AccountTest | RE09–14 | Public recovery, legal dialogs and forms |
| PortfolioTest | RE15–20 | Public pricing and contact form |
| SessionTest | RE21–25 | Local owner account and session |
| CheckoutTest | RE26–28, RE51–52 | Local payment request and manual review |
| WorkspaceTest | RE29–43, RE50 | Local property, lease, CRM, project, finance, documents and downloads |
| FreeTeamTest | RE44–49 | Local staff invites, preferences and temporary portfolios |

## Environment and limits

The public target starts at https://www.theparida.com/realestate/. Public tests stop before submitting data. The separately maintained local fixture is based on the saved Version 1 Worker. It uses fictional payment and admin contact details. The local runner maps the staging origin to localhost, supplies a temporary SQLite implementation of the D1 calls and uses a local test double for Turnstile. Core tables were inferred from the Worker's queries. It never sends bank requests or real invitations. The app runs locally with a test-only administrator. Never deploy the fixture or server.

The local workflow tests use Selenium for interactions and also read the local workspace response to check persistence. XLSX checks inspect workbook XML, CSV and JSON checks look for expected values, and Selenium print checks PDF output format and size. They do not certify every formula, visual layout or the OS print dialog.

Live authenticated operations, production D1, Google OAuth, Turnstile verification, password reset email delivery, actual bank settlement and physical mobile devices have not been verified. The archived build can differ from the live app. These tests do not constitute a security review.

The isolated Linux run used CHROME_BIN, QA_PROXY and QA_CONTAINER=yes. The last setting disables Chrome sandboxing and certificate validation in that runner. Leave these settings unset for normal desktop use. Test with synthetic data only.

## Test results

The dated HTML report and JUnit records cover all 52 cases. The 32 isolated results describe a private test run. Public contributors can reproduce the 20 live public checks without the private environment.

Keep local runners, credentials, app source, raw logs and build output outside this repository.
