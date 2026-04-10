package huffman.def;

import java.io.FileNotFoundException;
import java.io.IOException;

public interface Descompresor
{
	public long recomponerArbol(String filename,HuffmanInfo arbol) throws IOException;
	public void descomprimirArchivo(HuffmanInfo root,long n,String filename);
}
