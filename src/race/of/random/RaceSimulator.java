/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package race.of.random;

/**
 *
 * @author Admin
 */
import java.util.*;
public class RaceSimulator {
  private RaceTrack track;
  private ArrayList<Car> allCars;
private HashMap<Integer,checkPoint> checkpoints;
private PriorityQueue<Event> event;
private double currentTime;
private Random random;

    public RaceSimulator(RaceTrack track) {
        this.track = track;
        this.allCars = new ArrayList<>();
        this.checkpoints = new HashMap<>();
        this.event = new PriorityQueue<>();
        this.currentTime = 0.0;
        this.random = new Random();
        initializeCheckPoints();
    }
    private void initializeCheckPoints(){
        checkPoint.checkPointType[] randomTypes = {
            checkPoint.checkPointType.PRIORITY_HIGH,
            checkPoint.checkPointType.FIFO,
            checkPoint.checkPointType.LIFO
        };
        for (int i = 0; i <track.getNumberOfCheckPoints(); i++) {
            checkPoint checkpoint;
            if(i==0){
                checkpoint = new checkPoint(i,checkPoint.checkPointType.START);
            }else if(i==10){
                 checkpoint = new checkPoint(i,checkPoint.checkPointType.PIT);
            }else if(i==15){
                 checkpoint = new checkPoint(i,checkPoint.checkPointType.FINISH);
            }else{
                checkPoint.checkPointType randomType = randomTypes[random.nextInt(randomTypes.length)];
                 checkpoint = new checkPoint(i,randomType);
            }
            
            checkpoints.put(i,checkpoint);
        }
        System.out.println("====CHECKPOINT CONFIGURATION======");
        for (int i = 0; i <track.getNumberOfCheckPoints(); i++) {
            System.out.println(checkpoints.get(i));
        }
        System.out.println("===================================\n");
    }
    public void initializeRace(int numberCars){
        System.out.println("==============INITIALIZING RACE ==============");
        System.out.println("NUMBER OF CARS : "+numberCars+"\n");
        
        Car.BehaviorType[] behaviors = Car.BehaviorType.values();
        for(int i=1;i<= numberCars;i++){
            Car car = new Car(i);
            car.setBehavior(behaviors[random.nextInt(behaviors.length)]);
            car.setSpeed(0.8 + 0.7 * random.nextDouble()); // Speed between 0.8x and 1.5x
            
            allCars.add(car);
            checkpoints.get(0).addCar(car);
        }
        processCheckPoint(0);
        
        System.out.println("=====Race initialized all cars at START.========\n");
    }
    
    public void runSimulation(){
        System.out.println("================RACE STARTED ============\n");
        
        int eventcount =0;
         while(!event.isEmpty()){
             Event events = event.poll();
             currentTime = events.getArrivalTime();
             
             eventcount++;
             
             if(events.getType() == Event.EventType.ARRIVAL){
                 handleArrival(events);
             }
             if(eventcount>10000){
                 System.out.println("\n Event limit reached Ending simulation");
                 break;
             }
             
         }
         System.out.println("\n=============RACE FINISHED=======================\n");
    }
    
    public boolean stepSimulation(double timeStep) {
        double targetTime = currentTime + timeStep;
        
        // Process all events whose arrival time is <= targetTime
        while (!event.isEmpty() && event.peek().getArrivalTime() <= targetTime) {
            Event nextEvent = event.poll();
            currentTime = nextEvent.getArrivalTime();
            if (nextEvent.getType() == Event.EventType.ARRIVAL) {
                handleArrival(nextEvent);
            }
        }
        
        currentTime = targetTime;
        
        // Check if there are active cars
        boolean activeCars = false;
        for (Car car : allCars) {
            if (car.isActive()) {
                activeCars = true;
                break;
            }
        }
        return activeCars || !event.isEmpty();
    }

    public void handleArrival(Event events){
        Car car = events.getCar();
        int checkpointNum = events.getCheckpoint();
        checkPoint checkpoint = checkpoints.get(checkpointNum);
      
         System.out.printf("[Time %.1f] Car %d arrived at %s\n", 
            currentTime, car.getCarNumber(), checkpoint);
         car.setOnRoad(false);
         car.setCurrentCheckPoint(checkpointNum);
         
         checkpoint.addCar(car);
         
         if(!car.isActive()){
             return;
         }
         processCheckPoint(checkpointNum);
    }
    
    public void processCheckPoint(int checkpointNum){
        checkPoint checkpoint = checkpoints.get(checkpointNum);
        
        if(checkpoint.getType() == checkPoint.checkPointType.PIT||
                checkpoint.getType() == checkPoint.checkPointType.FINISH){
            return;
        }
        
        while(checkpoint.hasCars()){
            Car car = checkpoint.getNextCar();
            
            if(car == null)
                break;
             System.out.printf("[Time %.1f] Car %d departing from %s\n", 
                currentTime, car.getCarNumber(), checkpoint);
             
             Road nextRoad = null;
             if (car.getBehavior() == Car.BehaviorType.SMART) {
                 List<Road> path = track.getShortestPath(checkpointNum, 15, false);
                 if (path != null && !path.isEmpty()) {
                     nextRoad = path.get(0);
                 } else {
                     nextRoad = track.getRandomRoad(checkpointNum);
                 }
             } else if (car.getBehavior() == Car.BehaviorType.PIT_AVOIDER) {
                 List<Road> path = track.getShortestPath(checkpointNum, 15, true);
                 if (path != null && !path.isEmpty()) {
                     nextRoad = path.get(0);
                 } else {
                     // Get all roads from here that do not end at checkpoint 10 (PIT)
                     List<Road> safeRoads = new ArrayList<>();
                     for (Road r : track.getRoadFrom(checkpointNum)) {
                         if (r.getEnd() != 10) {
                             safeRoads.add(r);
                         }
                     }
                     if (!safeRoads.isEmpty()) {
                         nextRoad = safeRoads.get(random.nextInt(safeRoads.size()));
                     } else {
                         nextRoad = track.getRandomRoad(checkpointNum);
                     }
                 }
             } else {
                 nextRoad = track.getRandomRoad(checkpointNum);
             }
             
             if(nextRoad == null){
                 System.out.printf("  Car %d has no available roads from checkpoint %d\n", 
                    car.getCarNumber(), checkpointNum);
                car.eliminate();
                continue;
             }
             
             int nextCheckPoint = nextRoad.getEnd();
             int distance = nextRoad.getDistance();
             
             System.out.printf("  → Car %d chose road to checkpoint %d (distance: %d)\n", 
                car.getCarNumber(), nextCheckPoint, distance);
             
             car.addDistance(distance);
             
             // Speed factors into arrival time
             double travelTime = distance / car.getSpeed();
             double arrivalTime = currentTime + travelTime;
             
             // Set visual tracking states
             car.setOnRoad(true);
             car.setDepartureTime(currentTime);
             car.setArrivalTime(arrivalTime);
             car.setLastCheckPoint(checkpointNum);
             car.setTargetCheckPoint(nextCheckPoint);
             
             Event arrivalEvent = new Event(car,nextCheckPoint,arrivalTime,Event.EventType.ARRIVAL);
             event.add(arrivalEvent);
        }
    }
    
    public double getCurrentTime() {
        return currentTime;
    }
   public void displayResults(){
     ArrayList<Car> finishers = new ArrayList<>();
     ArrayList<Car> dnfCars = new ArrayList<>();
        
        for(Car car : allCars){
            if(car.isFinished()){
                finishers.add(car);
                
            }else{
                dnfCars.add(car);
            }
        }
        finishers.sort(Comparator.comparingInt(Car::getTotalDistance));
        System.out.println("===================LEADERBOARD ==========");
        if(finishers.isEmpty()){
            System.out.println("No cars finished the race");
        }else{
            System.out.println("Finishers:");
            for(int i=0;i<finishers.size();i++){
                Car car = finishers.get(i);
                 System.out.printf("  %d. Car %d (Total distance: %d)\n", 
                    i + 1, car.getCarNumber(), car.getTotalDistance());
            }
        }
        if(!dnfCars.isEmpty()){
            System.out.println("\n DID NOT FINISH:");{
            for(Car car:dnfCars){
              System.out.printf("  Car %d (stopped at checkpoint %d)\n", 
                    car.getCarNumber(), car.getCurrentCheckPoint());  
            }
        }
            System.out.println("=====================================\n");
        }
        }
   public void showCarPath(int carNumber){
       for(Car car:allCars){
           if(car.getCarNumber()==carNumber){
               car.printPath();
               return;
           }
       }
       System.out.println("car "+carNumber+"not found.");
   }
   public void showAllPath(){
       System.out.println("====== CAR PATHS=======");
       for(Car car:allCars){
           car.printPath();;
       }
       System.out.println("==========================\n");
   }

    public ArrayList<Car> getAllCars() {
        return allCars;
    }

    public HashMap<Integer, checkPoint> getCheckpoints() {
        return checkpoints;
    }
   
    


}
