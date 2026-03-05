# Рефакторинг с использованием паттернов Factory и Builder

## Обзор проекта

В данной версии проекта проведен рефакторинг с использованием порождающих паттернов GoF (Factory и Builder) для отделения конструирования объектов от бизнес-логики и упрощения расширения семейства спутников.

### Цель рефакторинга

- **Factory Method** - создание спутников без привязки к конкретным классам
- **Builder** - пошаговое создание сложных объектов с валидацией
- **Strategy** - выбор подходящей фабрики на основе типа параметров

---

## Архитектура проекта

```
src/main/java/ru/bmstu/
├── constants/               # Константы
│   ├── EnergySystemConstants.java
│   └── SatelliteConstants.java
├── exception/               # Исключения
│   └── SpaceOperationException.java
├── param/                    # Параметры для создания спутников
│   ├── SatelliteType.java
│   ├── SatelliteParam.java
│   ├── CommunicationSatelliteParam.java
│   └── ImagingSatelliteParam.java
├── model/                    # Доменные модели
│   ├── satellite/
│   │   ├── EnergySystem.java (с @Builder)
│   │   ├── SatelliteState.java
│   │   ├── Satellite.java
│   │   ├── CommunicationSatellite.java
│   │   └── ImagingSatellite.java
│   └── constellation/
│       └── SatelliteConstellation.java
├── factory/                  # Фабрики
│   ├── ISatelliteFactory.java
│   └── impl/
│       ├── CommunicationSatelliteFactory.java
│       └── ImagingSatelliteFactory.java
├── repository/               # Репозитории
│   └── ConstellationRepository.java
├── service/                  # Сервисы
│   ├── SpaceOperationCenterService.java
│   └── satellite/
│       ├── ISatelliteService.java
│       └── impl/
│           └── SatelliteService.java
├── demo/                     # Демонстрация
│   └── SatelliteSystemDemo.java
└── Main.java
```

---

## Ключевые изменения

### 1. **Паттерн Command - классы параметров**

Иерархия классов для передачи параметров при создании спутников:

#### `SatelliteParam.java` (абстрактный)
```java
@Getter
@ToString
@AllArgsConstructor
public abstract class SatelliteParam {
    private final SatelliteType type;
    private final String name;
    private final double batteryLevel;
}
```

#### `CommunicationSatelliteParam.java`
```java
public class CommunicationSatelliteParam extends SatelliteParam {
    private final double bandwidth;
}
```

#### `ImagingSatelliteParam.java`
```java
public class ImagingSatelliteParam extends SatelliteParam {
    private final double resolution;
}
```

### 2. **Паттерн Builder для EnergySystem (Lombok)**

#### `EnergySystem.java`
```java
@Getter
@ToString
@Builder
public class EnergySystem {
    private double batteryLevel;
    
    public static class EnergySystemBuilder {
        private double batteryLevel = EnergySystemConstants.DEFAULT_BATTERY_LEVEL;
        
        public EnergySystemBuilder batteryLevel(double batteryLevel) {
            this.batteryLevel = Math.max(EnergySystemConstants.MIN_BATTERY,
                    Math.min(EnergySystemConstants.MAX_BATTERY, batteryLevel));
            return this;
        }
    }
    
    public boolean consume(double amount) {
        if (amount <= 0 || batteryLevel <= EnergySystemConstants.MIN_BATTERY) {
            return false;
        }
        batteryLevel = Math.max(EnergySystemConstants.MIN_BATTERY, batteryLevel - amount);
        return true;
    }
    
    public boolean hasSufficientPower() {
        return batteryLevel > EnergySystemConstants.LOW_BATTERY_THRESHOLD;
    }
}
```

### 3. **Паттерн Factory Method для создания спутников**

#### `ISatelliteFactory.java` (интерфейс)
```java
public interface ISatelliteFactory {
    Satellite createSatelliteWithParameter(SatelliteParam param);
    boolean isSatelliteTypeSupported(SatelliteType type);
}
```

#### `CommunicationSatelliteFactory.java`
```java
@Component
public class CommunicationSatelliteFactory implements ISatelliteFactory {
    
    @Override
    public Satellite createSatelliteWithParameter(SatelliteParam param) {
        if (!(param instanceof CommunicationSatelliteParam)) {
            throw new SpaceOperationException("Ожидается CommunicationSatelliteParam");
        }
        CommunicationSatelliteParam commParam = (CommunicationSatelliteParam) param;
        return new CommunicationSatellite(
            commParam.getName(),
            commParam.getBatteryLevel(),
            commParam.getBandwidth()
        );
    }
    
    @Override
    public boolean isSatelliteTypeSupported(SatelliteType type) {
        return SatelliteType.COMMUNICATION == type;
    }
}
```

#### `ImagingSatelliteFactory.java` (аналогично)

### 4. **Паттерн Strategy в SatelliteService**

#### `ISatelliteService.java` (интерфейс)
```java
public interface ISatelliteService {
    Satellite createSatellite(SatelliteParam param);
}
```

#### `SatelliteService.java`
```java
@Service
public class SatelliteService implements ISatelliteService {
    
    private final CommunicationSatelliteFactory communicationFactory;
    private final ImagingSatelliteFactory imagingFactory;
    
    public SatelliteService(CommunicationSatelliteFactory communicationFactory,
                            ImagingSatelliteFactory imagingFactory) {
        this.communicationFactory = communicationFactory;
        this.imagingFactory = imagingFactory;
    }
    
    @Override
    public Satellite createSatellite(SatelliteParam param) {
        if (param instanceof CommunicationSatelliteParam) {
            return communicationFactory.createSatelliteWithParameter(param);
        } else if (param instanceof ImagingSatelliteParam) {
            return imagingFactory.createSatelliteWithParameter(param);
        }
        throw new SpaceOperationException("Неподдерживаемый тип параметров");
    }
}
```

### 5. **Демонстрационный компонент**

#### `SatelliteSystemDemo.java`
```java
@Component
@Profile("!test")  // Не запускается во время тестов
public class SatelliteSystemDemo implements CommandLineRunner {
    
    @Override
    public void run(String... args) {
        // Демонстрация работы системы
        // Создание спутников, группировок, выполнение миссий
    }
}
```

---

## Тестирование

### Типы тестов

| Тип | Класс | Описание |
|-----|-------|----------|
| **Unit-тесты** | `ConstellationRepositoryUnitTest.java` | Тестирование репозитория без Spring-контекста |
| **Mock-тесты** | `ConstellationRepositoryMockTest.java` | Тестирование с моками |
| **Mock-тесты** | `SpaceOperationCenterServiceMockTest.java` | Тестирование сервиса с моками |
| **Integration-тесты** | `ConstellationRepositoryIntegrationTest.java` | Тестирование в Spring-контексте |
| **Integration-тесты** | `SatelliteServiceTest.java` | Тестирование сервиса спутников |
| **Factory-тесты** | `SatelliteFactoryTest.java` | Тестирование фабрик |
| **Builder-тесты** | `EnergySystemBuilderTest.java` | Тестирование Builder'а |

![Тест](assets/Screenshot_3.png "Тест")
![Тест](assets/Screenshot_4.png "Тест")
![Тест](assets/Screenshot_5.png "Тест")
![Тест](assets/Screenshot_6.png "Тест")
![Тест](assets/Screenshot_7.png "Тест")
![Тест](assets/Screenshot_8.png "Тест")
![Тест](assets/Screenshot_9.png "Тест")

### Профили для тестов

```java
@SpringBootTest
@ActiveProfiles("test")  // Для интеграционных тестов
```

```java
@ExtendWith(MockitoExtension.class)  // Для мок-тестов (без Spring)
```

---

## Запуск приложения

```bash
# Сборка проекта
./gradlew clean build

# Запуск приложения (с демонстрацией)
./gradlew bootRun

# Запуск тестов
./gradlew test

# Запуск тестов с подробным выводом
./gradlew test --info

# Запуск с отчетом о покрытии
./gradlew test jacocoTestReport
```

### Результаты демонстрации

При запуске приложения автоматически выполняется демонстрационный сценарий:

1. Создание спутников через SatelliteService
2. Создание группировок "Орбита-1" и "Орбита-2"
3. Добавление спутников в группировки
4. Активация спутников
5. Выполнение миссий
6. Отображение статуса и результатов

---

## Отчеты

| Отчет | Путь |
|-------|------|
| Результаты тестов | `build/reports/tests/test/index.html` |
| Покрытие JaCoCo | `build/reports/jacoco/test/html/index.html` |

![Отчеты](assets/Screenshot_1.png "Отчеты")
![Отчеты](assets/Screenshot_2.png "Отчеты")

---

## Реализованные паттерны GoF

| Паттерн | Класс/Интерфейс | Назначение |
|---------|-----------------|------------|
| **Command** | `SatelliteParam` и наследники | Инкапсуляция параметров для создания |
| **Builder** | `EnergySystem` (Lombok @Builder) | Пошаговое создание с валидацией |
| **Factory Method** | `ISatelliteFactory` и реализации | Создание спутников по типу |
| **Strategy** | `SatelliteService` | Выбор фабрики по типу параметра |
| **Repository** | `ConstellationRepository` | Хранение и доступ к данным |
| **Dependency Injection** | Все `@Service`, `@Component` | Внедрение зависимостей |

---

## Преимущества новой архитектуры

1. **Отделение конструирования от бизнес-логики**
    - Создание объектов вынесено в фабрики
    - Параметры передаются через объекты-команды

2. **Упрощение расширения**
    - Новый тип спутника = новый класс параметров + новая фабрика
    - Не требуется модификация существующего кода (OCP)

3. **Гибкость настройки**
    - Builder с валидацией и значениями по умолчанию
    - Легкое создание объектов с разными параметрами

4. **Тестируемость**
    - Моки для изоляции компонентов
    - Интеграционные тесты для проверки взаимодействия

5. **Чистая архитектура**
    - Четкое разделение по пакетам
    - Интерфейсы для всех ключевых компонентов
    - JavaDoc для всех классов и методов

6. **Профили Spring**
    - Демо не запускается во время тестов (`@Profile("!test")`)
    - Тесты используют профиль "test"

---

## Примечания

1. **Lombok** используется для генерации кода (`@Getter`, `@ToString`, `@Builder`)
2. **JaCoCo** генерирует отчеты о покрытии кода тестами
3. **Mockito** используется для мок-тестов
4. **Spring Boot** обеспечивает DI и управление бинами