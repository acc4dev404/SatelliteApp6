package ru.bmstu.service;

import org.springframework.stereotype.Service;
import ru.bmstu.exception.SpaceOperationException;
import ru.bmstu.model.constellation.SatelliteConstellation;
import ru.bmstu.model.satellite.Satellite;
import ru.bmstu.repository.ConstellationRepository;

import java.util.List;

/**
 * <p> Сервис центра управления космическими операциями. </p>
 *
 * <p> Предоставляет высокоуровневые операции для работы со спутниковыми группировками:
 * создание, добавление спутников, активация, выполнение миссий, просмотр статуса. </p>
 */
@Service
public class SpaceOperationCenterService {

    /** Репозиторий для хранения группировок. */
    private final ConstellationRepository repository;

    /**
     * Конструктор с внедрением зависимости репозитория.
     *
     * @param repository репозиторий группировок
     */
    public SpaceOperationCenterService(ConstellationRepository repository) {
        this.repository = repository;
    }

    /**
     * Создает новую группировку и сохраняет её в репозитории.
     *
     * @param name название группировки
     */
    public void createAndSaveConstellation(String name) {
        SatelliteConstellation constellation = new SatelliteConstellation(name);
        repository.addConstellation(constellation);
    }

    /**
     * Добавляет спутник в указанную группировку.
     *
     * @param constellationName название группировки
     * @param satellite спутник для добавления
     */
    public void addSatelliteToConstellation(String constellationName, Satellite satellite) {
        SatelliteConstellation constellation = repository.getConstellation(constellationName);
        if (satellite == null) {
            throw new SpaceOperationException("Спутник не может быть null");
        }
        constellation.addSatellite(satellite);
        System.out.println("Добавлен спутник " + satellite.getName() + " в группировку " + constellationName);
    }

    /**
     * Выполняет миссии всех спутников в указанной группировке.
     *
     * @param constellationName название группировки
     */
    public void executeConstellationMission(String constellationName) {
        SatelliteConstellation constellation = repository.getConstellation(constellationName);
        System.out.println("\n=== ВЫПОЛНЕНИЕ МИССИЙ ДЛЯ ГРУППИРОВКИ: " + constellationName + " ===");
        constellation.executeAllMissions();
    }

    /**
     * Активирует все спутники в указанной группировке.
     *
     * @param constellationName название группировки
     */
    public void activateAllSatellites(String constellationName) {
        SatelliteConstellation constellation = repository.getConstellation(constellationName);
        System.out.println("\n=== АКТИВАЦИЯ СПУТНИКОВ В ГРУППИРОВКЕ: " + constellationName + " ===");

        for (Satellite satellite : constellation.getSatellites()) {
            satellite.activate();
        }
    }

    /**
     * Отображает статус всех спутников в указанной группировке.
     * <p>
     * Оптимизированная версия: список спутников получается один раз,
     * чтобы избежать множественных вызовов {@link SatelliteConstellation#getSatellites()}.
     * </p>
     *
     * @param constellationName название группировки
     */
    public void showConstellationStatus(String constellationName) {
        SatelliteConstellation constellation = repository.getConstellation(constellationName);
        System.out.println("\n=== СТАТУС ГРУППИРОВКИ: " + constellationName + " ===");

        List<Satellite> satellites = constellation.getSatellites(); // Получаем список один раз
        System.out.println("Количество спутников: " + satellites.size());

        for (Satellite satellite : satellites) {
            System.out.println(satellite.getState());
        }
    }
}