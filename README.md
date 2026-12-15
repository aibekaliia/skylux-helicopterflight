# SkyLux

A website for **helicopter rent, helicopter sale and helicopter tours in Kyrgyzstan**
(Spring Boot, JdbcTemplate, H2, Thymeleaf, 10 languages, AI assistant).

## What the site can do

**Visitor / customer**
- Browse helicopters for rent and for sale, and tours by region (Bishkek, Ala-Archa, Issyk-Kul, Jeti-Oguz, Tamga, Song-Kol, Karakol).
- Send a **request**: free consultation, buy request, or a question about a tour. The admin contacts the customer.
- Register and log in. Book a **tour date** or a **helicopter flight** and pay by card (demo payment).
- Personal account: next trip with a days-left countdown and packing tips, history of bookings, cancellation up to 48 hours before.
- FAQ and a **chat assistant** (AI) that answers from the data of the site.
- 10 languages: English, Russian, Kyrgyz, Korean, German, Italian, Portuguese, Spanish, Chinese, Japanese (switcher in the top bar).

**Admin**
- Sees all requests (with email and WhatsApp links) and changes their status.
- Sees all bookings and can complete or cancel them.
- Manages helicopters, tours (photos, texts in EN/RU/KY, helicopters, departure dates).
- Changes **WhatsApp link, email, phone, address, Instagram and hero video** in *Settings*.

## Run
Needs Java 17+ and Maven (IntelliJ has both).
```bash
mvn spring-boot:run
```
Open http://localhost:8080

| What | Where |
|---|---|
| Site | http://localhost:8080 |
| Admin login | http://localhost:8080/login with `admin@helicopterflight.kg` / `admin123` (then /admin) |
| H2 console | http://localhost:8080/h2-console, JDBC URL `jdbc:h2:file:hfdb`, user `sa`, empty password |

The database is file-based (`./data/hfbd`): `schema.sql` and `data.sql` run only on first start, and all new 
booking are saved between restarts. All prices, phone numbers and links in `data.sql` are samples. Channe them inthe Admin panel.  
All prices, phone numbers and links in `data.sql` are **samples**. Change them in the Admin panel.

## Demo payment (no real money)
Card `4242 4242 4242 4242`, any future date (for example 12/30), any CVV works. A card ending with `0002` is declined.
Card data is used only in memory for the payment. Only a reference and the last 4 digits are saved.
To use a real provider later, write a new class that implements `PaymentGateway`.

## AI assistant
The assistant sends the question and the data of the site (tours, helicopters, FAQ, contacts) to the AI API.
It needs an API key. **Never write the key in the code or push it to GitHub.** Set it as an environment variable:

- IntelliJ: Run > Edit Configurations > Environment variables: `ANTHROPIC_API_KEY=your_key`
- Terminal (Mac/Linux): `export ANTHROPIC_API_KEY=your_key` and then `mvn spring-boot:run`
- Terminal (Windows PowerShell): `$env:ANTHROPIC_API_KEY="your_key"`

Optional: `AI_MODEL` changes the model name (default in `application.properties`).
Without a key (or when the API fails) the assistant still answers with a simple search in the FAQ and tours. API requests are paid.

## Photos and video
- Put photos in `src/main/resources/static/images/` (for example `r44.jpg`) and write `/images/r44.jpg` in the Admin form, or paste any image link.
  Without a photo a nice placeholder picture is shown.
- Hero video: put `hero.mp4` in `src/main/resources/static/videos/` and write `/videos/hero.mp4` in *Admin > Settings*, or paste a link to a video file.

## Languages
- Interface texts: `src/main/resources/messages_xx.properties` (xx = ru, ky, ko, de, it, pt, es, zh, ja). Native speakers should check the translations.
- Texts of tours, helicopters and FAQ are in the table `translation`. English, Russian and Kyrgyz are filled; other languages show the English text.
  The admin can edit EN/RU/KY in the forms.

## Architecture
`Controller -> Service -> Repository (JdbcTemplate) -> H2`

| Package | Content |
|---|---|
| `model` | `Localized` (base), `Vehicle` (abstract) -> `Helicopter`, `Tour`, `TourDeparture`, `Region`, `FaqItem`, `AppUser`, `Booking`, `Inquiry`, enums |
| `repository` | interfaces and JdbcTemplate implementations |
| `service` | business rules: booking, seats, payment, translations, AI chat |
| `payment` | `PaymentGateway` (interface) and `MockPaymentGateway` |
| `controller.customer` / `controller.admin` | web layer |
| `config` | language switch, login and admin interceptors, global model data |
| `exception` | own exceptions and the error page handler |

Relationships: User 1:N Booking, Region 1:N Tour, Tour 1:N TourDeparture, TourDeparture 1:N Booking,
Helicopter 1:N Booking, **Tour N:M Helicopter** (`tour_helicopter`).

## Main endpoints
**Customer:** `GET /`, `/rent`, `/rent/{id}`, `/buy`, `/buy/{id}`, `/tours?region=`, `/tours/{id}`, `/faq`, `/consultation`,
`POST /inquiries`, `/login`, `/register`, `POST /logout`,
`GET/POST /checkout/tour/{departureId}`, `GET/POST /checkout/rent/{helicopterId}`,
`GET /account`, `GET /account/bookings/{id}`, `POST /account/bookings/{id}/cancel`, `POST /api/chat`. Any page: `?lang=ru`.

**Admin:** `/admin`, `/admin/inquiries`, `/admin/bookings`, `/admin/helicopters`, `/admin/tours` (+ departures), `/admin/settings`.

## Security notes
Passwords are stored as BCrypt hashes. Admin pages need the ADMIN role. Change the admin password in `application.properties` before showing the site to anyone.
## Repository
https://github.com/aibekaliia/skylux-helicopterflight
## Author
Aliia Aibek, COMCEH-25
