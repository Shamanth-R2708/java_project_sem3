# Oota: Food Donation Management System

Oota (ಊಟ, Kannada for "a meal") connects restaurants, hotels and individuals who have surplus food with NGOs and
families who need it.

**[Open the live app](https://oota-food-donation.onrender.com)**. The first visit can take about a minute while the free server wakes up.

- **Course:** Object-Oriented Programming with Java (25BCSIC302), SDG-based mini project
- **Problem statement:** 3, Food Donation Management System
- **SDG:** 2, Zero Hunger

![Landing page](docs/screenshots/landing.png)

## Run it

You need a **JDK, version 17 or newer**. Maven and the database need no installation.

```
winget install EclipseAdoptium.Temurin.21.JDK
```

Open a new terminal in this folder, then:

| System | Command |
|---|---|
| Windows | `run.bat` (or double-click it) |
| macOS / Linux | `./mvnw spring-boot:run` |

Open <http://localhost:8080>. The first start downloads libraries, so it needs internet and takes longer.

### Sample accounts

The sign-in page has a button for the main ones. The password for all of them is `oota1234`.

| Email | Role |
|---|---|
| `restaurant@oota.demo`, `hotel@oota.demo` | Verified food businesses |
| `donor@oota.demo` | Individual donor |
| `ngo@oota.demo` | Verified NGO |
| `family@oota.demo` | Individual recipient |
| `newngo@oota.demo`, `newcafe@oota.demo` | Waiting for verification |
| `admin@oota.demo` | Admin |

All people, organisations and registration numbers in the sample data are fictional. Cooked-food samples expire within
hours, as real ones would. To get a fresh set, choose **Reset app** on the sign-in page. It deletes all accounts and
listings and restores the samples. Anyone who can open the page can use it, so it works only while `oota.demo-data`
is on.

### The simulation

On the sign-in page, choose **Start the simulation**. It plays one afternoon in 17 steps, with the hotel, NGO, family
and admin on one screen. It shows alerts travelling between accounts, servings being reserved and collected, unsafe
food and a wrong code being refused, and the Java call and OOP concept behind each step.

![Simulation](docs/screenshots/simulation.png)

- **Play** runs it by itself in about three minutes. **Next** and **Back**, the arrow keys or a presentation clicker
  move one step at a time. Space plays and pauses.
- It runs the real domain classes (`service/SimulationStory.java`) in memory, so the limits, counts and refusals are
  the app's own. The names and times are scripted, and nothing is saved to the database.

### A five-minute live demonstration

Use **Switch account** in the header to move between sample accounts in one window.

1. Sign in as **Restaurant**. Choose *List food* and post a cooked meal.
2. Switch to **NGO**. Open the new listing and request some servings.
3. Switch back to the restaurant and accept the request. The servings are now reserved.
4. As the NGO, open *Requests*. It shows the address and a 6-digit pickup code.
5. As the restaurant, enter a wrong code (it is refused), then the right one. The impact chart updates.
6. As the NGO, rate the food.
7. Switch to **Admin** and verify a waiting organisation.

## Put it online

[![Deploy to Render](https://render.com/images/deploy-to-render-button.svg)](https://render.com/deploy?repo=https://github.com/Shamanth-R2708/java_project_sem3)

Choose the button, sign in to Render with GitHub and approve the free plan. Render builds the `Dockerfile` and gives
you a public link.

- After 15 minutes without visitors, a free server sleeps. The next visitor waits while it starts.
- The online copy keeps data in memory. It returns to the sample accounts whenever the server restarts.
- All visitors share the same data, and anyone can use **Reset app**. Use made-up details when you create accounts.

## How it supports SDG 2

SDG 2 aims to end hunger and give everyone access to safe, nutritious and sufficient food all year round (target 2.1).

| Barrier | What Oota does |
|---|---|
| People with surplus food don't know who needs it | Notifies every eligible recipient in the city when food is listed |
| Cooked food spoils quickly | Sets a safe limit for each food type and closes listings at the deadline |
| Large organisations could take everything | Limits each request by how many people the recipient feeds |
| Trust between strangers | Admin verification, pickup codes and ratings |
| Impact is hard to see | Shows servings shared and estimated food and emissions saved |

It also supports target 12.3 of SDG 12, which aims to halve food waste.

## How the food moves

```mermaid
flowchart LR
  A[Donor lists food] --> B[Recipients are notified]
  B --> C[Recipient requests servings]
  C --> D{Donor answers}
  D -- Decline --> E[Request closed]
  D -- Accept --> F[Servings reserved, code issued]
  F --> G[Donor enters code at handover]
  G --> H[Collected and rated]
  F -- Cancelled --> I[Servings return to the listing]
  A -- Deadline passes --> J[Listing closed automatically]
```

## OOP concepts and where to find them

All paths are under `src/main/java/com/oota`.

| Concept | Where | What it does |
|---|---|---|
| Classes and objects | `model/FoodRequest.java` | Each request is an object that follows its own life from pending to collected |
| Encapsulation | `model/Donation.java` | Serving counts are private and change only through `reserve()`, `release()` and `recordCollection()`, so they can't go negative |
| Inheritance | `model/User.java` and subclasses | `User` → `Donor` → `FoodBusiness` → `Restaurant`, `Hotel` |
| Abstraction | `User`, `Donation` (abstract classes); `Verifiable`, `MatchingStrategy` (interfaces) | Say what every type must do, and leave how to the subclass |
| Polymorphism | `service/DonationFactory.java` | Calls `donation.getSafeUntil()` without knowing whether it is a meal, produce or a packet |
| Constructors | `model/CookedMeal.java`, `model/FoodRequest.java` | Overloaded and chained with `this(...)` and `super(...)` |
| Method overloading | `service/NotificationService.java`, `service/ImpactCalculator.java` | `send(...)` for one person, a listing or many people; `foodKg(...)` for a number or a collection |
| Method overriding | `model/Ngo.java`, `model/FoodBusiness.java` | `canTransact()` also requires verification; individuals keep the version in `User` |

```mermaid
classDiagram
  class User { <<abstract>> +getRole()* +canTransact() }
  class Donor { <<abstract>> +getMaxServingsPerDonation()* }
  class FoodBusiness { <<abstract>> +canTransact() }
  class Recipient { <<abstract>> +getMaxServingsPerRequest()* }
  class Verifiable { <<interface>> +isVerified() }
  User <|-- Donor
  User <|-- Recipient
  User <|-- Admin
  Donor <|-- FoodBusiness
  Donor <|-- IndividualDonor
  FoodBusiness <|-- Restaurant
  FoodBusiness <|-- Hotel
  Recipient <|-- Ngo
  Recipient <|-- IndividualRecipient
  Verifiable <|.. FoodBusiness
  Verifiable <|.. Ngo
  class Donation { <<abstract>> +getSafeUntil()* +reserve() +release() }
  Donation <|-- CookedMeal
  Donation <|-- FreshProduce
  Donation <|-- PackagedFood
  Donor "1" --> "*" Donation
  Donation "1" --> "*" FoodRequest
  Recipient "1" --> "*" FoodRequest
```

## How it is built

| Layer | Technology | Folder |
|---|---|---|
| Front end | HTML, CSS and JavaScript modules, no build step | `src/main/resources/static` |
| REST API | Spring Boot 4 | `web`, `dto` |
| Business rules | Plain Java and Spring services | `service`, `matching`, `model` |
| Database | Spring Data JPA with H2, saved to `./data` | `repository` |
| Security | Spring Security | `config` |

**Safe limits used by the app:** cooked food 4 hours at room temperature or 24 hours refrigerated, fruit and vegetables
3 days, packaged food until its best-before date. These are this project's own cautious settings, not a legal standard.

**Security:** BCrypt password hashes, session cookies that scripts can't read, CSRF tokens, role checks on every API
path, ownership checks on every record, login attempt limits, escaped output and a content security policy. Exact
addresses and phone numbers are shared only after a request is accepted.

**Impact estimates:** 0.42 kg per serving (WRAP) and 2.5 kg CO₂e per kg of food wasted (derived from FAO's Food Wastage
Footprint: 3.3 Gt CO₂e for 1.3 Gt of food).

## Tests

```
mvnw.cmd test      (Windows)
./mvnw test        (macOS / Linux)
```

They cover the domain rules and complete journeys through the real API: donation to handover, food safety, expiry,
roles and ownership, verification, suspension and login limits.

## Before using it for real

- Set `oota.demo-data=false` in `application.properties`; the sample passwords are public.
- Set `OOTA_ADMIN_EMAIL` and `OOTA_ADMIN_PASSWORD` to create your own admin on first start.
- Serve it over HTTPS, and move from H2 to a database server such as MySQL.
- Admins compare FSSAI and NGO numbers by hand. The app does not check them against government records.

## Screenshots

| Find food | Pickup code |
|---|---|
| ![Find food](docs/screenshots/find-food.png) | ![Pickup code](docs/screenshots/pickup-code.png) |

| Donor dashboard | Admin |
|---|---|
| ![Donor dashboard](docs/screenshots/donor-dashboard.png) | ![Admin](docs/screenshots/admin.png) |

The Anek typefaces by Ek Type are used under the SIL Open Font License (`static/fonts/OFL.txt`).
