/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package race.of.random;

import java.util.*;
public class PathVerifier {
    private RaceTrack track;

    public PathVerifier(RaceTrack track) {
        this.track = track;
    }
    
    public void checkPath(int start,int end){
        if(start == end){
            System.out.println("Start and end are the same check point");
            return;
            
        }
        Queue<Integer> queue = new LinkedList<>();
        HashSet<Integer> visited= new HashSet<>();
        HashMap<Integer,Integer> parent = new HashMap<>();
        
        queue.add(start);
        visited.add(start);
        parent.put(start, -1);
        
        boolean found = false;
        while(!queue.isEmpty() && !found){
            int current = queue.poll();
            
            ArrayList<Road> roads = track.getRoadFrom(current);
            for(Road road : roads){
                int next = road.getEnd();
                if(!visited.contains(next)){
                    visited.add(next);
                    parent.put(next, current);
                    queue.add(next);
                    
                    if(next == end){
                        found = true;
                        break;
                    }
                }
            }
        }
        if(found){
            System.out.println("path Exists from checkpoint "+start+"to "+end);
            
            ArrayList<Integer> path = new ArrayList<>();
            int current = end;
            while (current != -1) {
                path.add(0, current);
                current = parent.get(current);
            }
            
            System.out.print("  Path: ");
            for (int i = 0; i < path.size(); i++) {
                System.out.print(path.get(i));
                if (i < path.size() - 1) System.out.print(" → ");
            }
            System.out.println();
        } else {
            System.out.println("✗ NO PATH exists from checkpoint " + start + " to " + end);
        }
        }
    }

