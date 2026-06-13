/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package race.of.random;

/**
 *
 * @author Admin
 */
import java.io.File;
import java.io.FileNotFoundException;
import java.util.*;
import java.util.Scanner;

public class RaceTrack {
     private HashMap<Integer,ArrayList<Road>> adjacentList;
     private int numberOfCheckPoints;
     private int numberOfRoad;
     
     public RaceTrack(){
         adjacentList = new HashMap<>();
     }
     
     public void loadFormat(){
         try{
             File file = new File("racetrack.txt");
             if(!file.exists()){
                 System.out.println("Error race track file not fount");
                 return;
             }
             Scanner scn = new Scanner(file);
             
             numberOfCheckPoints = scn.nextInt();
             
             numberOfRoad = scn.nextInt();
             
             for(int i =0; i< numberOfCheckPoints;i++){
                 adjacentList.put(i, new ArrayList<>());
             }
             
             for(int i =0; i<numberOfRoad;i++){
                 int start = scn.nextInt();
                 int end = scn.nextInt();
                 int distance = scn.nextInt();
                 
                 Road road = new Road(start,end,distance);
                 adjacentList.get(start).add(road);
             }
             scn.close();
             System.out.println("Race Track loaded successfully");
             System.out.println("check points : "+numberOfCheckPoints);
             System.out.println("Road : "+numberOfRoad);
                     
         }catch(FileNotFoundException e){
             System.out.println("ERROR racetrack.txt  file not found");
             e.printStackTrace();
         }
     }
     public ArrayList<Road> getRoadFrom(int checkPoint){
         return adjacentList.getOrDefault(checkPoint, new ArrayList<>());
     }
     public Road getRandomRoad(int checkPoint){
         ArrayList<Road> roads = getRoadFrom(checkPoint);
         if(roads.isEmpty()){
             return null;
         }
         int randomIndex = (int)(Math.random()*roads.size());
         return roads.get(randomIndex);
     }

    public int getNumberOfCheckPoints() {
        return numberOfCheckPoints;
    }

    public int getNumberOfRoad() {
        return numberOfRoad;
    }
    public  void printTrack(){
        System.out.println("\n=================RaceTrack Structure===========");
        for (int i = 0; i <numberOfCheckPoints; i++) {
            ArrayList<Road> roads = getRoadFrom(i);
            System.out.println("check point "+i);
            
            if(i==0)
                System.out.println("Start");
            else if(i==10)
                System.out.println("PIT - ELIMINATION");
            else if(i==15)
                System.out.println("FINISH");
            System.out.println(":");
            
            if(roads.isEmpty()){
                System.out.println("No outgoing roads");
            }else{
                for(Road road: roads){
                    System.out.println("-->"+road.getEnd()+"(distance: "+road.getDistance()+")");
                }
            }
            
        }
        System.out.println("=================================================\n");
    }

    public List<Road> getShortestPath(int start, int end, boolean avoidPit) {
        if (start == end) {
            return new ArrayList<>();
        }

        // Distance map
        Map<Integer, Integer> dist = new HashMap<>();
        // Predecessor road map (node -> Road that got us there)
        Map<Integer, Road> prevRoad = new HashMap<>();
        // Priority queue of nodes, sorted by distance
        PriorityQueue<Integer> pq = new PriorityQueue<>(Comparator.comparingInt(node -> dist.getOrDefault(node, Integer.MAX_VALUE)));
        
        // Initialize distances
        for (int i = 0; i < numberOfCheckPoints; i++) {
            dist.put(i, Integer.MAX_VALUE);
        }
        dist.put(start, 0);
        pq.add(start);
        
        Set<Integer> visited = new HashSet<>();
        
        while (!pq.isEmpty()) {
            int u = pq.poll();
            if (u == end) {
                break;
            }
            if (visited.contains(u)) {
                continue;
            }
            visited.add(u);
            
            ArrayList<Road> roads = getRoadFrom(u);
            for (Road road : roads) {
                int v = road.getEnd();
                
                // If we are avoiding PIT, ignore any road leading to checkpoint 10
                if (avoidPit && v == 10) {
                    continue;
                }
                
                int alt = dist.get(u) + road.getDistance();
                if (alt < dist.get(v)) {
                    dist.put(v, alt);
                    prevRoad.put(v, road);
                    pq.add(v);
                }
            }
        }
        
        // Reconstruct path
        if (!prevRoad.containsKey(end)) {
            return null; // No path found
        }
        
        List<Road> path = new LinkedList<>();
        int curr = end;
        while (curr != start) {
            Road road = prevRoad.get(curr);
            path.add(0, road);
            curr = road.getStart();
        }
        return path;
    }
}
