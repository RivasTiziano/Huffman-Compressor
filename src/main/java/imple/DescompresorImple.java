package imple;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;

import huffman.def.BitReader;
import huffman.def.Descompresor;
import huffman.def.HuffmanInfo;
import huffman.util.Console;


public class DescompresorImple implements Descompresor {
	
	@Override
	public long recomponerArbol(String filename, HuffmanInfo arbol) throws IOException {
		long longitudOriginal = 0;
	    
		
	    try {
	        FileInputStream fis = new FileInputStream(filename);
	        BitReader reader = new BitReaderImple(); // Instanciamos un nuevo BitReader
	        reader.using(fis); // Inicializamos con valores iniciales el bitReader usando fis

	        int cantidadCaracteres = fis.read(); 

	        if (cantidadCaracteres == 0) { 
	            cantidadCaracteres = 256;
	        }

	        for (int i = 0; i < cantidadCaracteres; i++) { 
	            int caracter = fis.read(); // Leer el carácter (c) Ej C=000
	            int cantBits = fis.read(); // Número de bits de c (h) Ej 3
	            
	            HuffmanInfo ramaActual = arbol; 

	            for (int j = 0; j < cantBits; j++) {
	                int bit = reader.readBit();

	                if (bit == 0) { //Si el bit leído es 0, 
	                    
	                	if (ramaActual.getLeft() == null) { // Si el hijo izquierdo no existe,
	                        ramaActual.setLeft(new HuffmanInfo()); 
	                    }
	                    ramaActual = ramaActual.getLeft(); 
	                    
	                } else { // Si no se lee un '0', es decir, se lee un '1', desplazar a la rama derecha
	                    if (ramaActual.getRight() == null) {  // Si el hijo derecho no existe,
	                        ramaActual.setRight(new HuffmanInfo());
	                    }
	                    ramaActual = ramaActual.getRight();
	                }
	            }
	            reader.flush(); 
	            
	            ramaActual.setC(caracter); 
	        }

	        byte[] tamanioArchivoOri = fis.readNBytes(4); 
	        
	        int tamnioArchivo = ByteBuffer.wrap(tamanioArchivoOri).getInt();
	        
	        longitudOriginal += tamnioArchivo;

	    } catch (FileNotFoundException e) {
	        System.out.println("El archivo no fue encontrado: " + e.getMessage());
	        throw e; // Re-lanzamos la excepción si es necesario
	    } catch (IOException e) {
	        System.out.println("Error al leer el archivo: " + e.getMessage());
	        throw e; // Re-lanzamos la excepción si es necesario
	    } catch (Exception e) {
	        System.out.println("Ocurrió un error inesperado: " + e.getMessage());
	        throw e; // Re-lanzamos la excepción si es necesario
	    }

	    return longitudOriginal;
	}
    
    
    @Override
    public void descomprimirArchivo(HuffmanInfo root, long n, String filename) {
	 	 Console console = null;
	 	 try
	 	 {
	 	 	console = Console.get(); // Instanciamos una nueva consola
	 	 }
	 	 catch(Exception e)
	 	 {
	 	 }
    	 
        try (FileInputStream fis = new FileInputStream(filename + ".huf");
             FileOutputStream fos = new FileOutputStream(filename)) {
            
        	BitReader reader = new BitReaderImple(); // Instanciamos un nuevo BitReader
            reader.using(fis); // Le damos valores iniciales

            int totalHojas = fis.read(); 
            
            if(totalHojas==0)
            {
                totalHojas=256; 
            }// si no, ya se leyo anteriormente la cantidad de hojas
            
            
            for (int i = 0; i < totalHojas; i++) {
                fis.read(); // Caracter C=67 (1 byte), no movemos al sig byte
                int longitudCodigo = fis.read(); 
                
                int cantBytesSkip = (int) Math.ceil(longitudCodigo / 8.0);
                
                fis.skip(cantBytesSkip); // Saltar los bytes alineados del código Huffman
            }
            fis.skip(4); // Saltar la longitud original del archivo (4 bytes)


            HuffmanInfo nodoActual = root;
            if (nodoActual == null) {
                throw new IllegalStateException("El nodo actual es null, el árbol de Huffman puede estar mal construido.");
            }

			int incrementoPorcentaje = 10; // Cada cuánto incrementamos la barra (en %)
			int cantidadDeMuestras = 0; // Cuántas veces hemos incrementado la barra
			int proximoPorcentajeMostrar = 0; // El porcentaje siguiente a mostrar
			
            long bytesEscritos = 0; 
            
            while (bytesEscritos < n) { 
                int bit = reader.readBit(); // leemos un bit

                if (bit == -1) {
                    throw new IOException("Error: Bits insuficientes para decodificar el archivo.");
                }
              
                if (bit == 0) { // si sale 0
                    nodoActual = nodoActual.getLeft(); //obtenemos el nodo izquierdo
                } else { // si no, es 1
                    nodoActual = nodoActual.getRight();//obtenemos el nodo derecho
                }

                if (nodoActual.getLeft() == null && nodoActual.getRight() == null) {
                	fos.write(nodoActual.getC()); // Escribir el carácter
                    bytesEscritos++; // sumamos a byes escritos para tener registro despues de cuando parar
                    nodoActual = root; // Reiniciar al nodo raíz, para volver a leer de nuevo o no

					
                    int porcentajeActual = (int) (bytesEscritos * 100 / n);
                    
					if (porcentajeActual >= proximoPorcentajeMostrar) { 
						if(console!=null)
						{
							mostrarBarraDeProgreso(console, (int) bytesEscritos, (int) n, "Descomprimiendo archivo...");
						}
    					
						cantidadDeMuestras++; 
						
						proximoPorcentajeMostrar = cantidadDeMuestras*incrementoPorcentaje;
					}
                }
            }
            
            reader.flush(); 
            
        } catch (IOException e) {
            e.printStackTrace();
            throw new RuntimeException("Error al descomprimir el archivo.", e);
        }

    }
    
     public static String padLeft(String str, int length, char padChar) {
         StringBuilder sb = new StringBuilder();
         
         while (sb.length() < length - str.length()) {
             sb.append(padChar); // se agrega un carácter de relleno (padChar) al final del StringBuilder.
         }
         
         sb.append(str);
         
         return sb.toString(); //retorna el string rellenado
     }
     

 	public static void mostrarBarraDeProgreso(Console console, int progreso, int total, String mensaje) {
 	    int anchoBarra = 50; // Tamaño de la barra de progreso  (50 caracteres de ancho)
 	    int porcentaje = (progreso * 100) / total; // Porcentaje de progreso
 	    int cantidadHashes = (progreso * anchoBarra) / total;// Cantidad de '#' a dibujar
 	    
 	    StringBuilder barra = new StringBuilder("["); // La barra comienza con [.
 	    for (int i = 0; i < cantidadHashes; i++) {
 	        barra.append("#"); // Se añaden # para representar el progreso completado.
 	    }
 	    for (int i = cantidadHashes; i < anchoBarra; i++) {
 	        barra.append(" ");
 	    }
 	    String padded = padLeft(Integer.toString(porcentaje), 3, ' '); 
 	    
 	    barra.append("] ").append(padded).append("% ").append(mensaje);
 
 	    try {
 	        if (progreso == 1) {
 	            console.print(barra.toString());
 	        } else {
 	        	console.skipBkp(barra.length());
 	            console.print(barra.toString());
 	        }
 	    } catch (IllegalArgumentException e) {
 	        System.err.println("Error al actualizar la barra de progreso: " + e.getMessage());
 	        e.printStackTrace();
 	    }
 	}
 	 	
 	    private void insertarEnArbol(HuffmanInfo arbol, String codigo, int caracter) {
 	        HuffmanInfo nodoActual = arbol;
 	         
 	        for (int i = 0; i < codigo.length(); i++) {
 	            char bit = codigo.charAt(i);

 	            if (bit == '0') {
 	                if (nodoActual.getLeft() == null) {
 	                    nodoActual.setLeft(new HuffmanInfo());
 	                }
 	                nodoActual = nodoActual.getLeft();
 	            } else if (bit == '1') {
 	                if (nodoActual.getRight() == null) {
 	                    nodoActual.setRight(new HuffmanInfo());
 	                }
 	                nodoActual = nodoActual.getRight();
 	            }
 	            
 	        }
 	        nodoActual.setC(caracter);
 	    }
}