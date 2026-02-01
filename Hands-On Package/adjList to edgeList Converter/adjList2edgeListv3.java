import java.io.FileReader;
import java.io.BufferedReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.LinkedList;
import java.util.stream.Collectors;
import java.util.HashMap;

public class adjList2edgeListv3 {
    // Define conversion methods
    // CSV to List of Lists
    public static List<List<String>> readCsvToListOfLists(String csvFileName) throws IOException {
        try (BufferedReader sc = new BufferedReader(new FileReader(csvFileName))) {
            return sc.lines()
                    .map(line -> Arrays.asList(line.split(",")))
                    .collect(Collectors.toList());
        }
    }
    // Lists of Lists to CSV
    public static void writeListListToCsv(List<List<String>> data, String csvFileName) throws IOException {
        try (FileWriter writer = new FileWriter(csvFileName)) {
            for (List<String> row : data) {
                // Join the elements of the inner list with a comma
                String line = String.join(",", row);
                writer.append(line);
                writer.append("\n"); // Add a newline character for the next row
            }
        }
    }
    public static void main (String[] args) throws IOException {
        // Input adjacency list
        BufferedReader sc = new BufferedReader(new InputStreamReader(System.in));
        System.out.println("Welcome! Ensure that your adjacency list is in the same parent folder as this application.");
        System.out.println("For UNWEIGHTED graph, ENTER 'u'.");
        System.out.println("For WEIGHTED graph, ENTER 'w'.");
        String wt = sc.readLine();
        System.out.println("For UNDIRECTED graph, ENTER 'u'.");
        System.out.println("For DIRECTED graph, ENTER 'd'.");
        String type = sc.readLine();
        System.out.println("Enter the .csv file name of your adjacency list:");
        String inputCsvFileName = sc.readLine();
        System.out.println("Enter the .csv file name of the edge list to generate:");
        String outputCsvFileName = sc.readLine();
        List<List<String>> adjList = readCsvToListOfLists(inputCsvFileName);

        // Initialise data structure for edge list
        List<List<String>> edgeList = new ArrayList<List<String>> ();
        ArrayList<String> heading = new ArrayList<String>();
        heading.add("source");
        heading.add("target");
        if (wt.equals("w")) {
            heading.add("weight");
        }
        edgeList.add(heading);

        // Transfer edge connections from adjacency list to edge list based on presence of weight
        if (wt.equals("u")) {
            // Transfer edge connections from adjacency list to edge list based on graph type
            if (type.equals("d")) {
                // Transfer directly
                for (int i = 1; i < adjList.size() ; i++) {
                    String source = adjList.get(i).get(0);
                    for (int j = 1; j < adjList.get(i).size() ; j++) {
                        String target = adjList.get(i).get(j);
                        ArrayList<String> edge = new ArrayList<String>();
                        edge.add(source);
                        edge.add(target);
                        edgeList.add(edge);
                    }
                }
            } else if (type.equals("u")) {
                // Initialise data structure for accounted matrix
                HashMap<String, HashMap <String , Boolean>> accounted = new HashMap <> ();
                for (int i = 1 ; i < adjList.size() ; i++) {
                    String vertex = adjList.get(i).get(0);
                    HashMap<String, Boolean> neighbours = new HashMap <> ();
                    accounted.put(vertex, neighbours);
                    for (int j = 1 ; j < adjList.size() ; j++) {
                        accounted.get(vertex).put(adjList.get(j).get(0) , false);
                    }
                }
                // Transfer with reference to accounted matrix
                for (int i = 1; i < adjList.size() ; i++) {
                    String source = adjList.get(i).get(0);
                    for (int j = 1; j < adjList.get(i).size() ; j++) {
                        String target = adjList.get(i).get(j);
                        if (!accounted.get(source).get(target)) {
                            ArrayList<String> edge = new ArrayList<String>();
                            edge.add(source);
                            edge.add(target);
                            edgeList.add(edge);
                            accounted.get(source).put(target, true);
                            accounted.get(target).put(source, true);
                        }
                    }
                }
            }
        } else if (wt.equals("w")) {
            // Transfer edge connections from adjacency list to edge list based on graph type
            if (type.equals("d")) {
                // Transfer directly
                for (int i = 1; i < adjList.size() ; i++) {
                    String source = adjList.get(i).get(0);
                    for (int j = 1; j < adjList.get(i).size() ; j+=2) {
                        String target = adjList.get(i).get(j);
                        String weight = adjList.get(i).get(j+1);
                        ArrayList<String> edge = new ArrayList<String>();
                        edge.add(source);
                        edge.add(target);
                        edge.add(weight);
                        edgeList.add(edge);
                    }
                }
            } else if (type.equals("u")) {
                // Initialise data structure for accounted matrix
                HashMap<String, HashMap <String , List<String>>> accounted = new HashMap <> ();
                for (int i = 1 ; i < adjList.size() ; i++) {
                    String vertex = adjList.get(i).get(0);
                    HashMap <String , List<String>> neighbours = new HashMap <> ();
                    accounted.put(vertex, neighbours);
                    for (int j = 1 ; j < adjList.size() ; j++) {
                        List<String> wlinks = new LinkedList <> ();
                        accounted.get(vertex).put(adjList.get(j).get(0) , wlinks);
                    }
                }
                // Transfer with reference to accounted matrix
                for (int i = 1; i < adjList.size() ; i++) {
                    String source = adjList.get(i).get(0);
                    for (int j = 1; j < adjList.get(i).size() ; j+=2) {
                        String target = adjList.get(i).get(j);
                        String weight = adjList.get(i).get(j+1);
                        if (accounted.get(source).get(target).isEmpty() || !accounted.get(source).get(target).contains(weight)) {
                            ArrayList<String> edge = new ArrayList<String>();
                            edge.add(source);
                            edge.add(target);
                            edge.add(weight);
                            edgeList.add(edge);
                            accounted.get(source).get(target).add(weight);
                            accounted.get(target).get(source).add(weight);
                        }
                    }
                }
            }
        }

        // Output edge list as CSV file
        writeListListToCsv(edgeList, outputCsvFileName);
        System.out.printf("%s has been generated in this parent folder. Thank You!\n" , outputCsvFileName);
    }
}
