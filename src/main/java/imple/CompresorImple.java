package imple;

import java.io.*;
import java.util.*;

import huffman.def.*;
import huffman.util.Console;
import huffman.util.HuffmanTree;

public class CompresorImple implements Compresor
{
	@Override
	public HuffmanTable[] contarOcurrencias(String filename)
	{
		HuffmanTable[] ocurrencias=new HuffmanTable[256]; 
		for(int i=0; i<256; i++)
		{
			ocurrencias[i]=new HuffmanTable();		
			ocurrencias[i].setN(0); // setea la cantidad de ocurrencias en 0 de cada posicion del array		
		}

		try (InputStream is=new FileInputStream(filename))
		{
			int byteRead; // creamos la variable que va a contener el byte que vamos leyendo
			
			while((byteRead=is.read())!=-1)
			{
				ocurrencias[byteRead].increment(); 									
			}
		}
		catch(IOException e)
		{
			e.printStackTrace();
		}
		return ocurrencias;
	}

	@Override
	public List<HuffmanInfo> crearListaEnlazada(HuffmanTable[] arr)
	{
		List<HuffmanInfo> lista=new ArrayList<>(); // creamos una nueva lista
		for(int i=0; i<arr.length; i++)
		{ // recorre el array de HuffmanTAble, el indice marca el ascii del carater, 
			
			if(arr[i].getN()>0) // si tiene por lo menos una ocurrencia esa posicion del array
			{ 
				HuffmanInfo nodo=new HuffmanInfo(); // crea un nuevo nodo vacío

				nodo.setC(i); // al nodo le setea el codigo del carater o del byte, no el cod Huffman

				nodo.setN(arr[i].getN()); // setea en el nodo la cantidad de
				lista.add(nodo); // agrega el nodo a la lista
			}
		}
		lista.sort(Comparator.comparingInt(HuffmanInfo::getN).thenComparingInt(HuffmanInfo::getC));
		return lista;
	}

	@Override
	public HuffmanInfo convertirListaEnArbol(List<HuffmanInfo> lista)
	{
		PriorityQueue<HuffmanInfo> pq=new PriorityQueue<>(Comparator.comparingInt(HuffmanInfo::getN).thenComparingInt(HuffmanInfo::getC));
		pq.addAll(lista); // Añade todos los nodos de la lista a la cola

		int i=1; // variable de incremento para darle C como valor al nodo padre 255+i despues
		while(pq.size()>1) // Itera mientras haya más de un nodo en la cola.	
		{                  // Esto indica que todavía hay subárboles/nodos que deben combinarse.
			
			HuffmanInfo nodo1=pq.poll(); // Hijo izquierdo (menor frecuencia)
			HuffmanInfo nodo2=pq.poll(); // Hijo derecho (mayor frecuencia)

			HuffmanInfo parent=new HuffmanInfo();
			parent.setN(nodo1.getN()+nodo2.getN()); //Suma las frecuencias de los hijos y lo asigna a frecuencia de padre			
			parent.setC(255+i); // le asigna la nodo padre 255+i como c, un id unico para que sea != al de los hijos
			parent.setLeft(nodo2); // Asigna el hijo que agarramos primero a la izquierda
			parent.setRight(nodo1); // Asigna el hijo que agarramos segundo a la derecha

			
			pq.add(parent); // Añade el nodo padre de regreso a la cola, segun su prioridad que establecimos
			i++; // incrementa la variable para que el prox nodo padre cambie de nombre
		}
		
		return pq.poll(); // Devuelve la raiz del arbol
	}

	@Override
	public void generarCodigosHuffman(HuffmanInfo root, HuffmanTable[] arr)
	{    
		if(root==null) // validacion por si la raiz es null, indica que no hay arbol
		{
			throw new IllegalStateException("El árbol de Huffman no está construido. Nodo raíz es null.");
		}
		
		HuffmanTree tree=new HuffmanTree(root);

		StringBuffer cod=new StringBuffer();

		HuffmanInfo hoja=tree.next(cod);

		while(hoja!=null)
		{
			arr[hoja.getC()].setCod(cod.toString());

			hoja=tree.next(cod);
		}
	}

	@Override
	public long escribirEncabezado(String filename, HuffmanTable[] arr)
	{
		long longitudEncabezado=0; // es el retorno de la funcion 
	    
		try (FileOutputStream os=new FileOutputStream(filename+".huf"))
		{			
			
			BitWriter writer=new BitWriterImple(); // Instancio un nuevo BitWritterImple para escribir bits
			writer.using(os); // lo inicializo con valores predeterminados
		
			DataOutputStream dos=new DataOutputStream(os);
			
			int totalHojas=0;
			for(HuffmanTable table:arr) // por cada huuffmantable dentro del
			{
				if(table.getN()>0) // si tiene por lo menos una ocurrencia esa posicion huffmanTable					
				{
					totalHojas++;// aumenta la cant de hojas
				}
			}

			if(totalHojas==256) 
			{  // entonces se escribe un 0 para representar que el árbol tiene 256 hojas.
				os.write(0); 
			}
			else
			{
				os.write(totalHojas); // si no se escribe la cantidad de hojas que tiene
			}
			longitudEncabezado++; // sumamos el byte del encabezado
			
			
			for(int i=0; i<arr.length; i++) //por cada posicion del array
			{
				HuffmanTable table=arr[i]; 
				if(table.getN()>0) // si tien por lo menos una ocurrencia
				{
					os.write(i); // El índice representa el carácter ASCII 
					longitudEncabezado++; // por c/letra sumamos un byte

					int h=table.getCod().length(); // asigno a h la cantidad de
					os.write(h); // lo escribo en un byte
					longitudEncabezado++; // aumento la canntidad de bytes

					String codigoString=table.getCod(); // obtenemos el codigo Huff en un string

					for(int j=0; j<codigoString.length(); j++) // itera cada bit
					{

						char letra=codigoString.charAt(j); // accedo a cada
						int bit=letra-'0'; // paso del ASCII a numero real (3 =
						writer.writeBit(bit); // escribo el bit
					}
					writer.flush(); // completa con ceros hasta completar un byte

					int cantDeBytesASumar=(int)Math.ceil(codigoString.length()/8.0);
					longitudEncabezado+=cantDeBytesASumar; // sumamos los bytes corresp.

				}
			}

			File archivoOriginal=new File(filename);
			long longitudOriginal=archivoOriginal.length(); // Tamaño en bytes

			for(int i=3; i>=0; i--) // se itera 4 veces de atras para delante
			{
				os.write((int)((longitudOriginal>>(8*i))&0xFF));
				longitudEncabezado++; // aumenta 4 veces 1 byte
			}

		}
		catch(IOException e)
		{
			e.printStackTrace();
			throw new RuntimeException("Error al escribir el encabezado del archivo.",e);
		}

		return longitudEncabezado; // Retornamos la longitud del en bytes del
	}

	@Override
	public void escribirContenido(String filename, HuffmanTable[] arr)
	{
		Console console = null;
		try
		{
			console = Console.get();
		}
		catch(Exception e)
		{
		}
		
		try (OutputStream os=new FileOutputStream(filename+".huf",true))
		{
			BitWriter writer=new BitWriterImple(); // instancia un nuevo BitWritter
			writer.using(os); // inicializa las variables y las relaciona con el
			
			try (InputStream is=new FileInputStream(filename)) 														
			{
	            File file = new File(filename);

	            
	            long fileSize = file.length();// obtiene el tamaño total del archivo en bytes
				int byteRead; // byte leido
				int numeroBytesLeidos = 0; //un contador que aumenta a medida que se leen bytes
				
				
				int incrementoPorcentaje = 10; // Cada cuánto incrementamos la barra (en %)
				int cantidadDeMuestras = 0; // Cuántas veces hemos incrementado la barra
				int proximoPorcentajeMostrar = 0; // El porcentaje siguiente a mostrar
				
				
				while((byteRead=is.read())!=-1) // mientras queden bytes para leer
				{
					int porcentajeActual = (int) (numeroBytesLeidos * 100 / fileSize );
					
					if (porcentajeActual >= proximoPorcentajeMostrar) { 
						if(console!=null)
						{
							mostrarBarraDeProgreso(console, numeroBytesLeidos, (int) fileSize, "Comprimiendo contenido...");
						}
						
						cantidadDeMuestras++; 
						proximoPorcentajeMostrar = cantidadDeMuestras*incrementoPorcentaje;
					}

					String codigoHuffman=arr[byteRead].getCod();

					for(int i=0; i<codigoHuffman.length(); i++)
					{
						int bit=codigoHuffman.charAt(i)-'0'; 
																
						writer.writeBit(bit); // escribo bit a bit
					}
					numeroBytesLeidos++; 
				}
				if(console!=null)
				{
					mostrarBarraDeProgreso(console, (int) fileSize, (int) fileSize, "Comprimiendo contenido...");
				}
			}
			
			writer.flush(); 
		}
		catch(IOException e)
		{
			e.printStackTrace();
			throw new RuntimeException("Error al escribir el contenido del archivo comprimido.",e);
		}
	}

	
	private void imprimirArbol(HuffmanInfo nodo, String prefijo)
	{
		if(nodo==null)
		{
			return;
		}

		if(nodo.getLeft()==null&&nodo.getRight()==null)
		{
			System.out.println("Caracter: "+(char)nodo.getC()+", Código: "+prefijo);
		}
		else
		{
			imprimirArbol(nodo.getLeft(),prefijo+"0");
			imprimirArbol(nodo.getRight(),prefijo+"1");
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
	 	        if (progreso == 0) {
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
}
