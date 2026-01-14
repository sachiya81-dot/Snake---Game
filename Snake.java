import java.util.Arrays;

public class Snake {

    public static final double GROWTH_FACTOR = 1.5;

    private static Point[] body = {
        new Point(0, 4),
        new Point(0, 3),
        new Point(0, 2),
        new Point(0, 1),
        new Point(0, 0)
    };
    private static int length = body.length;

    private static Point[] mirrorBody = {
        new Point(9, 5),
        new Point(9, 6),
        new Point(9, 7),
        new Point(9, 8),
        new Point(9, 9)
    };
    private static int mirrorLength = mirrorBody.length;

    private static boolean numericSkin = false;

    public static Point[] getBody() {
        return body;
    }

    public static int getLength() {
        return length;
    }

    public static Point[] getMirrorBody() {
        return mirrorBody;
    }

    public static int getMirrorLength() {
        return mirrorLength;
    }

    public static boolean isNumericSkin() {
        return numericSkin;
    }

    public static void move(String dir) {
        Point nextPoint = Game.getNextPoint(body[0], dir);

        if (nextPoint == null || Board.isOutside(nextPoint)) {
            checkDefeat();
            return;
        }

        if (Board.isBlock(nextPoint) && Game.getRemoveCount() > 0) {
            Board.getCells()[nextPoint.getX()][nextPoint.getY()] = 0;
            Game.decreaseRemoveCount();
        }

        if (Board.canMoveTo(nextPoint) || (Board.isBlock(nextPoint) && Game.getRemoveCount() >= 0)) {
            handleFood(nextPoint);

            for (int i = length - 1; i >= 1; i--) {
                body[i] = body[i - 1];
            }
            body[0] = nextPoint;

            Game.drawSnakeOnBoard();

            String mirrorDir = switch (dir) {
                case "w" -> "s";
                case "s" -> "w";
                case "a" -> "d";
                case "d" -> "a";
                default -> dir;
            };
            moveMirror(mirrorDir);

            Frogs.moveFrogs();

            checkDefeat();
        } else {
            checkDefeat();
        }
    }

    private static void moveMirror(String dir) {
        Point nextPoint = Game.getNextPoint(mirrorBody[0], dir);
        if (nextPoint == null || Board.isOutside(nextPoint)) return;

        if (Board.isBlock(nextPoint) && Game.getRemoveCount() > 0) {
            Board.getCells()[nextPoint.getX()][nextPoint.getY()] = 0;
            Game.decreaseRemoveCount();
        }

        if (Board.canMoveTo(nextPoint) || (Board.isBlock(nextPoint) && Game.getRemoveCount() >= 0)) {
            if (Board.isFood(nextPoint)) {
                Frogs.replaceFrog(nextPoint);

                // 🍎 Either snake eating → both grow
                growMirrorSnake();
                growSnake();

                Game.increaseEaten();

                if (Game.getEaten() % 10 == 0) {
                    Point blockPos = Board.getRandomEmptyPoint();
                    if (blockPos != null) {
                        Board.getCells()[blockPos.getX()][blockPos.getY()] = Board.BLOCK_CHAR;
                    }
                }
                checkVictory();
            }


            for (int i = mirrorLength - 1; i >= 1; i--) {
                mirrorBody[i] = mirrorBody[i - 1];
            }
            mirrorBody[0] = nextPoint;
        }
    }

    private static void growSnake() {
        if (length == body.length) {
            body = Arrays.copyOf(body, (int)(body.length * GROWTH_FACTOR));
        }
        length++;
    }

    private static void growMirrorSnake() {
        if (mirrorLength == mirrorBody.length) {
            mirrorBody = Arrays.copyOf(mirrorBody, (int)(mirrorBody.length * GROWTH_FACTOR));
        }
        mirrorLength++;
    }

    private static void handleFood(Point nextPoint) {
        if (Board.isFood(nextPoint)) {
            if (Game.rollChance(0.1)) {
                Frogs.replaceFrog(nextPoint);
                System.out.println("frog escaped");
            } else {
                Frogs.replaceFrog(nextPoint);

                growSnake();
                growMirrorSnake();

                Game.increaseEaten();

                if (Game.getEaten() % 10 == 0) {
                    Point blockPos = Board.getRandomEmptyPoint();
                    if (blockPos != null) {
                        Board.getCells()[blockPos.getX()][blockPos.getY()] = Board.BLOCK_CHAR;
                    }
                }

                checkVictory();
            }
        }
    }


    private static void checkVictory() { 
        if (!Board.hasEmptyCell()) { 
            System.out.println("you won!"); 
            System.exit(0); 
        } 
    }

    private static void checkDefeat() {
        Point head = body[0];

        boolean canMove =
            Board.canMoveTo(head.getX() - 1, head.getY()) ||
            Board.canMoveTo(head.getX() + 1, head.getY()) ||
            Board.canMoveTo(head.getX(), head.getY() - 1) ||
            Board.canMoveTo(head.getX(), head.getY() + 1);

        boolean blockNearby = false;
        int[][] directions = {{-1,0}, {1,0}, {0,-1}, {0,1}};
        for (int[] dir : directions) {
            int nx = head.getX() + dir[0];
            int ny = head.getY() + dir[1];
            if (!Board.isOutside(nx, ny) && Board.isBlock(nx, ny)) {
                blockNearby = true;
                break;
            }
        }

        if (!canMove && Board.hasEmptyCell() &&
            (!blockNearby || Game.getRemoveCount() == 0) &&
            Game.getReverseCount() == 0) {
            Board.print(Game.getReverseCount(), Game.getRemoveCount(), Game.getEaten());
            System.out.println("you lost!");
            System.exit(0);
        }
    }

    public static void reverse() {
        for (int i = 0; i < length / 2; i++) {
            Point temp = body[i];
            body[i] = body[length - 1 - i];
            body[length - 1 - i] = temp;
        }

        for (int i = 0; i < mirrorLength / 2; i++) {
            Point temp = mirrorBody[i];
            mirrorBody[i] = mirrorBody[mirrorLength - 1 - i];
            mirrorBody[mirrorLength - 1 - i] = temp;
        }

        Game.drawSnakeOnBoard();
        Board.print(Game.getReverseCount(), Game.getRemoveCount(), Game.getEaten());
    }

    public static void toggleSkin() {
        numericSkin = !numericSkin;
        Game.drawSnakeOnBoard();
        Game.drawFrogsOnBoard();
        Board.print(Game.getReverseCount(), Game.getRemoveCount(), Game.getEaten());
    }

}
