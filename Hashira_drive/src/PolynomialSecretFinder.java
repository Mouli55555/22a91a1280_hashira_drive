import org.json.JSONObject;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.math.BigInteger;
import java.util.Iterator;

public class PolynomialSecretFinder {

    static BigInteger decodeY(int base, String value) {
        return new BigInteger(value, base);
    }

    public static void main(String[] args) throws Exception {

        String jsonData = new String(Files.readAllBytes(Paths.get("src/data2.json")));
        JSONObject jsonObject = new JSONObject(jsonData);

        int k = jsonObject.getJSONObject("keys").getInt("k");
        int degree = k - 1;

        BigInteger[][] matrix = new BigInteger[k][k + 1];

        Iterator<String> keys = jsonObject.keys();
        int row = 0;
        while (keys.hasNext() && row < k) {
            String key = keys.next();
            if (key.equals("keys")) {
                continue;
            }

            BigInteger x = new BigInteger(key);
            JSONObject pointData = jsonObject.getJSONObject(key);
            
            int base = pointData.getInt("base");
            String value = pointData.getString("value");
            BigInteger y = decodeY(base, value);

            for (int col = 0; col <= degree; col++) {
                matrix[row][col] = x.pow(degree - col);
            }
            matrix[row][k] = y;

            row++;
        }

        // Robust Gaussian elimination using cross-multiplication to avoid division errors
        for (int i = 0; i < k; i++) {
            BigInteger pivot = matrix[i][i];
            for (int otherRow = i + 1; otherRow < k; otherRow++) {
                BigInteger factor = matrix[otherRow][i];
                for (int j = i; j < k + 1; j++) {
                    matrix[otherRow][j] = matrix[otherRow][j].multiply(pivot)
                                            .subtract(matrix[i][j].multiply(factor));
                }
            }
        }

        // Solve for the final constant 'c' after the matrix is in row echelon form
        BigInteger secret_c = matrix[k - 1][k].divide(matrix[k - 1][k - 1]);
        
        System.out.println(secret_c);
    }
}