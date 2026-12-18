
    package com.restaurant.app;

import com.restaurant.model.EquipmentType;
import com.restaurant.simulation.Restaurant;
import com.restaurant.simulation.SimulationConfig;

import java.util.EnumMap;
import java.util.Map;
import java.util.Scanner;

    public class Main {
        public static void main(String[] args) throws InterruptedException {

             SimulationConfig cfg = readConfig(new Scanner(System.in));
             Restaurant r = new Restaurant(cfg);
             r.start();
             r.runFor(cfg.getSimulationDurationMs());
            throw new UnsupportedOperationException("TODO(C): Main.main");
        }

        private static SimulationConfig readConfig(Scanner scanner) {
            // TODO(C): спросить у пользователя:
            //   - количество официантов (int)
            //   - количество поваров (int)
            //   - ёмкость очереди (int)
            //   - длительность симуляции в секундах (long)
            //   - min/max интервал между заказами (long ms)
            //   - maxItemsPerOrder (int)
            //   Вместимость оборудования задать дефолтами:
            //     OVEN=1, STOVE=2, GRILL=1, FRYER=1 (можно через EnumMap)
            //
            //   Вернуть new SimulationConfig(..., durationSec*1000, ..., pollTimeoutMs=100)
            throw new UnsupportedOperationException("TODO(C): Main.readConfig");
        }
    }

