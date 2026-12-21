package solutions.day12;

public record ShortestPathFromDoorToDoor(Door doorFrom, Door doorTo, long cost) {

    @Override
    public String toString() {
        return "{" +
                "doorFrom=" + doorFrom +
                ", doorTo=" + doorTo +
                ", cost=" + cost +
                '}';
    }
}
