# Анализ и проектиране на системата
**Тема:** XVII. Сервиз за електронна техника

---

## 1. Задание на проекта
Да се разработи информационна система **„Сервиз за електронна техника“** като **Spring приложение**, позволяващо множествен достъп и съхранение/обработка на данни за устройства, диагностика и ремонти.

* **Потребители и роли:** администратор, приемчик, техник и клиент.
* **Операции за работа с потребители:**
  * създаване на приемчици и техници от администратор;
  * регистриране на клиенти от приемчик;
  * поддържане на специализации на техниците по категории устройства.
* **Операции за работа със сервизни заявки:**
  * приемане на устройство (категория, марка, модел, сериен номер, комплектовка);
  * създаване на заявка с описан дефект и гаранционен статус;
  * назначаване на техник, диагностика и изготвяне на ценова оферта;
  * потвърждаване или отказ на офертата от клиента преди платен ремонт;
  * отчитане на вложени части, тестове след ремонта и предаване с приемателен протокол.
* **Справки по произволен период:**
  * заявки по статус, категория устройство и техник;
  * ремонтна история по сериен номер;
  * използвани части и стойност на извършените ремонти;
  * повторни ремонти и отказани оферти.
* **Известия за събития:**
  * оферта, очакваща потвърждение от клиент;
  * ремонтирано устройство, готово за получаване;
  * заявка със забавено изпълнение.
* **AI функционалност:** поне една функция с изкуствен интелект, свързана с темата на проекта и достъпна директно през потребителския интерфейс.

---

## 2. Анализ на проблема

### 2.1. Функционални изисквания (ФР)

| Код | Роля | Описание на изискването |
| :---: | :--- | :--- |
| **ФР-01** | Администратор | Създава, редактира и деактивира акаунти на приемчици и техници. |
| **ФР-02** | Администратор | Управлява категориите устройства и поддържа специализациите на техниците по категории. |
| **ФР-03** | Администратор | Управлява номенклатурата на резервните части (име, каталожен номер, единична цена, наличност). |
| **ФР-04** | Приемчик | Регистрира клиентски акаунти и редактира данните за контакт на клиентите. |
| **ФР-05** | Приемчик | Приема устройство с категория, марка, модел, уникален сериен номер и комплектовка, обвързано с клиент. |
| **ФР-06** | Приемчик | Създава сервизна заявка с описание на дефекта, гаранционен статус (гаранционна/платена) и очакван срок на изпълнение. |
| **ФР-07** | Приемчик / Админ. | Назначава техник към заявка съобразно специализацията му за съответната категория устройство. |
| **ФР-08** | Техник | Извършва диагностика и въвежда ценова оферта (цена на труд и ориентировъчна цена на части). |
| **ФР-09** | Клиент | Потвърждава или отказва предложената оферта преди започване на платен ремонт. |
| **ФР-10** | Техник | Отчита реално вложени резервни части (количество и цена към момента на ремонта) и резултати от тестовете след ремонт. |
| **ФР-11** | Приемчик | Предава устройството (ремонтирано или отказано) на клиента и генерира приемателен протокол. |
| **ФР-12** | Админ. / Приемчик | Генерира справка за заявки по произволен период, филтрирана по статус, категория устройство и техник. |
| **ФР-13** | Админ. / Приемчик | Генерира справка за пълната ремонтна история по сериен номер за избран период. |
| **ФР-14** | Админ. / Приемчик | Генерира справка за използвани части и обща стойност на извършените ремонти за период. |
| **ФР-15** | Админ. / Приемчик | Генерира справка за повторни ремонти (повтарящ се сериен номер в периода) и отказани оферти. |
| **ФР-16** | Всички роли | Получава вътрешни известия за: оферта очакваща потвърждение, устройство готово за получаване и забавена заявка. |
| **ФР-17** | Всички роли | Преглежда само заявките и операциите, разрешени за съответната роля (клиентът вижда само своите устройства/заявки; техникът — назначените му). |
| **ФР-18** | Техник | Чрез бутон в екрана за диагностика изисква **AI препоръка** (вероятна причина, стъпки за проверка, възможни части), без автоматично записване в заявката. |

### 2.2. Основни правила от предметната област
1. Платена сервизна заявка **не може** да премине в статус `IN_REPAIR` без изрично потвърдена оферта от клиента (`APPROVED`).
2. Гаранционна заявка прескача етапа на клиентско одобрение на цена и преминава директно от диагностика към ремонт.
3. При отказ на оферта (`REJECTED`) устройството преминава към подготовка за връщане (`READY_FOR_PICKUP`) без влагане на платени части и се предава с приемателен протокол.
4. Заявки със запазена история не се изтриват физически, а се управляват чрез преходи между статуси.
5. Състоянието **„Забавена заявка“** се изчислява динамично (`dueDate < днешна дата` и статус, различен от `READY_FOR_PICKUP` / `DELIVERED`), за да не се губи реалният етап на работата.
6. Резултатът от AI модула е само предложение — техникът преценява дали да го приеме или промени преди запис.

### 2.3. Нефункционални изисквания (НФР)
* **НФР-01 (Сигурност и множествен достъп):** Криптиране на паролите с BCrypt, сесийна автентикация и ролева оторизация чрез Spring Security.
* **НФР-02 (Одит и логване):** Записване на ключови събития (вход/изход, промяна на статус, одобрение/отказ на оферта, генериране на известия, AI заявки и грешки) чрез **Log4j2** в конзолата и във файл `logs/app.log`.
* **НФР-03 (Цялост и валидация на данните):** Уникален имейл за потребител, уникален сериен номер за устройство, валидация на входните форми от страна на сървъра и трансакционна работа с БД.
* **НФР-04 (Устойчивост при отказ на AI):** Ограничено време за изчакване (timeout) при външната заявка и безопасен резервен отговор, така че ръчната диагностика да работи без прекъсване.

### 2.4. Проучване и избор на технологии

| Слой | Разгледани алтернативи | Избрано решение | Обосновка |
| :--- | :--- | :--- | :--- |
| **Backend рамка** | Spring Boot, Jakarta EE | **Java 17/21 + Spring Boot (Maven)** | Пълно съответствие с условието, вграден Dependency Injection, лесна конфигурация и богат екосистем от модули. |
| **GUI** | React/Angular (отделен проект), JavaFX, Thymeleaf | **Thymeleaf + Bootstrap/CSS** | Вгражда се директно в Spring приложението без нужда от отделен frontend сървър — оптимално за самостоятелна разработка. |
| **База данни** | PostgreSQL, MySQL, Oracle, MS SQL | **PostgreSQL** | Безплатна, надеждна релационна СУБД от одобрения в заданието списък, отлична съвместимост с Hibernate. |
| **Достъп до данни** | Чист JDBC, Spring Data JPA | **DAO / Spring Data JPA (Hibernate)** | Намалява шаблонния SQL код, осигурява типово безопасно обектно-релационно съответствие и покрива директно изискването. |
| **Сигурност** | Ръчни сесии, Spring Security | **Spring Security** | Индустриален стандарт за защита на URL адреси и методи по роли. |
| **Логване** | Logback, Log4j2 | **Log4j2** | Изрично изискано от заданието (Logback се изключва в `pom.xml`). |
| **API документация** | Ръчно описване, Swagger/OpenAPI | **springdoc-openapi (Swagger UI)** | Автоматично генериране на интерактивна документация за REST ендпойнтите. |
| **Тестове** | Ръчни проверки, JUnit 5 | **JUnit 5 + Mockito + MockMvc** | Позволява автоматизирани unit, функционални и интеграционни тестове. |
| **AI модул** | Собствен Python ML сървър, външно LLM API | **Външно LLM REST API зад интерфейс** | По-бърза интеграция и по-качествени текстови насоки за диагностика без необходимост от обучаване на модел и втори сървър. |

### 2.5. Архитектурен модел и структура на проекта
Избрана е **слоеста монолитна MVC архитектура**, допълнена с принципа **Port & Adapter** за външния AI модул:

```text
Браузър (Thymeleaf GUI)
        │
        ▼
Слой Контролери (Controller Layer) — MVC и REST контролери, валидация на DTO, проверка на роли
        │
        ▼
Слой Бизнес логика (Service Layer) — правила за статуси, трансакции, Design Patterns
        ├──► Порт AiDiagnosticAdvisor ──► HTTP Адаптер ──► Външен AI API
        ├──► Стратегия PricingStrategy (Гаранционен vs. Платен ремонт)
        └──► Spring събития (Observer) ──► NotificationService
        │
        ▼
Слой Достъп до данни (DAO / Repository Layer) — Spring Data JPA / Hibernate
        │
        ▼
Релационна база данни (PostgreSQL)
```

Планирана структура на Java пакетите:

```text
src/main/java/.../
├── config/        # Spring Security, OpenAPI, Log/Scheduler конфигурации
├── controller/    # MVC (Thymeleaf) и REST контролери
├── dto/           # Обекти за вход/изход и валидация на форми
├── model/         # JPA Entity класове и Enum типове
├── repository/    # DAO / Spring Data JPA интерфейси
├── service/       # Бизнес логика, PricingStrategy, справки и известия
├── ai/            # AiDiagnosticAdvisor интерфейс и HTTP адаптер
└── exception/     # Персонализирани изключения и глобален обработчик
```

### 2.6. Дефиниция на модулите на системата
1. **Модул „Потребители и сигурност“:** вход/изход, роли, управление на служители, регистрация на клиенти и специализации на техниците.
2. **Модул „Устройства и категории“:** поддържане на категории, регистрация на устройства и проверка по сериен номер.
3. **Модул „Сервизни заявки“:** създаване, назначаване на техник и контрол на позволените преходи между статуси.
4. **Модул „Диагностика, оферти, части и протоколи“:** диагностична бележка, ценова оферта, клиентско потвърждение/отказ, вложени части, тестове и приемателен протокол.
5. **Модул „Справки“:** четири параметризирани справки по произволен период (`от` – `до`).
6. **Модул „Известия и планировчик“:** генериране и отбелязване на известия + периодична проверка (`@Scheduled`) за забавени заявки.
7. **Модул „AI асистент за диагностика“:** интерфейс, HTTP адаптер, контрол на грешки/timeout и UI панел за предложения.
8. **Модул „Общи услуги (Логване, API Docs, Грешки)“:** Log4j2 конфигурация, Swagger/OpenAPI и обработка на изключения.

---

## 3. Проектиране на системата

### 3.1. Проектиране на основните модули и шаблони за проектиране (Design Patterns)
* **Модул База данни:** релационна схема с нормализирани таблици и ограничения за уникалност/външни ключове, достъпвана през JPA/Hibernate.
* **Модул Бизнес логика (с Dependency Injection и Design Patterns):**
  * **Dependency Injection (DI):** конструкторно инжектиране в Spring за всички услуги и репозитории.
  * **Strategy (`PricingStrategy`):** отделя изчисляването на крайната цена при гаранционен ремонт (0.00 за клиента) от платен ремонт (труд + вложени части).
  * **Observer (Spring Application Events):** при смяна на статус на заявка се публикува събитие, а слушател в `NotificationService` създава нужното известие без директна зависимост в бизнес логиката.
  * **Adapter (`AiDiagnosticAdvisor`):** изолира комуникацията с външния AI доставчик от сервизната логика.
  * **DTO:** разделя входно-изходните данни на интерфейса от JPA Entity класовете.
* **Модул GUI:** отделни менюта и табла за четирите роли, таблици с филтри, ясни значки за статус и индикатор за забавени заявки, форма за печат на приемателен протокол.

### 3.2. UML диаграми

#### А. Диаграма на случаите на употреба (Use Case Diagram)

```mermaid
flowchart LR
    Admin["Администратор"]
    Recept["Приемчик"]
    Tech["Техник"]
    Client["Клиент"]

    subgraph System["Сервиз за електронна техника"]
        UC1(["Създаване на приемчици и техници"])
        UC2(["Поддържане на специализации по категории"])
        UC3(["Управление на категории и части"])
        UC4(["Регистриране на клиенти"])
        UC5(["Приемане на устройство и заявка"])
        UC6(["Назначаване на техник"])
        UC7(["Диагностика и изготвяне на оферта"])
        UC8(["AI препоръка за диагностика"])
        UC9(["Потвърждаване или отказ на оферта"])
        UC10(["Отчитане на части и тестове след ремонт"])
        UC11(["Предаване и приемателен протокол"])
        UC12(["Преглед на заявки и статуси"])
        UC13(["Генериране на справки по период"])
        UC14(["Преглед на известия"])
    end

    Admin --> UC1
    Admin --> UC2
    Admin --> UC3
    Admin --> UC13
    Admin --> UC14

    Recept --> UC4
    Recept --> UC5
    Recept --> UC6
    Recept --> UC11
    Recept --> UC12
    Recept --> UC13
    Recept --> UC14

    Tech --> UC7
    Tech --> UC8
    Tech --> UC10
    Tech --> UC12
    Tech --> UC14

    Client --> UC9
    Client --> UC12
    Client --> UC14

    %% Легенда (условна UML Use Case нотация в Mermaid flowchart):
    %% - Остър правоъгълник ["..."] = Външен актьор
    %% - Заоблен възел (["..."]) = Случай на употреба (Use Case)
    %% - subgraph System = Граница на системата
```

#### Б. Диаграма на класовете (Class Diagram)

```mermaid
classDiagram
    class Role {
        <<enumeration>>
        ADMIN
        RECEPTIONIST
        TECHNICIAN
        CLIENT
    }

    class OrderStatus {
        <<enumeration>>
        RECEIVED
        ASSIGNED
        DIAGNOSED
        AWAITING_APPROVAL
        APPROVED
        REJECTED
        IN_REPAIR
        TESTING
        READY_FOR_PICKUP
        DELIVERED
    }

    class QuoteStatus {
        <<enumeration>>
        PENDING
        APPROVED
        REJECTED
    }

    class NotificationType {
        <<enumeration>>
        QUOTE_PENDING
        READY_FOR_PICKUP
        ORDER_DELAYED
    }

    class User {
        -Long id
        -String fullName
        -String email
        -String phone
        -String passwordHash
        -Role role
        -boolean active
    }

    class DeviceCategory {
        -Long id
        -String name
    }

    class Device {
        -Long id
        -String brand
        -String model
        -String serialNumber
        -String accessories
    }

    class ServiceOrder {
        -Long id
        -String orderNumber
        -String defectDescription
        -boolean underWarranty
        -OrderStatus status
        -String diagnosis
        -String testResults
        -LocalDateTime createdAt
        -LocalDate dueDate
        -LocalDateTime completedAt
        +isOverdue() boolean
    }

    class Quote {
        -Long id
        -BigDecimal laborCost
        -BigDecimal estimatedPartsCost
        -BigDecimal totalAmount
        -QuoteStatus status
        -LocalDateTime respondedAt
    }

    class Part {
        -Long id
        -String name
        -String sku
        -BigDecimal unitPrice
        -int stockQuantity
    }

    class OrderPart {
        -Long id
        -int quantity
        -BigDecimal unitPriceAtUse
    }

    class HandoverProtocol {
        -Long id
        -String protocolNumber
        -LocalDateTime handedOverAt
        -String notes
    }

    class Notification {
        -Long id
        -NotificationType type
        -String message
        -boolean readFlag
        -LocalDateTime createdAt
    }

    class AiDiagnosticAdvisor {
        <<interface>>
        +suggest(String category, String brandModel, String defect) String
    }

    class PricingStrategy {
        <<interface>>
        +calculateTotal(Quote quote, List~OrderPart~ parts) BigDecimal
    }

    class ServiceOrderService {
        +createOrder(...) ServiceOrder
        +assignTechnician(Long orderId, Long techId) ServiceOrder
        +requestAiSuggestion(Long orderId) String
        +submitDiagnosisAndQuote(Long orderId, ...) Quote
        +respondToQuote(Long orderId, boolean approve) ServiceOrder
        +completeRepair(Long orderId, ...) ServiceOrder
        +deliverOrder(Long orderId, String notes) HandoverProtocol
    }

    User "1" -- "0..*" Device : owns (client)
    User "0..*" -- "0..*" DeviceCategory : specializes in (tech)
    DeviceCategory "1" -- "0..*" Device : categorizes
    Device "1" -- "0..*" ServiceOrder : repaired in
    User "1" -- "0..*" ServiceOrder : intakes (receptionist)
    User "0..1" -- "0..*" ServiceOrder : assigned to (technician)
    ServiceOrder "1" -- "0..1" Quote : has
    ServiceOrder "1" *-- "0..*" OrderPart : contains
    Part "1" -- "0..*" OrderPart : used as
    ServiceOrder "1" -- "0..1" HandoverProtocol : closed with
    ServiceOrder "1" -- "0..*" Notification : triggers
    ServiceOrderService ..> ServiceOrder : manages
    ServiceOrderService ..> AiDiagnosticAdvisor : uses
    ServiceOrderService ..> PricingStrategy : uses
```

#### В. Диаграма на последователността (Sequence Diagram — основен сценарий)

```mermaid
sequenceDiagram
    actor Receptionist as Приемчик
    actor Technician as Техник
    actor Client as Клиент
    participant OrderService as ServiceOrderService
    participant AI as AiDiagnosticAdvisor
    participant Notif as NotificationService
    participant DB as Repository/DB

    Receptionist->>+OrderService: createOrder(device, defect, underWarranty)
    OrderService->>+DB: save(order [RECEIVED])
    DB-->>-OrderService: savedOrder
    OrderService-->>-Receptionist: orderCreated

    Receptionist->>+OrderService: assignTechnician(orderId, techId)
    OrderService->>+DB: save(order [ASSIGNED])
    DB-->>-OrderService: updatedOrder
    OrderService-->>-Receptionist: assigned

    Technician->>+OrderService: requestAiSuggestion(orderId)
    OrderService->>+AI: suggest(category, brandModel, defect)
    AI-->>-OrderService: suggestion
    Note over OrderService,DB: Предложението само се показва — не се записва автоматично
    OrderService-->>-Technician: suggestion

    Technician->>+OrderService: submitDiagnosisAndQuote(orderId, diagnosis, cost)
    OrderService->>+DB: save(quote [PENDING], order [AWAITING_APPROVAL])
    DB-->>-OrderService: savedQuote
    OrderService->>+Notif: createNotification(QUOTE_PENDING)
    Notif-->>-OrderService: savedNotification
    OrderService-->>-Technician: quoteCreated

    alt Клиентът потвърждава платената оферта
        Client->>OrderService: respondToQuote(orderId, true)
        OrderService->>DB: save(quote [APPROVED], order [APPROVED])
        OrderService-->>Client: quoteApproved
        Technician->>OrderService: completeRepair(orderId, parts, testResults)
        OrderService->>DB: save(orderParts, order [READY_FOR_PICKUP])
        OrderService->>Notif: createNotification(READY_FOR_PICKUP)
        OrderService-->>Technician: readyForPickup
    else Клиентът отказва платената оферта
        Client->>OrderService: respondToQuote(orderId, false)
        OrderService->>DB: save(quote [REJECTED], order [READY_FOR_PICKUP])
        OrderService-->>Client: quoteRejected
    end

    Receptionist->>+OrderService: deliverOrder(orderId, handoverNotes)
    OrderService->>+DB: save(handoverProtocol, order [DELIVERED])
    DB-->>-OrderService: savedProtocol
    OrderService-->>-Receptionist: handoverProtocol
```

#### Г. Диаграма на състоянията (State Machine — жизнен цикъл на заявка)

```mermaid
stateDiagram-v2
    [*] --> RECEIVED
    RECEIVED --> ASSIGNED : назначаване на техник
    ASSIGNED --> DIAGNOSED : въведена диагностика
    DIAGNOSED --> AWAITING_APPROVAL : платен ремонт (изготвена оферта)
    DIAGNOSED --> IN_REPAIR : гаранционен ремонт
    AWAITING_APPROVAL --> APPROVED : клиентът потвърждава
    AWAITING_APPROVAL --> REJECTED : клиентът отказва
    APPROVED --> IN_REPAIR : старт на ремонт
    REJECTED --> READY_FOR_PICKUP : подготовка за връщане
    IN_REPAIR --> TESTING : вложени части и ремонт
    TESTING --> IN_REPAIR : неуспешен тест
    TESTING --> READY_FOR_PICKUP : успешен тест
    READY_FOR_PICKUP --> DELIVERED : приемателен протокол
    DELIVERED --> [*]
```

---

### 3.3. Концептуален модел на базата данни (ER диаграма по модела на Чен)
Диаграмата се изчертава в Draw.io (`docs/diagrams/er-chen.drawio` и експорт `er-chen.png`) с правоъгълници за същности, елипси за атрибути (подчертан ключ `id`) и ромби за връзки.

**Същности и атрибути (9 същности):**
1. **`User`**: `id` *(PK)*, `full_name`, `email`, `phone`, `password_hash`, `role`, `active`.
2. **`DeviceCategory`**: `id` *(PK)*, `name`.
3. **`Device`**: `id` *(PK)*, `brand`, `model`, `serial_number`, `accessories`.
4. **`ServiceOrder`**: `id` *(PK)*, `order_number`, `defect_description`, `under_warranty`, `status`, `diagnosis`, `test_results`, `created_at`, `due_date`, `completed_at`.
5. **`Quote`**: `id` *(PK)*, `labor_cost`, `estimated_parts_cost`, `total_amount`, `status`, `responded_at`.
6. **`Part`**: `id` *(PK)*, `name`, `sku`, `unit_price`, `stock_quantity`.
7. **`HandoverProtocol`**: `id` *(PK)*, `protocol_number`, `handed_over_at`, `notes`.
8. **`Notification`**: `id` *(PK)*, `type`, `message`, `read_flag`, `created_at`.
9. *(В релационната схема от връзката M:N `USES_PART` произлиза асоциативната таблица `order_parts` с атрибути `quantity` и `unit_price_at_use`, а от `SPECIALIZES_IN` — `technician_specializations`.)*

**Връзки (ромби) и кратности:**

| Връзка | Същности и кратност | Описание |
| :--- | :--- | :--- |
| `OWNS` | `User` (1) — (N) `Device` | Клиентът притежава нула или повече устройства. |
| `SPECIALIZES_IN` | `User` (M) — (N) `DeviceCategory` | Техникът има специализации по категории устройства. |
| `BELONGS_TO` | `DeviceCategory` (1) — (N) `Device` | Всяко устройство принадлежи към една категория. |
| `HAS_ORDER` | `Device` (1) — (N) `ServiceOrder` | Едно устройство може да има повторни заявки във времето. |
| `CREATED_BY` | `User` (1) — (N) `ServiceOrder` | Приемчикът създава сервизните заявки. |
| `ASSIGNED_TO` | `User` (1) — (N) `ServiceOrder` | Техникът обработва назначените му заявки. |
| `HAS_QUOTE` | `ServiceOrder` (1) — (1) `Quote` | Незадължителна оферта (0..1) за платени ремонти. |
| `USES_PART` | `ServiceOrder` (M) — (N) `Part` | Вложени части (атрибути на връзката: `quantity`, `unit_price_at_use`). |
| `CLOSED_WITH` | `ServiceOrder` (1) — (1) `HandoverProtocol` | Приемателен протокол (0..1) при предаване. |
| `TRIGGERS` | `ServiceOrder` (1) — (N) `Notification` | Събитията по заявка пораждат известия. |
| `RECEIVES` | `User` (1) — (N) `Notification` | Всеки потребител получава адресираните до него известия. |

---

## 4. Предварителен проект на AI функционалността
* **Избран подход:** Интелигентен асистент за диагностика, извикващ езиков модел (LLM) през HTTP REST API с ясно дефиниран системен промпт за структуриран отговор (вероятна причина, стъпки за проверка, ориентировъчни части).
* **Обработвани данни:** Изпращат се само технически данни — категория на устройството, марка/модел и текстово описание на дефекта. Не се изпращат лични данни на клиенти (имена, имейли, телефони, пароли).
* **Начин на интеграция:** Интерфейс `AiDiagnosticAdvisor` в слоя на услугите + HTTP адаптер, конфигуриран с променлива на средата за API ключ (без ключ в Git). В UI екрана за диагностика има бутон **„Предложи диагностика (AI)“**.
* **Безопасност и отказ:** При грешка или изчерпан timeout потребителят вижда съобщение, че AI услугата е временно недостъпна, а ръчната диагностика продължава нормално.
* **План за тестване на AI модула:** Поне 5 реални тестови сценария (различни категории устройства и дефекти), 1 тест при симулиран отказ/грешен отговор и документиране на резултатите в окончателния отчет.

---

## 5. Стратегия за тестване (планирана за Седмица 9)
* **JUnit 5 (Unit тестове):** изчисляване на оферти и цени (`PricingStrategy`), валидни/невалидни преходи на статуси, логика за забавени заявки и повторни ремонти.
* **Функционални тестове:** пълни сценарии за четирите роли (създаване на потребители, приемане на устройство, диагностика, потвърждение/отказ на оферта, протокол, справки и AI предложение).
* **Интеграционни тестове:** проверка на взаимодействието Controller → Service → JPA/БД и защита на достъпа по роли чрез Spring Boot Test / MockMvc, плюс проверка на AI адаптера при успешен отговор и грешка.