import java.util.Random;

public class Main {
    private static Random random = new Random();

    public static void main(String[] args) {
        System.out.println("=== Гонка кролика и черепахи ===");
        System.out.println("Дистанция: 100 метров\n");
        AnimalThread.resetRace();
        int rabbitPriority = random.nextInt(10) + 1;
        int turtlePriority = random.nextInt(10) + 1;
        System.out.println("Начальные приоритеты: Кролик=" + rabbitPriority + ", Черепаха=" + turtlePriority);
        AnimalThread rabbit = new AnimalThread("Кролик", rabbitPriority);
        AnimalThread turtle = new AnimalThread("Черепаха", turtlePriority);
        rabbit.start();
        turtle.start();
        dynamicPriorityManagement(rabbit, turtle);
        try {
            rabbit.join();
            turtle.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        printRaceResults(rabbit, turtle);
    }
    private static void dynamicPriorityManagement(AnimalThread rabbit, AnimalThread turtle) {
        Thread priorityManager = new Thread(() -> {
            int changeCount = 0;
            while (rabbit.isAlive() && turtle.isAlive()) {
                try {
                    Thread.sleep(random.nextInt(700) + 100);
                    int rabbitMeters = rabbit.getMeters();
                    int turtleMeters = turtle.getMeters();
                    int difference = Math.abs(rabbitMeters - turtleMeters);
                    System.out.printf("Кролик: %dm, Черепаха: %dm (разница: %dm)%n",
                            rabbitMeters, turtleMeters, difference);
                    if (AnimalThread.raceFinished) {
                        System.out.println("Гонка завершена! Останавливаю управление приоритетами.");
                        break;
                    }
                    if (difference > 15 && random.nextDouble() > 0.3) {
                        changePrioritiesDynamically(rabbit, turtle, rabbitMeters, turtleMeters);
                        changeCount++;
                    }
                    else if (random.nextDouble() > 0.8) {
                        changePrioritiesRandomly(rabbit, turtle);
                        changeCount++;
                    }
                    if (changeCount >= 10) {
                        System.out.println("Достигнут лимит изменений приоритетов!");
                        break;
                    }
                } catch (InterruptedException e) {
                    break;
                }
            }
        });
        priorityManager.setDaemon(true);
        priorityManager.start();
    }
    private static void changePrioritiesDynamically(AnimalThread rabbit, AnimalThread turtle, int rabbitMeters, int turtleMeters) {
        if (AnimalThread.raceFinished) {
            return;
        }
        int newRabbitPriority, newTurtlePriority;
        if (rabbitMeters > turtleMeters) {
            newRabbitPriority = random.nextInt(5) + 1;
            newTurtlePriority = random.nextInt(5) + 6;
            System.out.println("Черепаха отстает! Ускоряем её, замедляем кролика");
        } else {
            newRabbitPriority = random.nextInt(5) + 6;
            newTurtlePriority = random.nextInt(5) + 1;
            System.out.println("Кролик отстает! Ускоряем его, замедляем черепаху");
        }
        rabbit.setPriority(newRabbitPriority);
        turtle.setPriority(newTurtlePriority);
        System.out.printf("Новые приоритеты: Кролик=%d, Черепаха=%d%n",
                newRabbitPriority, newTurtlePriority);
    }
    private static void changePrioritiesRandomly(AnimalThread rabbit, AnimalThread turtle) {
        if (AnimalThread.raceFinished) {
            return;
        }
        int newRabbitPriority = random.nextInt(10) + 1;
        int newTurtlePriority = random.nextInt(10) + 1;
        rabbit.setPriority(newRabbitPriority);
        turtle.setPriority(newTurtlePriority);
        System.out.printf("Случайная смена: Кролик=%d, Черепаха=%d%n",
                newRabbitPriority, newTurtlePriority);
    }
    private static void printRaceResults(AnimalThread rabbit, AnimalThread turtle) {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("=== Финальные результаты гонки ===");
        System.out.println("Кролик: " + rabbit.getMeters() + " метров");
        System.out.println("Черепаха: " + turtle.getMeters() + " метров");
        System.out.println("Финальные приоритеты: Кролик=" + rabbit.getPriority() + ", Черепаха=" + turtle.getPriority());
        int rabbitMeters = rabbit.getMeters();
        int turtleMeters = turtle.getMeters();
        if (rabbitMeters >= 100 && turtleMeters >= 100) {
            if (rabbitMeters == turtleMeters) {
                System.out.println("Ничья! Оба финишировали одновременно!");
            } else if (rabbitMeters > turtleMeters) {
                System.out.println("Победа кролика!");
            } else {
                System.out.println("Победа черепахи!");
            }
        } else if (rabbitMeters >= 100) {
            System.out.println("Победа кролика!");
        } else if (turtleMeters >= 100) {
            System.out.println("Победа черепахи!");
        } else {
            if (rabbitMeters > turtleMeters) {
                System.out.println("Победа кролика! Лучший результат: " + rabbitMeters + " метров");
            } else if (turtleMeters > rabbitMeters) {
                System.out.println("Победа черепахи! Лучший результат: " + turtleMeters + " метров");
            } else {
                System.out.println("Ничья! Оба достигли " + rabbitMeters + " метров");
            }
        }
        System.out.println("\n--- АНАЛИЗ ГОНКИ ---");
        if (rabbitMeters > turtleMeters) {
            System.out.println("Кролик был быстрее на " + (rabbitMeters - turtleMeters) + " метров");
        } else if (turtleMeters > rabbitMeters) {
            System.out.println("Черепаха была быстрее на " + (turtleMeters - rabbitMeters) + " метров");
        } else {
            System.out.println("Результаты абсолютно равны!");
        }
        System.out.println("=".repeat(60));
    }
}