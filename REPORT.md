# SKY LUX: отчёт

## Как запустить
Открыть папку в IntelliJ (Java 17) и запустить HelicopterFlightApplication. Сайт: http://localhost:8080

## Добавлено
- Страницы Helicopters (фильтры, сортировка), Photoshoots, Sell, Partner
- Галереи вертолётов и туров, карты маршрутов (Leaflet)
- Команда на About, отзывы с управлением в админке
- Тёмная и светлая тема

## Улучшено
- Дизайн и главная страница
- База H2 сохраняется в файле data/

## Изменённые файлы
- templates/: home, fragments, about, helicopter-details, tour-details и новые страницы
- java/: HelicopterController, InquiryType и новые контроллеры, DatabaseSetup, UploadConfig
- resources/: style.css, js/, images/, schema.sql, data.sql, application.properties, messages

## Зависимости
В pom.xml новые не добавлялись. Leaflet, OpenStreetMap и шрифты загружаются из интернета.

## Ещё не сделано
- Админка: Analytics, Customers, Team, Photoshoot packages, уведомления, управление доступом
- Загрузка нескольких фото вертолётов и туров, точки карт из админки
- Переводы части новых надписей
