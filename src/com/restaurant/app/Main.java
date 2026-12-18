package com.restaurant.app;

import com.restaurant.model.EquipmentType;
import com.restaurant.simulation.Restaurant;
import com.restaurant.simulation.SimulationConfig;
import com.restaurant.simulation.StatsCollector;

import java.util.EnumMap;
import java.util.Map;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) throws InterruptedException {
        Scanner scanner = new Scanner(System.in);
        SimulationConfig cfg = readConfig(scanner);
        scanner.close();

        Restaurant r = new Restaurant(cfg);
        r.start();
        r.runFor(cfg.getSimulationDurationMs());

    }

    private static SimulationConfig readConfig(Scanner scanner) {
        System.out.println("Настройка симуляции");

        int waiterCount  = readInt(scanner,  "Количество официантов",              2);
        int cookCount    = readInt(scanner,  "Количество поваров",                 3);
        int queueCapacity = readInt(scanner, "Ёмкость очереди заказов",           10);

        long durationSec = readLong(scanner, "Длительность симуляции (сек)",       10);
        long minInterval = readLong(scanner, "Мин. интервал между заказами (мс)",  200);
        long maxInterval = readLong(scanner, "Макс. интервал между заказами (мс)", 1000);
        int maxItems     = readInt(scanner,  "Макс. позиций в одном заказе",       5);

        // Дефолтная вместимость оборудования
        Map<EquipmentType, Integer> equipment = new EnumMap<>(EquipmentType.class);
        equipment.put(EquipmentType.OVEN,  1);
        equipment.put(EquipmentType.STOVE, 2);
        equipment.put(EquipmentType.GRILL, 1);
        equipment.put(EquipmentType.FRYER, 1);

        long pollTimeoutMs = 100L;

        return new SimulationConfig(
                waiterCount,
                cookCount,
                queueCapacity,
                equipment,
                durationSec * 1000L,   // переводим в миллисекунды
                minInterval,
                maxInterval,
                maxItems,
                pollTimeoutMs
        );
    }

    private static int readInt(Scanner scanner, String prompt, int defaultValue) {
        while (true) {
            System.out.print(prompt + " [" + defaultValue + "]: ");
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) return defaultValue;
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("  ! Введите целое число.");
            }
        }
    }

    private static long readLong(Scanner scanner, String prompt, long defaultValue) {
        while (true) {
            System.out.print(prompt + " [" + defaultValue + "]: ");
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) return defaultValue;
            try {
                return Long.parseLong(line);
            } catch (NumberFormatException e) {
                System.out.println(" нужно целое число");
            }
        }
    }
}