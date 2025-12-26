package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.programs.UnitTargetPathFinder;

import java.util.*;

public class UnitTargetPathFinderImpl implements UnitTargetPathFinder {

    private static final int WIDTH = 27;
    private static final int HEIGHT = 21;

    @Override
    public List<Edge> getTargetPath(Unit attackUnit, Unit targetUnit, List<Unit> existingUnitList) {

        boolean[][] blocked = new boolean[WIDTH][HEIGHT];

        // Заполняем занятые клетки
        for (Unit u : existingUnitList) {
            if (u.isAlive()) {
                blocked[u.getxCoordinate()][u.getyCoordinate()] = true;
            }
        }

        int startX = attackUnit.getxCoordinate();
        int startY = attackUnit.getyCoordinate();
        int endX = targetUnit.getxCoordinate();
        int endY = targetUnit.getyCoordinate();

        PriorityQueue<Node> open = new PriorityQueue<>(Comparator.comparingInt(n -> n.f));
        Node[][] nodes = new Node[WIDTH][HEIGHT];
        boolean[][] visited = new boolean[WIDTH][HEIGHT];

        // Инициализация узлов
        for (int x = 0; x < WIDTH; x++) {
            for (int y = 0; y < HEIGHT; y++) {
                nodes[x][y] = new Node(x, y);
            }
        }

        Node start = nodes[startX][startY];
        start.g = 0;
        start.h = heuristic(startX, startY, endX, endY);
        start.f = start.g + start.h;
        open.add(start);

        int[] dx = {-1, 0, 1, 0, -1, -1, 1, 1};
        int[] dy = {0, -1, 0, 1, -1, 1, -1, 1};

        while (!open.isEmpty()) {
            Node current = open.poll();
            if (visited[current.x][current.y]) continue;
            visited[current.x][current.y] = true;

            if (current.x == endX && current.y == endY) break;

            for (int i = 0; i < dx.length; i++) {
                int nx = current.x + dx[i];
                int ny = current.y + dy[i];

                if (nx >= 0 && nx < WIDTH && ny >= 0 && ny < HEIGHT && !visited[nx][ny]) {
                    if (!blocked[nx][ny] || (nx == endX && ny == endY)) {
                        int tentativeG = current.g + 1;
                        Node neighbor = nodes[nx][ny];
                        if (tentativeG < neighbor.g) {
                            neighbor.g = tentativeG;
                            neighbor.h = heuristic(nx, ny, endX, endY);
                            neighbor.f = neighbor.g + neighbor.h;
                            neighbor.parent = current;
                            open.add(neighbor);
                        }
                    }
                }
            }
        }

        // Восстановление пути
        List<Edge> path = new ArrayList<>();
        Node node = nodes[endX][endY];
        if (node.parent == null && !(startX == endX && startY == endY)) {
            return path; // путь не найден
        }

        while (node != null) {
            path.add(new Edge(node.x, node.y));
            node = node.parent;
        }

        Collections.reverse(path);
        return path;
    }

    private int heuristic(int x1, int y1, int x2, int y2) {
        return Math.max(Math.abs(x1 - x2), Math.abs(y1 - y2));
    }

    private static class Node {
        int x, y;
        int g = Integer.MAX_VALUE;
        int h = 0;
        int f = Integer.MAX_VALUE;
        Node parent = null;

        Node(int x, int y) {
            this.x = x;
            this.y = y;
        }
    }
}
