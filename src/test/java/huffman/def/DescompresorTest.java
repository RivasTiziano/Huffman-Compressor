package huffman.def;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;
import org.junit.jupiter.api.Test;

import huffman.def.Compresor;
import huffman.def.Descompresor;
import huffman.def.HuffmanInfo;
import huffman.def.HuffmanTable;
import imple.Factory;


public class DescompresorTest
{
	@Test
	public void testRecomponerArbol() {
		try {
			// Frase de prueba
			String frase = "COMO COME COCORITO COME COMO COSMONAUTA";
			String filename = "test_frase";
			Files.write(new File(filename).toPath(), frase.getBytes()); // Crear el archivo de prueba

			// Inicializar el compresor
			Compresor c = Factory.getCompresor();

			// Generar la tabla de ocurrencias
			HuffmanTable[] tablaOcurrencias = c.contarOcurrencias(filename);

			// Crear la lista enlazada de HuffmanInfo
			List<HuffmanInfo> lista = c.crearListaEnlazada(tablaOcurrencias);

			// Construir el árbol de Huffman
			HuffmanInfo root = c.convertirListaEnArbol(lista);

			// Generar los códigos Huffman en la tabla
			c.generarCodigosHuffman(root, tablaOcurrencias);

			// Escribir el encabezado
			c.escribirEncabezado(filename, tablaOcurrencias);

			// Escribir el contenido codificado
			c.escribirContenido(filename, tablaOcurrencias);
			
			//Hasta esta linea creamos un archivo y lo comprimimos
			
			//Empezamos a descomprimir
			//Reconstruir el árbol a partir del archivo comprimido
			HuffmanInfo arbolReconstruido = new HuffmanInfo();
			Descompresor descompresor = Factory.getDescompresor();
			long longitudOriginal = descompresor.recomponerArbol(filename + ".huf", arbolReconstruido);

			File archivoOriginal = new File(filename); // Usamos el nombre del archivo original
			long longitudOrginalEsperada = archivoOriginal.length(); // Tamaño en bytes del archivo original
			
			assertEquals(longitudOrginalEsperada, longitudOriginal); //comparo el tamaño del origina con el esperado			
			
			// Verifica una hoja del arbol
			HuffmanInfo nodoO = arbolReconstruido.getLeft().getRight(); // Código '01'
			assertNotNull(nodoO);
			assertEquals('O', nodoO.getC());
//			System.out.println("Hoja control: " + nodoO + "jose");

			// Verifica una hoja del arbol
			HuffmanInfo nodoU = arbolReconstruido.getRight().getRight().getRight().getRight(); // Código '01'
			assertNotNull(nodoU);
			assertEquals('U', nodoU.getC());
//			System.out.println("Hoja control2: " + nodoU );

//			// Verificar los resultados
//			System.out.println("\nArbol reconstruido correctamente.");
//			System.out.println("Longitud original del archivo: " + longitudOriginal);			
			
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	 @Test
	    public void testDescomprimirArchivo() {
	        try {
	            // Frase de prueba
	            String frase = "COMO COME COCORITO COME COMO COSMONAUTA";
	            String filename = "test_frase";

	            // Crear el archivo original de prueba
	            Files.write(new File(filename).toPath(), frase.getBytes());

	            // Inicializar el compresor
	            Compresor c = Factory.getCompresor();

	            // Generar la tabla de ocurrencias
	            HuffmanTable[] tablaOcurrencias = c.contarOcurrencias(filename);

	            // Crear la lista enlazada de HuffmanInfo
	            List<HuffmanInfo> lista = c.crearListaEnlazada(tablaOcurrencias);

	            // Construir el árbol de Huffman
	            HuffmanInfo root = c.convertirListaEnArbol(lista);

	            // Generar los códigos Huffman
	            c.generarCodigosHuffman(root, tablaOcurrencias);

	            // Escribir el encabezado
	            c.escribirEncabezado(filename, tablaOcurrencias);

	            // Escribir el contenido comprimido
	            c.escribirContenido(filename, tablaOcurrencias);

	            // Inicializar el descompresor
	            Descompresor d = Factory.getDescompresor();

	            // Reconstruir el árbol desde el archivo comprimido
	            HuffmanInfo arbolReconstruido = new HuffmanInfo();
	            long longitudOriginal = d.recomponerArbol(filename + ".huf", arbolReconstruido);

	            // Descomprimir el archivo
	            d.descomprimirArchivo(arbolReconstruido, longitudOriginal, filename);

	            // Validar que el archivo descomprimido tiene el mismo contenido que el original
	            File archivoDescomprimido = new File(filename);
	            assertTrue(archivoDescomprimido.exists(), "El archivo descomprimido no existe.");

	            byte[] contenidoOriginal = Files.readAllBytes(new File("test_frase").toPath());
	            byte[] contenidoDescomprimido = Files.readAllBytes(archivoDescomprimido.toPath());
	            
	            //Verifico que el archivo descomprimido dice lo mismo que el original 
	            System.out.println(new String(contenidoOriginal));
	            System.out.println(new String(contenidoDescomprimido));
	            
	            assertEquals(contenidoOriginal.length, contenidoDescomprimido.length, "El tamaño del archivo descomprimido no coincide con el original.");
	            assertEquals(new String(contenidoOriginal), new String(contenidoDescomprimido), "El contenido del archivo descomprimido no coincide con el original.");
	        } catch (IOException e) {
	            e.printStackTrace();
	            throw new RuntimeException(e);
	        }
	    }
}


	

