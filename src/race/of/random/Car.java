/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package race.of.random;

/**
 *
 * @author Admin
 */
import java.util.ArrayList;
public class Car {
    private int carNumber;
    private int currentCheckPoint;
    private boolean isActive;
    private boolean isFinished;
    private ArrayList<Integer> pathHistory;
    private int totalDistance;

    public enum BehaviorType {
        RANDOM,
        SMART,
        PIT_AVOIDER
    }

    private double speed;
    private BehaviorType behavior;
    private boolean isOnRoad;
    private double departureTime;
    private double arrivalTime;
    private int lastCheckPoint;
    private int targetCheckPoint;

    public Car(int carNumber) {
        this.carNumber = carNumber;
        this.currentCheckPoint = 0;
        this.isActive = true;
        this.isFinished = false;
        this.pathHistory = new ArrayList<>();
        this.totalDistance = 0;
        pathHistory.add(0);
        this.speed = 1.0;
        this.behavior = BehaviorType.RANDOM;
        this.isOnRoad = false;
        this.departureTime = 0.0;
        this.arrivalTime = 0.0;
        this.lastCheckPoint = 0;
        this.targetCheckPoint = 0;
    }
    public void setCurrentCheckPoint(int checkPoint){
        this.currentCheckPoint = checkPoint;
        pathHistory.add(checkPoint);
    }
    public void eliminate(){
        this.isActive = false;
        System.out.println("Car "+ carNumber+" fell into PIT and is eliminated");
    }
    public void finish(){
        this.isFinished = true;
        this.isActive = false;
        System.out.println("car "+carNumber +" Crossed the Finish Line");
    }
    public void addDistance(int distance){
        this.totalDistance+=distance;
    }

    public ArrayList<Integer> getPathHistory() {
        return pathHistory;
    }
    public void printPath(){
        System.out.println("car "+carNumber+" Path:");
        for (int i = 0; i < pathHistory.size(); i++) {
            System.out.print(pathHistory.get(i));
            if(i<pathHistory.size()-1){
                System.out.print(" --> ");
            }
        }
        System.out.println(" (Total distance :"+totalDistance+")");
    }

    public int getCarNumber() {
        return carNumber;
    }

    public int getCurrentCheckPoint() {
        return currentCheckPoint;
    }

    public boolean isActive() {
        return isActive;
    }

    public boolean isFinished() {
        return isFinished;
    }

    public int getTotalDistance() {
        return totalDistance;
    }

    public double getSpeed() {
        return speed;
    }

    public void setSpeed(double speed) {
        this.speed = speed;
    }

    public BehaviorType getBehavior() {
        return behavior;
    }

    public void setBehavior(BehaviorType behavior) {
        this.behavior = behavior;
    }

    public boolean isOnRoad() {
        return isOnRoad;
    }

    public void setOnRoad(boolean onRoad) {
        this.isOnRoad = onRoad;
    }

    public double getDepartureTime() {
        return departureTime;
    }

    public void setDepartureTime(double departureTime) {
        this.departureTime = departureTime;
    }

    public double getArrivalTime() {
        return arrivalTime;
    }

    public void setArrivalTime(double arrivalTime) {
        this.arrivalTime = arrivalTime;
    }

    public int getLastCheckPoint() {
        return lastCheckPoint;
    }

    public void setLastCheckPoint(int lastCheckPoint) {
        this.lastCheckPoint = lastCheckPoint;
    }

    public int getTargetCheckPoint() {
        return targetCheckPoint;
    }

    public void setTargetCheckPoint(int targetCheckPoint) {
        this.targetCheckPoint = targetCheckPoint;
    }

    @Override
    public String toString(){
        return "car "+ carNumber + " (" + behavior + ", speed: " + String.format("%.2f", speed) + ")";
    }
    
    
    
}
