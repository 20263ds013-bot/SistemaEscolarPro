/**
 * Contiene los metodos para realizar las operaciones matematicas.
 */
public class Operaciones {

    /** Suma dos numeros y devuelve el resultado. */
    public static double sumar(double numero1, double numero2) {
        return numero1 + numero2;
    }

    /** Resta el segundo numero al primero y devuelve el resultado. */
    public static double restar(double numero1, double numero2) {
        return numero1 - numero2;
    }

    /** Multiplica dos numeros y devuelve el resultado. */
    public static double multiplicar(double numero1, double numero2) {
        return numero1 * numero2;
    }

    /**
     * Divide el primer numero entre el segundo.
     * @throws ArithmeticException si el segundo numero es cero.
     */
    public static double dividir(double numero1, double numero2) {
        if (numero2 == 0) {
            throw new ArithmeticException("No se puede dividir entre cero.");
        }
        return numero1 / numero2;
    }
}
