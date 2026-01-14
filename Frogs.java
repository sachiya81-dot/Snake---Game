
public class Frogs {

    public static final int FROG_COUNT = 3;

    private static Point[] positions = initializeFrogs();

    public static Point[] getPositions() {
        return positions;
    }

    public static void replaceFrog(Point frog) {
        for (int i = 0; i < positions.length; i++) {
            if (positions[i] != null && positions[i].equals(frog)) {
                positions[i] = Board.getRandomEmptyPoint();
                break;
            }
        }
        Game.drawFrogsOnBoard();
    }

    private static Point[] initializeFrogs() {
        Point[] positions = new Point[FROG_COUNT];
        for (int i = 0; i < FROG_COUNT; i++) {
            Point frog = Board.getRandomEmptyPoint();
            positions[i] = frog;
            Game.drawFrogOnBoard(frog);
        }
        return positions;
    }

    public static void moveFrogs() {
        for (int i = 0; i < positions.length; i++) {
            Point frog = positions[i];
            if (frog == null) continue;

            if (Game.rollChance(0.4)) {
                int[][] directions = { {-1,0}, {1,0}, {0,-1}, {0,1} };
                int[] dir = directions[Game.rand.nextInt(directions.length)];
                int newX = frog.getX() + dir[0];
                int newY = frog.getY() + dir[1];

                Point newPos = new Point(newX, newY);

                if (!Board.isOutside(newPos)
                    && Board.isEmpty(newPos)
                    && !Board.isSnake(newPos)
                    && !Board.isBlock(newPos)
                    && !Board.isFood(newPos)) {

                    positions[i] = newPos;
                }
            }
        }

        Game.drawFrogsOnBoard();
    }

}
