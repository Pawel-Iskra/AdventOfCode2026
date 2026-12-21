package solutions.day12;

public record Door(Side side, int position) {

    @Override
    public String toString() {
        return side + "-" + position;
    }
}
