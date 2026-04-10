package huffman.def;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import imple.Factory;

public class CompresorTest
{
	@TempDir
	Path tempDir;

	private Path writeFile(String name, String content) throws IOException
	{
		Path path=tempDir.resolve(name);
		Files.write(path,content.getBytes());
		return path;
	}

	@Test
	public void testContarOcurrencias() throws Exception
	{
		Path file=writeFile("test_contar_ocurrencias.txt","AAAABBBCCD");

		Compresor c=Factory.getCompresor();
		HuffmanTable arr[]=c.contarOcurrencias(file.toString());

		assertEquals(4,arr['A'].getN());
		assertEquals(3,arr['B'].getN());
		assertEquals(2,arr['C'].getN());
		assertEquals(1,arr['D'].getN());
	}

	@Test
	public void testCrearListaEnlazada() throws Exception
	{
		Path file=writeFile("test_crear_lista.txt","AAABBBCCCD");

		Compresor c=Factory.getCompresor();
		HuffmanTable[] arr=c.contarOcurrencias(file.toString());
		List<HuffmanInfo> lista=c.crearListaEnlazada(arr);

		assertEquals(4,lista.size());
		assertEquals('D',lista.get(0).getC());
		assertEquals(1,lista.get(0).getN());
		assertEquals('A',lista.get(1).getC());
		assertEquals(3,lista.get(1).getN());
		assertEquals('B',lista.get(2).getC());
		assertEquals(3,lista.get(2).getN());
		assertEquals('C',lista.get(3).getC());
		assertEquals(3,lista.get(3).getN());
	}

	@Test
	public void testEstructuraArbol() throws Exception
	{
		Path file=writeFile("test_frase_huffman.txt","COMO COME COCORITO COME COMO COSMONAUTA");

		Compresor c=Factory.getCompresor();
		HuffmanTable[] tablaOcurrencias=c.contarOcurrencias(file.toString());
		List<HuffmanInfo> lista=c.crearListaEnlazada(tablaOcurrencias);
		HuffmanInfo root=c.convertirListaEnArbol(lista);

		assertNotNull(root);
		assertEquals(39,root.getN());
	}

	@Test
	public void testEscribirEncabezado() throws Exception
	{
		Path file=writeFile("test_escribir_encabezado.txt","AAABBBCCCD");

		Compresor c=Factory.getCompresor();
		HuffmanTable[] tablaOcurrencias=c.contarOcurrencias(file.toString());
		List<HuffmanInfo> lista=c.crearListaEnlazada(tablaOcurrencias);
		HuffmanInfo root=c.convertirListaEnArbol(lista);
		c.generarCodigosHuffman(root,tablaOcurrencias);

		long longitudReal=c.escribirEncabezado(file.toString(),tablaOcurrencias);

		long longitudEsperada=1;
		for(HuffmanTable table:tablaOcurrencias)
		{
			if(table.getN()>0)
			{
				longitudEsperada+=2;
				longitudEsperada+=Math.ceil(table.getCod().length()/8.0);
			}
		}
		longitudEsperada+=4;

		assertEquals(longitudEsperada,longitudReal);
	}

	@Test
	public void testEscribirContenido() throws Exception {
		String frase="COMO COME COCORITO COME COMO COSMONAUTA";
		Path file=writeFile("test_frase",frase);

		Compresor c=Factory.getCompresor();
		HuffmanTable[] tablaOcurrencias=c.contarOcurrencias(file.toString());
		List<HuffmanInfo> lista=c.crearListaEnlazada(tablaOcurrencias);
		HuffmanInfo root=c.convertirListaEnArbol(lista);
		c.generarCodigosHuffman(root,tablaOcurrencias);

		long longitudEncabezado=c.escribirEncabezado(file.toString(),tablaOcurrencias);
		c.escribirContenido(file.toString(),tablaOcurrencias);

		try(FileInputStream fis=new FileInputStream(file.toString()+".huf"))
		{
			fis.skip(longitudEncabezado);

			StringBuilder contenidoCodificado=new StringBuilder();
			int byteRead;
			while((byteRead=fis.read())!=-1)
			{
				contenidoCodificado.append(String.format("%8s",Integer.toBinaryString(byteRead&0xFF)).replace(' ','0'));
			}

			StringBuilder esperado=new StringBuilder();
			for(char ch:frase.toCharArray())
			{
				esperado.append(tablaOcurrencias[ch].getCod());
			}

			assertEquals(esperado.toString(),contenidoCodificado.toString().substring(0,esperado.length()));
		}
	}

}
// Compresor c = Factory.getCompresor();
// HuffmanTable[] tablaOcurrencias = c.contarOcurrencias(filename);
//
// // Validar tabla de ocurrencias
// System.out.println("Tabla de ocurrencias:");
// for (int i = 0; i < tablaOcurrencias.length; i++) {
// if (tablaOcurrencias[i].getN() > 0) {
// char caracter = (char) i;
// System.out.println(caracter + ": " + tablaOcurrencias[i].getN());
// }
// }
//
// // Paso 2: Crear la lista enlazada
// List<HuffmanInfo> lista = c.crearListaEnlazada(tablaOcurrencias);
//
// // Validar lista enlazada
// System.out.println("\nLista enlazada:");
// for (HuffmanInfo nodo : lista) {
// char caracter = (char) nodo.getC();
// System.out.println(caracter + ": " + nodo.getN());
// }
//
// // Paso 3: Construir el árbol de Huffman
// HuffmanInfo root = c.convertirListaEnArbol(lista);
//
// // Validar árbol (frecuencia total)
// int frecuenciaTotal = frase.length(); // Incluye los espacios
// assertEquals(frecuenciaTotal, root.getN());
//
// // Paso 4: Generar códigos Huffman
// c.generarCodigosHuffman(root, tablaOcurrencias);
//
// // Validar códigos Huffman generados
// System.out.println("\nCódigos Huffman generados:");
// for (int i = 0; i < tablaOcurrencias.length; i++) {
// if (tablaOcurrencias[i].getN() > 0) {
// char caracter = (char) i;
// int ocurrencias = tablaOcurrencias[i].getN();
// String codigoHuffman = tablaOcurrencias[i].getCod();
// System.out.println(caracter + " (" + ocurrencias + "): [" + codigoHuffman +
// "]");
// }
// }
//
// } catch (Exception e) {
// e.printStackTrace();
// throw new RuntimeException(e);
// }
// }
