# Taxi Ride Management Backend

Backend-сервис для управления поездками такси: пользователи, водители, машины, тарифы, поездки, отмена поездки, оплата и обработка конкурентных изменений.

Swagger UI: `http://localhost:8080/swagger-ui.html`

## Схема сущностей

```plantuml
@startuml
entity users {
  * id : bigint
  --
  email : varchar
  password_hash : varchar
  role : varchar
  balance : decimal
  phone : varchar
  created_at : timestamp
}

entity vehicles {
  * id : bigint
  --
  brand : varchar
  model : varchar
  license_plate : varchar
  comfort_class : varchar
  created_at : timestamp
}

entity driver_profiles {
  * id : bigint
  --
  user_id : bigint
  vehicle_id : bigint
  available : boolean
  latitude : decimal
  longitude : decimal
  rating : decimal
  updated_at : timestamp
}

entity rides {
  * id : bigint
  --
  version : bigint
  passenger_id : bigint
  driver_id : bigint
  status : varchar
  requested_class : varchar
  from_address : varchar
  to_address : varchar
  pickup_latitude : decimal
  pickup_longitude : decimal
  destination_latitude : decimal
  destination_longitude : decimal
  price : decimal
  created_at : timestamp
  updated_at : timestamp
}

entity tariffs {
  * id : bigint
  --
  comfort_class : varchar
  base_rate : decimal
  per_km_rate : decimal
  per_minute_rate : decimal
}

entity payments {
  * id : bigint
  --
  ride_id : bigint
  amount : decimal
  status : varchar
  idempotency_key : varchar
  created_at : timestamp
}

entity ratings {
  * id : bigint
  --
  driver_id : bigint
  ride_id : bigint
  rating_value : decimal
  created_at : timestamp
}

users ||--o| driver_profiles
vehicles ||--o| driver_profiles
users ||--o{ rides
driver_profiles ||--o{ rides
rides ||--o| payments
driver_profiles ||--o{ ratings
rides ||--o| ratings
@enduml
```

## Архитектурные решения

`@ConfigurationProperties(prefix = "taxi.business")` используется для всех бизнес-констант. Значения штрафных окон, архивирования и коэффициентов не зашиты в Java-коде, поэтому их можно менять через `application.yml` или переменные окружения без перекомпиляции проекта.

`@Version` в сущности `Ride` включает Optimistic Locking. Это защищает поездку от двойной отмены, двойной оплаты и других конфликтов, когда два запроса одновременно меняют одну и ту же запись. При конфликте Spring выбрасывает `ObjectOptimisticLockingFailureException`, а API возвращает HTTP 409.

Инициализация данных выполняется только через Flyway SQL-миграции. В проекте нет `@PostConstruct`, `CommandLineRunner` или Java-based seed-логики.

Валидация входных DTO выполняется через `jakarta.validation`: `@NotBlank`, `@Size`, `@Min`, `@Max`, `@Pattern`, `@Email`, `@Positive`.

Логирование выполняется через Lombok `@Slf4j`: бизнес-действия пишутся через `log.info`, ошибки — через `log.error` с передачей исключения.

## Запуск

```bash
docker compose up --build
```

```bash
mvn test
```

## Примеры curl

### 1. CRUD: создать пользователя

```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "email": "new.passenger@example.com",
    "password": "password123",
    "role": "PASSENGER",
    "phone": "+79990000010"
  }'
```

### 2. CRUD: получить список машин

```bash
curl -X GET http://localhost:8080/api/vehicles
```

### 3. CRUD: обновить тариф

```bash
curl -X PUT http://localhost:8080/api/tariffs/1 \
  -H "Content-Type: application/json" \
  -d '{
    "comfortClass": "COMFORT",
    "baseRate": 249.00,
    "perKmRate": 30.00,
    "perMinuteRate": 14.00
  }'
```

### 4. Бизнес-операция: создать поездку

```bash
curl -X POST http://localhost:8080/api/rides \
  -H "Content-Type: application/json" \
  -d '{
    "passengerId": 1,
    "requestedClass": "COMFORT",
    "fromAddress": "Tverskaya Street 1",
    "toAddress": "Arbat Street 10",
    "pickupLatitude": "55.755864",
    "pickupLongitude": "37.617698",
    "destinationLatitude": "55.751244",
    "destinationLongitude": "37.618423",
    "estimatedPrice": 750.00
  }'
```

### 5. Бизнес-операция: отменить поездку

```bash
curl -X POST "http://localhost:8080/api/rides/1/cancel?userId=1"
```

### 6. Бизнес-операция: оплатить поездку

```bash
curl -X POST http://localhost:8080/api/payments/rides/1/pay \
  -H "Content-Type: application/json" \
  -H "Idempotency-Key: pay-ride-1-001" \
  -d '{
    "userId": 1
  }'
```
