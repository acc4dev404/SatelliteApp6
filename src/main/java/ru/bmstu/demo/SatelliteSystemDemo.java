package ru.bmstu.demo;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import ru.bmstu.model.satellite.Satellite;
import ru.bmstu.param.CommunicationSatelliteParam;
import ru.bmstu.param.ImagingSatelliteParam;
import ru.bmstu.repository.ConstellationRepository;
import ru.bmstu.service.SpaceOperationCenterService;
import ru.bmstu.service.satellite.impl.SatelliteService;

/**
 * <p> Демонстрационный компонент для запуска при старте приложения. </p>
 * <p> Реализует {@link CommandLineRunner}, что позволяет выполнить код
 * сразу после запуска Spring-контекста. </p>
 * <p> Аннотация {@code @Profile("!test")} гарантирует, что демо НЕ
 * будет запускаться во время выполнения тестов.</p>
 */
@Component
@Profile("!test")
public class SatelliteSystemDemo implements CommandLineRunner {

    private final SatelliteService satelliteService;
    private final SpaceOperationCenterService operationCenter;
    private final ConstellationRepository repository;

    public SatelliteSystemDemo(SatelliteService satelliteService,
                               SpaceOperationCenterService operationCenter,
                               ConstellationRepository repository) {
        this.satelliteService = satelliteService;
        this.operationCenter = operationCenter;
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        System.out.println("ЗАПУСК СИСТЕМЫ УПРАВЛЕНИЯ СПУТНИКОВОЙ ГРУППИРОВКИ");
        System.out.println("=".repeat(60));

        System.out.println("СОЗДАНИЕ СПЕЦИАЛИЗИРОВАННЫХ СПУТНИКОВ:");
        System.out.println("-".repeat(45));

        // Создаем спутники через SatelliteService
        Satellite commSat1 = satelliteService.createSatellite(
                new CommunicationSatelliteParam("Связь-1", 0.85, 500)
        );
        Satellite commSat2 = satelliteService.createSatellite(
                new CommunicationSatelliteParam("Связь-2", 0.75, 1000)
        );

        Satellite imgSat1 = satelliteService.createSatellite(
                new ImagingSatelliteParam("ДЗЗ-1", 0.92, 2.5)
        );
        Satellite imgSat2 = satelliteService.createSatellite(
                new ImagingSatelliteParam("ДЗЗ-2", 0.45, 1.0)
        );
        Satellite imgSat3 = satelliteService.createSatellite(
                new ImagingSatelliteParam("ДЗЗ-3", 0.15, 0.5)
        );

        System.out.println("-".repeat(45));

        // Создаем группировки
        operationCenter.createAndSaveConstellation("Орбита-1");
        operationCenter.createAndSaveConstellation("Орбита-2");

        System.out.println("-".repeat(45));

        // Добавляем спутники в группировки
        System.out.println("\n🛰️ ДОБАВЛЕНИЕ СПУТНИКОВ:");

        operationCenter.addSatelliteToConstellation("Орбита-1", commSat1);
        operationCenter.addSatelliteToConstellation("Орбита-1", imgSat1);
        operationCenter.addSatelliteToConstellation("Орбита-1", imgSat2);

        operationCenter.addSatelliteToConstellation("Орбита-2", commSat2);
        operationCenter.addSatelliteToConstellation("Орбита-2", imgSat3);

        System.out.println("-".repeat(35));

        // Показываем начальное состояние в Орбите-1
        operationCenter.showConstellationStatus("Орбита-1");

        // Показываем начальное состояние в Орбите-2
        operationCenter.showConstellationStatus("Орбита-2");

        // Активируем спутники в Орбите-1
        operationCenter.activateAllSatellites("Орбита-1");

        // Активируем спутники в Орбите-2
        operationCenter.activateAllSatellites("Орбита-2");

        // Выполняем миссию в Орбите-1
        operationCenter.executeConstellationMission("Орбита-1");

        // Выполняем миссию в Орбите-2
        operationCenter.executeConstellationMission("Орбита-2");

        // Показываем финальное состояние в Орбите-1
        operationCenter.showConstellationStatus("Орбита-1");

        // Показываем финальное состояние в Орбите-2
        operationCenter.showConstellationStatus("Орбита-2");

        // Выводим все группировки из репозитория
        System.out.println("\n📊 ВСЕ ГРУППИРОВКИ В РЕПОЗИТОРИИ:");
        System.out.println(repository.getAllConstellations());
    }
}