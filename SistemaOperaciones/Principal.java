import java.math.BigDecimal;
import java.util.Scanner;

/**
 * Programa principal que solicita los datos, muestra el menu
 * y coordina la ejecucion de las operaciones matematicas.
 */
public class Principal {

    /** Procedimiento que muestra las opciones disponibles. */
    public static void mostrarMenu() {
        System.out.println("\n===== MENU DE OPERACIONES =====");
        System.out.println("1. Sumar");
        System.out.println("2. Restar");
        System.out.println("3. Multiplicar");
        System.out.println("4. Dividir");
    }

    /** Muestra un resultado sin agregar .0 cuando es un numero entero. */
    private static String formatearResultado(double resultado) {
        return BigDecimal.valueOf(resultado).stripTrailingZeros().toPlainString();
    }

    public static void main(String[] args) {
        Scanner teclado = new Scanner(System.in);

        System.out.print("Ingrese el primer numero: ");
        double numero1 = teclado.nextDouble();

        System.out.print("Ingrese el segundo numero: ");
        double numero2 = teclado.nextDouble();

        mostrarMenu();
        System.out.print("\nSeleccione una opcion: ");
        int opcion = teclado.nextInt();

        double resultado;

        try {
            switch (opcion) {
                case 1:
                    resultado = Operaciones.sumar(numero1, numero2);
                    break;
                case 2:
                    resultado = Operaciones.restar(numero1, numero2);
                    break;
                case 3:
                    resultado = Operaciones.multiplicar(numero1, numero2);
                    break;
                case 4:
                    resultado = Operaciones.dividir(numero1, numero2);
                    break;
                default:
                    System.out.println("\nOpcion no valida. Seleccione una opcion del 1 al 4.");
                    teclado.close();
                    return;
            }

            System.out.println("\nResultado: " + formatearResultado(resultado));

        } catch (ArithmeticException error) {
            System.out.println("\nError: " + error.getMessage());
        } finally {
            teclado.close();
        }
    }
}
