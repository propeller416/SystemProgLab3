import java.util.Random;
public class AnimalThread extends Thread {
    private String animalName;
    private int meters;
    private final int raceDistance = 100;
    private Random random = new Random();
    static volatile boolean raceFinished = false;
    public AnimalThread(String animalName, int priority) {
        this.animalName = animalName;
        this.setPriority(priority);
        this.meters = 0;
        this.setName(animalName);
    }
    @Override
    public void run() {
        System.out.println(animalName + " стартовал! Приоритет: " + this.getPriority());
        while (meters < raceDistance && !raceFinished) {
            int step = random.nextInt(9) + 2;
            meters = Math.min(meters + step, raceDistance);
            System.out.println(animalName + " пробежал " + meters + " метров");
            if (meters >= raceDistance && !raceFinished) {
                raceFinished = true;
                System.out.println(animalName + " финишировал первым!");
                break;
            }
            try {
                int baseDelay = random.nextInt(450) + 50;
                sleep(Math.max(10, baseDelay - (this.getPriority() * 15)));
            } catch (InterruptedException e) {
                System.out.println(animalName + " был прерван!");
                return;
            }
        }
        if (raceFinished && meters < raceDistance) {
            System.out.println(animalName + " остановлен! Финишировал с результатом: " + meters + " метров");
        }
    }
    public int getMeters() {
        return meters;
    }
    public String getAnimalName() {
        return animalName;
    }
    public static void resetRace() {
        raceFinished = false;
    }
}