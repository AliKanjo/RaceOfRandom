/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package race.of.random;

import java.util.Comparator;
import java.util.LinkedList;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Stack;

/**
 *
 * @author Admin
 */
public class checkPoint {
    private int number;
    private checkPointType type;
    private PriorityQueue<Car> priorityqueue;
    private Queue<Car> queue;
    private Stack<Car> stack;
    
    public enum checkPointType{
        START,
        PRIORITY_HIGH,
        FIFO,
        LIFO,
        PIT,
        FINISH
    }

    public checkPoint(int number, checkPointType type) {
        this.number = number;
        this.type = type;
        
        switch(type){
            case START:
                priorityqueue = new PriorityQueue<>(Comparator.comparingInt(Car::getCarNumber));
                break;
            case PRIORITY_HIGH:
                priorityqueue = new PriorityQueue<>((a,b)-> b.getCarNumber()-a.getCarNumber());
                break;
            case FIFO:
                queue = new LinkedList<>();
                break;
            case LIFO:
                stack = new Stack<>();
                break;
            case PIT:
            case FINISH:
                
                break;
               
        }
    }
    public void addCar(Car car){
        switch(type){
            case START:
            case PRIORITY_HIGH:
                priorityqueue.add(car);
                break;
            case FIFO:
                queue.add(car);
                break;
            case LIFO:
                stack.push(car);
                break;
            case PIT :
                car.eliminate();
                break;
            case FINISH:
                car.finish();
                break;
        }
    }
    public Car getNextCar(){
        switch(type){
            case START:
            case PRIORITY_HIGH:
                return priorityqueue.isEmpty()? null : priorityqueue.poll();
            case FIFO:
               return queue.isEmpty()?null:queue.poll();
            case LIFO:
               return stack.isEmpty()?null : stack.pop();
              
            case PIT :
            case FINISH:
                return null;
            default:
                return null;
        }
    }
    public boolean hasCars(){
        switch(type){
            case START:
            case PRIORITY_HIGH:
               return !priorityqueue.isEmpty();
            case FIFO:
              return  !queue.isEmpty();
            case LIFO:
                return !stack.isEmpty();
            default:
                return false;
        }
    }
    public int getCarCount(){
        switch(type){
            case START:
            case PRIORITY_HIGH:
               return priorityqueue.size();
            case FIFO:
               return queue.size();
            case LIFO:
              return  stack.size();
            default:
                return 0;
        }
    }

    public int getNumber() {
        return number;
    }

    public checkPointType getType() {
        return type;
    }
    public String getTYpeDescription(){
        switch(type){
            case START:
                return" START (lower car # first)";
            case PRIORITY_HIGH:
               return "PRIORITY (higher car # first)";
            case FIFO:
                return "FIFO (first arrival first)";
            case LIFO:
               return "LIFO (last arrival first)";
            case PIT :
                return "PIT (elimination)";
            case FINISH:
               return "FINISH"; 
            default:
                return "unknown";
        }
    }

    @Override
    public String toString() {
        return "checkPoint{" + "number=" + number +  "{"+getTYpeDescription()+'}';
    }
    
    
}
