package imple;

import java.io.IOException;
import java.io.InputStream;

import huffman.def.BitReader;

public class BitReaderImple implements BitReader
{
	private InputStream is;// Variable para manejar el flujo de datos que se lee 
    private int ba;
    private String binary; 
    private int bir; 
    
    
	@Override
	public void using(InputStream is)
	{
		this.is = is; // variable de inputStream que usamos para leer el byte
		
		this.ba = 0; 
		this.binary = ""; 
		this.bir = 0; 
	}
	
	
	@Override
	public int readBit() {
		if (bir == 0) { // Si no hay más bits por leer del byte actual, leer un nuevo byte del flujo
			try {
				ba = is.read(); // Lee el siguiente byte desde el InputStream
				
				binary = String.format("%8s", //Formatea el resultado para que ocupe exactamente 8 caracteres.
						Integer.toBinaryString(ba)). // Convierte un número entero en su representación binaria.
						replace(' ', '0'); // Reemplaza los espacios en blanco con ceros (0).
				
			} catch (IOException e) {
				e.printStackTrace(); // Si ocurre un error al leer, lo imprime
			}
			
			if (ba == -1) { // Verifica si se terminó el InputStream
				return -1;
			}
			bir = 8; // Reinicia el contador de bits en el nuevo byte
		}

		bir--; 
		
		int bit = Integer.parseInt(binary.substring(0,1), 2);
		
		binary = binary.substring(1);
		
		return bit; 
	}

	
	@Override
	public void flush()
	{
		ba = 0; // Limpia el byte actual
	    bir = 0; // Reinicia los bits restantes
	    
	    binary = String.format("%8s", Integer.toBinaryString(ba)).replace(' ', '0');
	}
}