/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package race.of.random;

/**
 *
 * @author Admin
 */
public class Road {
    private int start;
    private int end;
    private int distance;

    public Road(int start, int end, int distance) {
        this.start = start;
        this.end = end;
        this.distance = distance;
    }

    public int getStart() {
        return start;
    }

    public int getEnd() {
        return end;
    }

    public int getDistance() {
        return distance;
    }

    @Override
    public String toString() {
        return "Road{" + "start=" + start + ", end=" + end + ", distance=" + distance + '}';
    }
    
    
}
