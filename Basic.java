import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;
public class Basic {
    private static double getMemoryInKB() {
        double total = Runtime.getRuntime().totalMemory();
        return (total - Runtime.getRuntime().freeMemory()) / 10e3;
    }

    private static double getTimeInMilliseconds() {
        return System.nanoTime() / 10e6;
    }

    static boolean isInteger(String line) {
        // System.out.println(line);
        try {
            Integer.parseInt(line);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    static int[][] solve(String s1, String s2) {
        System.out.println("s1: "+s1);
        System.out.println("s2: "+s2);
        int n = s1.length();
        int m = s2.length();

        int[][] alpha = {
            {0,110,48,94},
            {110,0,118,48},
            {48,118,0,110},
            {94,48,110,0}
        };
        HashMap<Character,Integer> mp = new HashMap<>();
        mp.put('A',0);
        mp.put('C',1);
        mp.put('G',2);
        mp.put('T',3);

        int delta = 30;

        //Initialization
        int[][] mat = new int[n+1][m+1];
        for(int i=0;i<=n;i++) {
            mat[i][0] = i*delta;
        }
        for(int j=0;j<=m;j++) {
            mat[0][j] = j*delta;
        }

        for(int i=1;i<=n;i++) {
            for(int j=1;j<=m;j++) {
                char x = s1.charAt(i-1);
                char y = s2.charAt(j-1);
                int xi = mp.get(x);
                int yj = mp.get(y);
                
                mat[i][j] = Math.min(
                                mat[i-1][j-1]+alpha[xi][yj], 
                                Math.min(mat[i-1][j]+delta,mat[i][j-1]+delta)
                            );
            }
        }

        System.out.println("Similarity: "+mat[n][m]);
        // System.out.println(mat[mat.length-1][mat[0].length-1]);
        // for(int i=0;i<mat.length;i++) {
        //     for(int j=0; j<mat[0].length;j++) {
        //         System.out.print(mat[i][j]+" ");
        //     }
        //     System.out.println();
        // }
        return mat;
    }

    static void topDown(int[][] mat, String s1, String s2) {
        int n = s1.length();
        int m = s2.length();

        StringBuilder x = new StringBuilder("");
        StringBuilder y = new StringBuilder("");

        int i=n;
        int j=m;
        while(i!=0 && j!=0) {
            if(mat[i][j-1]<mat[i-1][j]) {
                if(mat[i][j-1]<mat[i-1][j-1]) {
                    x.append('_');
                    y.append(s2.charAt(j-1));
                    j--;
                }
                else {//Diagonal
                    x.append(s1.charAt(i-1));
                    y.append(s2.charAt(j-1));
                    i--;
                    j--;
                }
            }
            else {
                if(mat[i-1][j]<mat[i-1][j-1]) {
                    x.append(s1.charAt(i-1));
                    y.append('_');
                    i--;
                }
                else {//Diagonal
                    x.append(s1.charAt(i-1));
                    y.append(s2.charAt(j-1)); 
                    i--;
                    j--;
                }
            }
        }
        System.out.println("i: "+i);
        System.out.println("j: "+j);
        if(i==0) {
            while(j!=0) {
                x.append('_');
                y.append(s2.charAt(j-1));
                j--;
            }
        }
        else if(j==0) {
            while(i!=0) {
                x.append(s1.charAt(i-1));
                y.append('_');
                i--;
            }
        }
            
        //Reverse the strings
        x.reverse();
        y.reverse();
        System.out.println("X: "+x);
        System.out.println("Y: "+y);
    }

    public static void main(String[] args) {

        String filePath = "CSCI570_Project_Minimum/CSCI570_Project_Minimum_Jul_14/SampleTestCases/input4.txt";

        String s1 = "";
        String s2 = "";
        StringBuilder sb = new StringBuilder("");

        boolean isFirstString = false;
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                if(isInteger(line)) {
                    int num = Integer.parseInt(line);
                    String tmp = sb.toString();
                    sb.insert(num+1,tmp);
                    // System.out.println("sb: "+sb);
                }
                else {
                    isFirstString = !isFirstString;
                    if(!isFirstString) {
                        s1 = sb.toString();
                        sb = new StringBuilder(line);
                    }
                    else {
                        sb = new StringBuilder(line);
                    }
                }
                System.out.println(line);
            }

            s2 = sb.toString();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            // 
            double beforeUsedMem = getMemoryInKB();
            double startTime = getTimeInMilliseconds();
            int[][] mat = solve(s1, s2);
            topDown(mat, s1, s2);

            double afterUsedMem = getMemoryInKB(); 
            double endTime = getTimeInMilliseconds();
            double totalUsage = afterUsedMem-beforeUsedMem; 
            double totalTime = endTime - startTime;

            System.out.println("totalTime: "+totalTime);
            System.out.println("totalUsage: "+totalUsage);
            // solve("ACTG", "TACG");
            // int[][] mat = solve("ACCGGTCG", "CCAGGTGGC");
            // topDown(mat, "ACCGGTCG", "CCAGGTGGC");

            // int[][] mat = solve("ACTG", "TACG");
            // topDown(mat, "ACTG", "TACG");
        }        
    }
}