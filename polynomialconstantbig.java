import java.io.File;
import java.io.FileReader;
import java.math.BigInteger;
import org.json.JSONObject;
import org.json.JSONException;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Iterator;

public class polynomialconstantbig {

    // Decode value from given base to BigInteger
    static BigInteger decode(String value, int base) {
        return new BigInteger(value, base);
    }

    // Compute constant term using Lagrange interpolation
    static BigInteger lagrangeConstantTerm(BigInteger[][] points, int k) {
        BigInteger constant = BigInteger.ZERO;

        for (int i = 0; i < k; i++) {
            BigInteger xi = points[i][0];
            BigInteger yi = points[i][1];

            BigInteger num = BigInteger.ONE;
            BigInteger den = BigInteger.ONE;

            for (int j = 0; j < k; j++) {
                if (i != j) {
                    BigInteger xj = points[j][0];
                    num = num.multiply(xj.negate());     // (0 - xj)
                    den = den.multiply(xi.subtract(xj)); // (xi - xj)
                }
            }

            // yi * num / den (den guaranteed to divide evenly)
            BigInteger term = yi.multiply(num).divide(den);
            constant = constant.add(term);
        }

        return constant;
    }

    // Function to solve one JSON file
    static void solveFromJson(String fileName) throws Exception {
        String content = new String(Files.readAllBytes(Paths.get(fileName)));
        JSONObject obj = new JSONObject(content);

        int n = obj.getJSONObject("keys").getInt("n");
        int k = obj.getJSONObject("keys").getInt("k");

        BigInteger[][] points = new BigInteger[n][2];

        int idx = 0;
        for (Iterator<String> it = obj.keys(); it.hasNext(); ) {
            String key = it.next();
            if (key.equals("keys")) continue;

            int x = Integer.parseInt(key);
            JSONObject root = obj.getJSONObject(key);
            int base = Integer.parseInt(root.getString("base"));
            String value = root.getString("value");
            BigInteger y = decode(value, base);

            points[idx][0] = BigInteger.valueOf(x);
            points[idx][1] = y;
            idx++;
        }

        // Use only first k points
        BigInteger[][] selected = new BigInteger[k][2];
        for (int i = 0; i < k; i++) {
            selected[i][0] = points[i][0];
            selected[i][1] = points[i][1];
        }

        BigInteger constant = lagrangeConstantTerm(selected, k);
        System.out.println(constant);
    }

    public static void main(String[] args) throws Exception {
        // Solve for both input files
        solveFromJson("input1.json");
        solveFromJson("input2.json");
    }
}
