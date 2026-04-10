package imple;

import java.io.OutputStream;

import huffman.def.BitWriter;

public class BitWriterImple implements BitWriter
{
    private OutputStream outputStream; 
    private int currentByte; 
    private int bitsFilled; 

    
    @Override
    public void using(OutputStream os)
    {
        this.outputStream=os; 
        this.currentByte=0; // Reinicia el byte actual
        this.bitsFilled=0; // Reinicia el contador de bits llenos
    }

    @Override
    public void writeBit(int bit)
    {
    	
        currentByte=(currentByte<<1)|bit; 

        bitsFilled++; // Aumenta el contador de bits llenos

        if (bitsFilled == 8) {
            flush();  // Llama al método flush para escribir el byte completo
        }
    }

    
    @Override
    public void flush()
    {
        try
        {
            if(bitsFilled>0)
            {
                int shift = 8 - bitsFilled;  
                
                currentByte = currentByte<<shift; 


                outputStream.write(currentByte); 
                currentByte=0; // Reinicia el byte actual
                bitsFilled=0; // Reinicia el contador de bits llenos
            }
        }
        catch(Exception e)
        {
            e.printStackTrace(); // Si ocurre un error, se imprime la excepción
        }
    }
}