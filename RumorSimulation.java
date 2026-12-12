import org.nlogo.api.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class RumorSimulation {
    private static PatchData[][] grid;
    private static int worldWidth;
    private static int worldHeight;
    private static int minPxcor;
    private static int minPycor;
    private static int ticks = -1;
    private static int colorMode = 0;
    private static boolean allowRelearningState = false;
    private static Random random = new Random();

    public static void setup(boolean seedOne, double initClique, boolean allowRelearning, Context context) throws AgentException {
        World world = context.workspace().world();
        worldWidth = world.worldWidth();
        worldHeight = world.worldHeight();
        minPxcor = world.minPxcor();
        minPycor = world.minPycor();
        ticks = -1;
        colorMode = 0;
        allowRelearningState = allowRelearning;

        grid = new PatchData[worldWidth][worldHeight];

        for (int x = 0; x < worldWidth; x++) {
            for (int y = 0; y < worldHeight; y++) {
                Patch p = world.fastGetPatchAt(minPxcor + x, minPycor + y);
                PatchData pd = new PatchData(p);
                grid[x][y] = pd;
                recolor(pd);
            }
        }

        if (seedOne) {
            Patch center = world.fastGetPatchAt(0, 0);
            int cx = center.pxcor() - minPxcor;
            int cy = center.pycor() - minPycor;
            hearRumor(grid[cx][cy], allowRelearning);
        } else {
            for (int x = 0; x < worldWidth; x++) {
                for (int y = 0; y < worldHeight; y++) {
                    if (grid[x][y].timesHeard == 0 && (random.nextDouble() * 100.0) < initClique) {
                        hearRumor(grid[x][y], allowRelearning);
                    }
                }
            }
        }
        ticks = 0;
    }

    public static void go(boolean eightMode, boolean allowForgetting, double forgetChance, boolean allowRelearning) throws AgentException {
        if (grid == null) return;
        allowRelearningState = allowRelearning;

        boolean allHeard = true;
        List<int[]> knowers = new ArrayList<>();

        for (int x = 0; x < worldWidth; x++) {
            for (int y = 0; y < worldHeight; y++) {
                if (!grid[x][y].heardRumor()) allHeard = false;
                if (grid[x][y].knowsRumor()) knowers.add(new int[]{x, y});
            }
        }

        if ((!allowRelearning && allHeard) || knowers.isEmpty()) {
            return;
        }

        Collections.shuffle(knowers, random);
        int[] dx4 = {0, 0, -1, 1};
        int[] dy4 = {-1, 1, 0, 0};
        int[] dx8 = {-1, 0, 1, -1, 1, -1, 0, 1};
        int[] dy8 = {-1, -1, -1, 0, 0, 1, 1, 1};

        int[] dx = eightMode ? dx8 : dx4;
        int[] dy = eightMode ? dy8 : dy4;

        for (int[] pos : knowers) {
            int dir = random.nextInt(dx.length);
            int nx = (pos[0] + dx[dir] + worldWidth) % worldWidth;
            int ny = (pos[1] + dy[dir] + worldHeight) % worldHeight;
            hearRumor(grid[nx][ny], allowRelearning);
        }

        if (allowForgetting) {
            Collections.shuffle(knowers, random);
            for (int[] pos : knowers) {
                if (grid[pos[0]][pos[1]].knowsRumor() && (random.nextDouble() * 100.0) < forgetChance) {
                    forgetRumor(grid[pos[0]][pos[1]]);
                }
            }
        }

        ticks++;
    }

    public static void setColorMode(int mode) throws AgentException {
        if (colorMode == mode) return; // Zabráni opakovanému spúšťaniu v cykle ask patches
        colorMode = mode;
        if (grid != null) {
            for (int x = 0; x < worldWidth; x++) {
                for (int y = 0; y < worldHeight; y++) {
                    recolor(grid[x][y]);
                }
            }
        }
    }


    public static void spreadWithMouse(int mouseX, int mouseY) throws AgentException {
        if (grid == null) return;
        int px = mouseX - minPxcor;
        int py = mouseY - minPycor;
        if (px >= 0 && px < worldWidth && py >= 0 && py < worldHeight) {
            hearRumor(grid[px][py], allowRelearningState);
        }
    }

    public static double getClique() {
        if (grid == null) return 0.0;
        double count = 0;
        for (int x = 0; x < worldWidth; x++) {
            for (int y = 0; y < worldHeight; y++) {
                if (grid[x][y].heardRumor()) count++;
            }
        }
        return count;
    }

    public static double getPreviousClique() {
        if (grid == null) return 0.0;
        double count = 0;
        for (int x = 0; x < worldWidth; x++) {
            for (int y = 0; y < worldHeight; y++) {
                if (grid[x][y].heardRumor() && grid[x][y].firstHeard < ticks) count++;
            }
        }
        return count;
    }

    public static double getTicks() {
        return (double) Math.max(0, ticks);
    }

    private static void hearRumor(PatchData pd, boolean allowRelearning) throws AgentException {
        if (pd.forgotten && !allowRelearning) return;
        if (pd.forgotten && allowRelearning) {
            pd.forgotten = false;
        }
        if (!pd.heardRumor()) {
            pd.firstHeard = (ticks >= 0) ? (ticks + 1) : 0;
        }
        pd.timesHeard++;
        recolor(pd);
    }

    private static void forgetRumor(PatchData pd) throws AgentException {
        pd.forgotten = true;
        recolor(pd);
    }

    private static void recolor(PatchData pd) throws AgentException {
        if (colorMode == 0) {
            if (pd.forgotten) {
                pd.nlPatch.setVariable(2, 5.0);
            } else if (pd.heardRumor()) {
                pd.nlPatch.setVariable(2, 15.0);
            } else {
                pd.nlPatch.setVariable(2, 105.0);
            }
        } else if (colorMode == 1) {
            if (pd.heardRumor()) {
                double c = Color.getClosestColorNumberByARGB(
                    scaleColor(java.awt.Color.YELLOW, pd.firstHeard, worldWidth, 0).getRGB()
                );
                pd.nlPatch.setVariable(2, c);
            } else {
                pd.nlPatch.setVariable(2, 0.0);
            }
        } else {
            double c = Color.getClosestColorNumberByARGB(
                scaleColor(java.awt.Color.GREEN, pd.timesHeard, 0, worldWidth).getRGB()
            );
            pd.nlPatch.setVariable(2, c);
        }
    }

    private static java.awt.Color scaleColor(java.awt.Color base, double val, double min, double max) {
        double ratio = (val - min) / (max - min);
        ratio = Math.max(0.0, Math.min(1.0, ratio));
        return new java.awt.Color(
            (int) (base.getRed() * ratio),
            (int) (base.getGreen() * ratio),
            (int) (base.getBlue() * ratio)
        );
    }
    
        public static double getKnowsRumorCount() {
        if (grid == null) return 0.0;
        double count = 0;
        for (int x = 0; x < worldWidth; x++) {
            for (int y = 0; y < worldHeight; y++) {
                if (grid[x][y].knowsRumor()) count++;
            }
        }
        return count;
    }

}
