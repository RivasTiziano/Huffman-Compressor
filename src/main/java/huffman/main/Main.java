package huffman.main;

import huffman.def.Compresor;
import huffman.def.Descompresor;
import huffman.def.HuffmanInfo;
import huffman.def.HuffmanTable;
import huffman.util.Console;
import imple.Factory;

import java.io.File;
import java.io.IOException;
import java.util.List;

public class Main {
	public static void main(String[] args) {
		Console console = Console.get();
		boolean continuar = true;

		while (continuar) { 
			try {
				console.println("Seleccione el archivo:");
				String rutaArchivo = console.fileExplorer(); 

				if (rutaArchivo == null) {
					console.println("No se seleccionó ningún archivo.");
					continuar = preguntarSalir(console);
					continue;
				}

				File archivo = new File(rutaArchivo);
				
				if (!archivo.exists()) {
					console.println("El archivo seleccionado no existe: " + rutaArchivo);
					continuar = preguntarSalir(console);
					continue;
				}

				if (rutaArchivo.endsWith(".huf")) {
					console.println("\n=== Inicio del Proceso de Descompresión ===");

					String rutaSalida = rutaArchivo.substring(0, rutaArchivo.length() - 4); 
					descomprimirArbol(rutaArchivo, rutaSalida, console);

					console.println("\nDescompresión finalizada. Archivo descomprimido generado: " + rutaSalida);

				} else { // si no termina en .huff es por que hay que comprimir
					console.println("\n=== Inicio del Proceso de Compresión ===");

					comprimirArchivo(rutaArchivo, console);

					console.println("\nCompresión finalizada. Archivo comprimido generado: " + rutaArchivo + ".huf");
				}

				continuar = preguntarSalir(console);

			} catch (Exception e) {
				console.println("Ocurrió un error:");
				e.printStackTrace();
				continuar = preguntarSalir(console);
			}
		}

		console.closeAndExit();
	}

	private static void descomprimirArbol(String rutaArchivo, String rutaSalida, Console console) throws IOException {
		Descompresor descompresor = Factory.getDescompresor(); 

		HuffmanInfo arbolReconstruido = new HuffmanInfo();
		long longitudOriginal = descompresor.recomponerArbol(rutaArchivo, arbolReconstruido);

		console.println("Descomprimiendo archivo...");

		descompresor.descomprimirArchivo(arbolReconstruido, longitudOriginal, rutaSalida);
	}

	private static void comprimirArchivo(String rutaArchivo, Console console) {
		Compresor compresor = Factory.getCompresor();

		HuffmanTable[] tablaOcurrencias = compresor.contarOcurrencias(rutaArchivo);

		List<HuffmanInfo> lista = compresor.crearListaEnlazada(tablaOcurrencias);
		HuffmanInfo root = compresor.convertirListaEnArbol(lista);

		compresor.generarCodigosHuffman(root, tablaOcurrencias);

		console.println("Escribiendo archivo comprimido...");

		compresor.escribirEncabezado(rutaArchivo, tablaOcurrencias);
		compresor.escribirContenido(rutaArchivo, tablaOcurrencias);
	}

	private static boolean preguntarSalir(Console console) {
		console.println("\n¿Desea seleccionar otro archivo? (Y/N):");
		String respuesta = console.readlnString().toUpperCase();

		while (!respuesta.equals("Y") && !respuesta.equals("N")) {
			console.println("Entrada no válida. Por favor ingrese 'Y' para continuar o 'N' para salir:");
			
			respuesta = console.readlnString().toUpperCase();
		}
		
		return respuesta.equals("Y");
	}
}
