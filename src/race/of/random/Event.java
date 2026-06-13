/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package race.of.random;

/**
 *
 * @author Admin
 */
public class Event implements Comparable<Event>{
    private Car car;
    private int checkpoint;
    private double arrivalTime;
    private EventType type;
    
    public enum EventType{
        ARRIVAL,
        DEPARTURE
        
    }

    public Event(Car car, int checkpoint, double arrivalTime, EventType type) {
        this.car = car;
        this.checkpoint = checkpoint;
        this.arrivalTime = arrivalTime;
        this.type = type;
    }
    @Override
    public int compareTo(Event event){
        return Double.compare(arrivalTime, event.arrivalTime);
    }

    public Car getCar() {
        return car;
    }

    public int getCheckpoint() {
        return checkpoint;
    }

    public double getArrivalTime() {
        return arrivalTime;
    }

    public EventType getType() {
        return type;
    }
     @Override
    public String toString() {
        return String.format("[Time %.1f] %s %s at checkpoint %d", 
            arrivalTime, car, type, checkpoint);
    }
    
    
}
