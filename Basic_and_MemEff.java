import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;
public class Basic_and_MemEff {
    private static double getMemoryInKB() {
        double total = Runtime.getRuntime().totalMemory();
        //changed from 10e3 for scale (mem usage otherwise was close to 0)
        return (total - Runtime.getRuntime().freeMemory()) / 1e3;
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

    static private int[][] alpha = {
        {0,110,48,94},
        {110,0,118,48},
        {48,118,0,110},
        {94,48,110,0}
    };

    static HashMap<Character,Integer> mp = new HashMap<>();
    static {
        mp.put('A',0);
        mp.put('C',1);
        mp.put('G',2);
        mp.put('T',3);
    }

    static int delta = 30;

    //DP Approach code (solve and top down functions):
    static int[][] solve(String s1, String s2) {
        // System.out.println("s1: "+s1);
        // System.out.println("s2: "+s2);
        int n = s1.length();
        int m = s2.length();

        // int[][] alpha = {
        //     {0,110,48,94},
        //     {110,0,118,48},
        //     {48,118,0,110},
        //     {94,48,110,0}
        // };
        // HashMap<Character,Integer> mp = new HashMap<>();
        // mp.put('A',0);
        // mp.put('C',1);
        // mp.put('G',2);
        // mp.put('T',3);

        // int delta = 30;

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

        // System.out.println("Similarity: "+mat[n][m]);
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

    static String[] topDownReturnString(int[][] mat, String s1, String s2) {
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
        // System.out.println("i: "+i);
        // System.out.println("j: "+j);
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
        return new String[] {x.toString(), y.toString()};
    }

    //Mem efficient version code (DP and div+conquer):
    
    //DP function to calculate similarity cost, stores only the neighboring column needed to calculate 'current' column
    static int[] computeLastColumn(String X, String Y){
        // COMMENTED OUT FOR READABILITY: 
        // System.out.println("s1: "+X);
        // System.out.println("s2: "+Y);
        int n = X.length();
        int m = Y.length();

        // int[][] alpha = {
        //     {0,110,48,94},
        //     {110,0,118,48},
        //     {48,118,0,110},
        //     {94,48,110,0}
        // };
        // HashMap<Character,Integer> mp = new HashMap<>();
        // mp.put('A',0);
        // mp.put('C',1);
        // mp.put('G',2);
        // mp.put('T',3);

        // int delta = 30;

        //previous and current columns (just the two want to track)
        //Y is on the vertical axis, hence using m+1 (each column must have indices from 0-m)
        int[] prev = new int[m+1];
        int[] curr = new int[m+1];

        //Initializing column 0 (cost of aligning X with no elements from Y, gap cost multiplied by 'how many gaps' which in this case is j/index)
        for (int j = 0; j<=m; j++) {
            prev[j] = j * delta; //aligning empty X with prefix Y[0...j]
        }

        //trying to loop 'bottom up' and from 'left to right'
        //outer loop -- how many 'columns' need to fill, length of X, filling columns left to right, first 'column' previous filled above hence starting at i=1
        for (int i = 1; i <= n; i++) {
            //initializing curr[0], i.e. first/bottom-most element in 'current' column being filled, same idea as initializing the first 'prev' column above, gaps based on 'i' value multiplied by length of X (a portion of X with none of Y)
            curr[0] = i * delta;

            //loop from j=1 (since first element filled with curr[0] initialization above)
            for (int j = 1; j <= m; j++) {
                //getting index associated with 'ATCG' values for 'current char' in string X and Y (based on i and j indices)
                int xi = mp.get(X.charAt(i - 1));
                int yj = mp.get(Y.charAt(j - 1));

                //three potential 'calculations' part of the original recurrence equation:
                int match_x_y = prev[j-1] + alpha[xi][yj];
                int x_not_matched = prev[j] + delta; //throwing away xm, inserting gap
                int y_not_matched = curr[j-1] + delta; //throwing away yn, inserting gap

                curr[j] = Math.min(match_x_y, Math.min(x_not_matched, y_not_matched));
            }
            //updating the columns (prev, curr; curr will get overwritten in next iteration):
            int[] temp = prev;
            prev = curr;
            curr = temp;
        }
        return prev;
    }
    //function to do DP on 'reversed' strings
    static int[] computeLastColumnReverseStrings(String X, String Y) {
        //using StringBuilder to generate Xr and Yr, reversed versions of the passed in strings X and Y
        String Xr = new StringBuilder(X).reverse().toString();
        String Yr = new StringBuilder(Y).reverse().toString();
        
        return computeLastColumn(Xr, Yr);
    }
    //Div+Conquer function for mem efficient approach
    static String[] memEffAlgSolve(String X, String Y) {
        int n = X.length();
        int m = Y.length();
        
        //Base cases
        //X empty, align Y with gaps in X
        if (n == 0) {
            return new String[] {"_".repeat(m), Y};
        }
        //Y empty, align X with gaps in Y
        if (m == 0) {
            return new String[] {X, "_".repeat(n)};
        }
        //Align 1 char in X with rest of Y (or vice versa)
        if (n == 1 || m == 1) {
            //just using regular solve call here (basic DP implementation), could optimize this?
            int[][] mat = solve(X, Y);
            return topDownReturnString(mat, X, Y);
        }

        //divide X into two halves (XL (left half) and XR (right half))
        int mid = n / 2;
        String X_L = X.substring(0, mid);
        String X_R = X.substring(mid);

        int[] fowCol = computeLastColumn(X_L, Y);
        int[] revCol = computeLastColumnReverseStrings(X_R, Y);

        //finding best split point
        int bestJ = 0;
        int bestCost = Integer.MAX_VALUE;
        for (int j = 0; j <= m; j++) {
            int cost = fowCol[j] + revCol[j];
            if (cost < bestCost) {
                bestCost = cost;
                bestJ = j;
            }
        }

        //recursion
        String[] subProbOne = memEffAlgSolve(X_L, Y.substring(0, bestJ));
        String[] subProbTwo = memEffAlgSolve(X_R, Y.substring(bestJ));

        return new String[] { subProbOne[0] + subProbTwo[0], subProbOne[1] + subProbTwo[1] };

    }


    public static void main(String[] args) {

        String filePath = "CSCI570_Project_Minimum/CSCI570_Project_Minimum_Jul_14/SampleTestCases/input1.txt";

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

            System.out.println("s1: "+s1);
            System.out.println("s2: "+s2);
            System.out.println("Similarity: "+mat[s1.length()][s2.length()]);
            System.out.println("totalTime: "+totalTime);
            System.out.println("totalUsage: "+totalUsage);
            // solve("ACTG", "TACG");
            // int[][] mat = solve("ACCGGTCG", "CCAGGTGGC");
            // topDown(mat, "ACCGGTCG", "CCAGGTGGC");

            // int[][] mat = solve("ACTG", "TACG");
            // topDown(mat, "ACTG", "TACG");


            System.out.println("\n MEMORY EFFICIENT VERSION \n");
            double beforeUsedMem_MemEff = getMemoryInKB();
            double startTime_MemEff = getTimeInMilliseconds();
            int[] col = new int[(s2.length() + 1)];
            String[] aligned = memEffAlgSolve(s1, s2);
            col = computeLastColumn(s1, s2);

            double afterUsedMem_MemEff = getMemoryInKB(); 
            double endTime_MemEff = getTimeInMilliseconds();
            double totalUsage_MemEff = afterUsedMem_MemEff-beforeUsedMem_MemEff; 
            double totalTime_MemEff = endTime_MemEff - startTime_MemEff;

            System.out.println("totalTime: "+totalTime_MemEff);
            System.out.println("totalUsage: "+totalUsage_MemEff);
            System.out.println("X: " + aligned[0]);
            System.out.println("Y: " + aligned[1]);
            System.out.println("Similarity/cost: " + col[s2.length()]);

        }        
    }
}