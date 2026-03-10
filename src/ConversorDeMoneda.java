import com.google.gson.Gson;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;
import java.util.Scanner;

public class ConversorDeMoneda{

    public static void main(String[] args) {
        Scanner lectura = new Scanner(System.in);
        ConsultaMoneda consulta = new ConsultaMoneda();
        int opcion = 0;

        String menu = """
                ***************************************************
                Sea bienvenido/a al Conversor de Moneda =]
                
                1) Dólar =>> Peso argentino
                2) Peso argentino =>> Dólar
                3) Dólar =>> Real brasileño
                4) Real brasileño =>> Dólar
                5) Dólar =>> Peso colombiano
                6) Peso colombiano =>> Dólar
                7) Salir
                ***************************************************
                Elija una opción válida:
                """;

        while (opcion != 7) {
            System.out.println(menu);
            try {
                opcion = Integer.parseInt(lectura.nextLine());

                switch (opcion) {
                    case 1:
                        realizarConversion("USD", "ARS", consulta, lectura);
                        break;
                    case 2:
                        realizarConversion("ARS", "USD", consulta, lectura);
                        break;
                    case 3:
                        realizarConversion("USD", "BRL", consulta, lectura);
                        break;
                    case 4:
                        realizarConversion("BRL", "USD", consulta, lectura);
                        break;
                    case 5:
                        realizarConversion("USD", "COP", consulta, lectura);
                        break;
                    case 6:
                        realizarConversion("COP", "USD", consulta, lectura);
                        break;
                    case 7:
                        System.out.println("Saliendo del programa. ¡Gracias por usar el conversor!");
                        break;
                    default:
                        System.out.println("Opción no válida. Por favor, intente de nuevo.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Error: Por favor ingrese un número válido.");
            } catch (Exception e) {
                System.out.println("Ocurrió un error inesperado: " + e.getMessage());
            }
            System.out.println("\nPresione ENTER para continuar...");
            lectura.nextLine();
        }
    }

    private static void realizarConversion(String monedaBase, String monedaObjetivo,
                                           ConsultaMoneda consulta, Scanner lectura) {
        System.out.println("Ingrese el valor que deseas convertir:");
        try {
            double cantidad = Double.parseDouble(lectura.nextLine());

            TasasDeCambio tasas = consulta.buscarMoneda(monedaBase);

            if (tasas.conversion_rates() == null) {
                System.out.println("¡Error! No se obtuvieron las tasas de cambio. Verifica que hayas reemplazado 'TU-API-KEY' por tu clave real en la clase ConsultaMoneda.");
                return;
            }

            Double tasaDeConversion = tasas.conversion_rates().get(monedaObjetivo);

            if (tasaDeConversion != null) {
                double resultado = cantidad * tasaDeConversion;
                System.out.printf("El valor %.2f [%s] corresponde al valor final de =>>> %.2f [%s]\n",
                        cantidad, monedaBase, resultado, monedaObjetivo);
            } else {
                System.out.println("No se encontró la tasa de cambio para " + monedaObjetivo);
            }
        } catch (NumberFormatException e) {
            System.out.println("Error: Ingrese un valor numérico válido.");
        }
    }
}

class ConsultaMoneda {
    public TasasDeCambio buscarMoneda(String monedaBase) {
        URI direccion = URI.create("https://v6.exchangerate-api.com/v6/5af4e8f6915d074db000066f/latest/" + monedaBase);

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(direccion)
                .GET()
                .build();

        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            return new Gson().fromJson(response.body(), TasasDeCambio.class);

        } catch (Exception e) {
            throw new RuntimeException("No se pudo obtener la tasa de cambio: " + e.getMessage());
        }
    }
}

record TasasDeCambio(String base_code, Map<String, Double> conversion_rates) {
}